package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.validator.ReservaValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Regras de reserva. Esta classe não conhece HTTP nem a API de servlets (L03):
 * recebe o usuário autenticado como parâmetro e sinaliza falhas com exceções da aplicação.
 */
public class ReservaServiceImpl implements ReservaService {

    public static final int MAX_FUTURAS_ALUNO = 2;
    private static final int MIN_SEMANAS = 2;
    private static final int MAX_SEMANAS = 8;
    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Clock relogio;
    private final ReservaValidator validator;

    public ReservaServiceImpl() {
        this(Clock.systemDefaultZone());
    }

    public ReservaServiceImpl(Clock relogio) {
        this.relogio = relogio;
        this.validator = new ReservaValidator(relogio);
    }

    /**
     * J05: cria uma reserva. A verificação de conflito e a inserção acontecem na MESMA transação,
     * com a linha do laboratório travada (SELECT ... FOR UPDATE). Assim, duas requisições
     * simultâneas para a mesma faixa não geram duas reservas: a segunda espera a primeira
     * terminar e então enxerga o conflito.
     */
    @Override
    public Reserva reservar(Usuario usuario, Reserva pedido) {
        exigirUsuario(usuario);
        exigirDadosBasicos(pedido);
        return emTransacao(con -> {
            Laboratorio lab = bloquearLaboratorio(con, pedido.getLaboratorioId());
            validarRegras(usuario, pedido, lab);
            ReservaDAO reservas = new ReservaDAO(con);
            if (usuario.getPerfil() == Perfil.ALUNO) {
                int futuras = reservas.contarFuturasAtivas(usuario.getId(), LocalDateTime.now(relogio));
                if (futuras >= MAX_FUTURAS_ALUNO) {
                    throw new RegraNegocioException(
                            "O aluno pode ter no máximo " + MAX_FUTURAS_ALUNO + " reservas futuras ativas.");
                }
            }
            if (!reservas.listarConflitantes(lab.getId(), pedido.getData(),
                    pedido.getHoraInicio(), pedido.getHoraFim()).isEmpty()) {
                throw new ConflitoHorarioException(
                        "Já existe uma reserva ativa nesse laboratório que se sobrepõe ao horário solicitado.");
            }
            return reservas.inserir(montarReserva(usuario, pedido, pedido.getData(),
                    statusInicial(usuario), null));
        });
    }

    /**
     * J06: reserva recorrente (professor e administrador): a mesma faixa, toda semana,
     * por 2 a 8 semanas. É tudo ou nada: se qualquer semana conflitar, nenhuma reserva é gravada
     * e o erro informa as datas que falharam.
     * As regras de formato (inclusive a antecedência de 30 dias) valem para a PRIMEIRA data;
     * as semanas seguintes só precisam estar livres.
     */
    @Override
    public List<Reserva> reservarRecorrente(Usuario usuario, Reserva modelo, int semanas) {
        exigirUsuario(usuario);
        if (usuario.getPerfil() == Perfil.ALUNO) {
            throw new AcessoNegadoException(
                    "Apenas professores e administradores podem criar reservas recorrentes.");
        }
        exigirDadosBasicos(modelo);
        if (semanas < MIN_SEMANAS || semanas > MAX_SEMANAS) {
            throw new RegraNegocioException(
                    "A recorrência deve ter de " + MIN_SEMANAS + " a " + MAX_SEMANAS + " semanas.");
        }
        String grupo = UUID.randomUUID().toString();
        return emTransacao(con -> {
            Laboratorio lab = bloquearLaboratorio(con, modelo.getLaboratorioId());
            validarRegras(usuario, modelo, lab);
            ReservaDAO reservas = new ReservaDAO(con);
            List<Reserva> ocorrencias = new ArrayList<>();
            List<String> datasComConflito = new ArrayList<>();
            for (int i = 0; i < semanas; i++) {
                LocalDate data = modelo.getData().plusWeeks(i);
                if (!reservas.listarConflitantes(lab.getId(), data,
                        modelo.getHoraInicio(), modelo.getHoraFim()).isEmpty()) {
                    datasComConflito.add(data.format(DATA_BR));
                }
                ocorrencias.add(montarReserva(usuario, modelo, data, StatusReserva.CONFIRMADA, grupo));
            }
            if (!datasComConflito.isEmpty()) {
                throw new ConflitoHorarioException(
                        "Recorrência não criada: há conflito de horário nas datas "
                                + String.join(", ", datasComConflito) + ".", datasComConflito);
            }
            List<Reserva> salvas = new ArrayList<>();
            for (Reserva ocorrencia : ocorrencias) {
                salvas.add(reservas.inserir(ocorrencia));
            }
            return salvas;
        });
    }


    /**
     * J07: aprova uma reserva pendente. Verifica os conflitos DE NOVO (a situação pode ter mudado
     * desde o pedido) e altera o status na mesma transação.
     */
    @Override
    public Reserva aprovar(Usuario admin, int reservaId) {
        exigirAdmin(admin);
        return emTransacao(con -> {
            ReservaDAO reservas = new ReservaDAO(con);
            Reserva reserva = reservas.buscarPorId(reservaId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada."));
            // Trava o laboratório e só então relê a reserva: ela pode ter mudado enquanto esperávamos.
            bloquearLaboratorio(con, reserva.getLaboratorioId());
            reserva = reservas.buscarPorId(reservaId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada."));
            if (reserva.getStatus() != StatusReserva.PENDENTE) {
                throw new RegraNegocioException("Só é possível aprovar reservas pendentes.");
            }
            if (!reservas.listarConflitantes(reserva.getLaboratorioId(), reserva.getData(),
                    reserva.getHoraInicio(), reserva.getHoraFim(), reserva.getId()).isEmpty()) {
                throw new ConflitoHorarioException(
                        "Não é possível aprovar: o horário conflita com outra reserva ativa.");
            }
            reservas.atualizarStatus(reserva.getId(), StatusReserva.CONFIRMADA);
            reserva.setStatus(StatusReserva.CONFIRMADA);
            return reserva;
        });
    }


    /** Agenda de um laboratório entre duas datas (reservas pendentes e confirmadas). */
    @Override
    public List<Reserva> agenda(int laboratorioId, LocalDate de, LocalDate ate) {
        return semTransacao(con -> new ReservaDAO(con).listarAgenda(laboratorioId, de, ate));
    }

    /** Todas as reservas do usuário autenticado. */
    @Override
    public List<Reserva> minhasReservas(Usuario usuario) {
        exigirUsuario(usuario);
        return semTransacao(con -> new ReservaDAO(con).listarPorUsuario(usuario.getId()));
    }

    /** Reservas pendentes de aprovação (somente administrador). */
    @Override
    public List<Reserva> pendentes(Usuario admin) {
        exigirAdmin(admin);
        return semTransacao(con -> new ReservaDAO(con).listarPendentes());
    }


    @Override
    public Reserva cancelar(Usuario usuario, int reservaId) {
        exigirUsuario(usuario);
        return emTransacao(con -> {
            ReservaDAO reservas = new ReservaDAO(con);
            Reserva reserva = reservas.buscarPorId(reservaId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada."));
            bloquearLaboratorio(con, reserva.getLaboratorioId());
            reserva = reservas.buscarPorId(reservaId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada."));

            boolean admin = usuario.getPerfil() == Perfil.ADMIN;
            if (!admin && reserva.getUsuarioId() != usuario.getId()) {
                throw new AcessoNegadoException("Você só pode cancelar as suas próprias reservas.");
            }
            if (reserva.getStatus() != StatusReserva.PENDENTE && reserva.getStatus() != StatusReserva.CONFIRMADA) {
                throw new RegraNegocioException("Só é possível cancelar reservas pendentes ou confirmadas.");
            }
            LocalDateTime inicio = LocalDateTime.of(reserva.getData(), reserva.getHoraInicio());
            if (!admin && LocalDateTime.now(relogio).isAfter(inicio.minusHours(1))) {
                throw new RegraNegocioException(
                        "O cancelamento só é permitido até 1 hora antes do início; depois disso, apenas o administrador.");
            }
            reservas.atualizarStatus(reserva.getId(), StatusReserva.CANCELADA);
            reserva.setStatus(StatusReserva.CANCELADA);
            return reserva;
        });
    }

    @Override
    public Reserva recusar(Usuario admin, int reservaId) {
        exigirAdmin(admin);
        return emTransacao(con -> {
            ReservaDAO reservas = new ReservaDAO(con);
            Reserva reserva = reservas.buscarPorId(reservaId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada."));
            bloquearLaboratorio(con, reserva.getLaboratorioId());
            reserva = reservas.buscarPorId(reservaId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada."));
            if (reserva.getStatus() != StatusReserva.PENDENTE) {
                throw new RegraNegocioException("Só é possível recusar reservas pendentes.");
            }
            reservas.atualizarStatus(reserva.getId(), StatusReserva.RECUSADA);
            reserva.setStatus(StatusReserva.RECUSADA);
            return reserva;
        });
    }

    @Override
    public List<Reserva> listarReservas(Usuario usuario, StatusReserva status, Integer laboratorioId) {
        exigirUsuario(usuario);
        if (usuario.getPerfil() != Perfil.ADMIN) {
            return minhasReservas(usuario);
        }
        return semTransacao(con -> new ReservaDAO(con).listarTodas(status, laboratorioId));
    }

    // ---------- apoio ----------

    private void exigirUsuario(Usuario usuario) {
        if (usuario == null || usuario.getId() == null) {
            throw new AcessoNegadoException("Usuário não autenticado.");
        }
    }

    private void exigirAdmin(Usuario usuario) {
        exigirUsuario(usuario);
        if (usuario.getPerfil() != Perfil.ADMIN) {
            throw new AcessoNegadoException("Apenas administradores podem executar esta operação.");
        }
    }

    /** Campos ausentes são erro de dados (400); valores fora das regras são erro de negócio (422). */
    private void exigirDadosBasicos(Reserva pedido) {
        if (pedido == null) {
            throw new DadosInvalidosException("Dados da reserva não informados.");
        }
        List<String> faltando = new ArrayList<>();
        if (pedido.getLaboratorioId() <= 0) {
            faltando.add("laboratório");
        }
        if (pedido.getData() == null) {
            faltando.add("data");
        }
        if (pedido.getHoraInicio() == null) {
            faltando.add("hora de início");
        }
        if (pedido.getHoraFim() == null) {
            faltando.add("hora de fim");
        }
        if (pedido.getFinalidade() == null) {
            faltando.add("finalidade");
        }
        if (!faltando.isEmpty()) {
            throw new DadosInvalidosException(
                    "Campos obrigatórios não informados: " + String.join(", ", faltando) + ".", faltando);
        }
    }

    private Laboratorio bloquearLaboratorio(Connection con, int laboratorioId) throws SQLException {
        return new LaboratorioDAO(con).bloquearPorId(laboratorioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Laboratório não encontrado."));
    }

    /** Regras de formato (validator) + regras de perfil (duração máxima). */
    private void validarRegras(Usuario usuario, Reserva pedido, Laboratorio lab) {
        List<String> erros = new ArrayList<>(validator.validar(pedido, lab));
        int limite = limiteDeHoras(usuario.getPerfil());
        long horas = Duration.between(pedido.getHoraInicio(), pedido.getHoraFim()).toHours();
        if (limite > 0 && horas > limite) {
            erros.add("A reserva de " + usuario.getPerfil().name().toLowerCase()
                    + " pode ter no máximo " + limite + " horas.");
        }
        if (!erros.isEmpty()) {
            throw new RegraNegocioException(String.join(" ", erros), erros);
        }
    }

    /** Aluno: 2 h; professor: 4 h; administrador: sem limite (0). */
    private int limiteDeHoras(Perfil perfil) {
        return switch (perfil) {
            case ALUNO -> 2;
            case PROFESSOR -> 4;
            case ADMIN -> 0;
        };
    }

    /** Reserva de aluno nasce PENDENTE; de professor e administrador nasce CONFIRMADA. */
    private StatusReserva statusInicial(Usuario usuario) {
        return usuario.getPerfil() == Perfil.ALUNO ? StatusReserva.PENDENTE : StatusReserva.CONFIRMADA;
    }

    private Reserva montarReserva(Usuario usuario, Reserva base, LocalDate data,
                                  StatusReserva status, String grupo) {
        Reserva r = new Reserva();
        r.setLaboratorioId(base.getLaboratorioId());
        r.setUsuarioId(usuario.getId());
        r.setData(data);
        r.setHoraInicio(base.getHoraInicio());
        r.setHoraFim(base.getHoraFim());
        r.setParticipantes(base.getParticipantes());
        r.setFinalidade(base.getFinalidade().trim());
        r.setStatus(status);
        r.setCriadaEm(LocalDateTime.now(relogio));
        r.setGrupoRecorrencia(grupo);
        return r;
    }

    @FunctionalInterface
    private interface Operacao<T> {
        T executar(Connection con) throws SQLException;
    }

    /**
     * Executa tudo em uma única transação: commit se der certo, rollback em qualquer falha.
     * A conexão é sempre devolvida (try-with-resources), mesmo com exceção (N03).
     */
    private <T> T emTransacao(Operacao<T> operacao) {
        try (Connection con = ConnectionFactory.obter()) {
            con.setAutoCommit(false);
            con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            try {
                T resultado = operacao.executar(con);
                con.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao acessar o banco de dados.", e);
        }
    }

    /** Consultas simples, sem transação. */
    private <T> T semTransacao(Operacao<T> operacao) {
        try (Connection con = ConnectionFactory.obter()) {
            return operacao.executar(con);
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao acessar o banco de dados.", e);
        }
    }
}
