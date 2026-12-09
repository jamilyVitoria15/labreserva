package br.edu.ifsp.labreserva.dao;

import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReservaDAO {

    private static final String COLUNAS =
            "id, laboratorio_id, usuario_id, data, hora_inicio, hora_fim, "
            + "participantes, finalidade, status, criada_em, grupo_recorrencia";

    // Reservas "ativas" são as que ocupam a agenda (regra 4 da seção 2).
    private static final String ATIVAS = "status IN ('PENDENTE', 'CONFIRMADA')";

    private final Connection conexao;

    public ReservaDAO(Connection conexao) {
        this.conexao = conexao;
    }

    /** Insere a reserva e devolve o mesmo objeto com o id gerado pelo banco (J04). */
    public Reserva inserir(Reserva reserva) throws SQLException {
        if (reserva.getCriadaEm() == null) {
            reserva.setCriadaEm(LocalDateTime.now());
        }
        String sql = "INSERT INTO reservas (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, "
                + "participantes, finalidade, status, criada_em, grupo_recorrencia) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, reserva.getLaboratorioId());
            ps.setInt(2, reserva.getUsuarioId());
            ps.setDate(3, Date.valueOf(reserva.getData()));
            ps.setTime(4, Time.valueOf(reserva.getHoraInicio()));
            ps.setTime(5, Time.valueOf(reserva.getHoraFim()));
            ps.setInt(6, reserva.getParticipantes());
            ps.setString(7, reserva.getFinalidade());
            ps.setString(8, reserva.getStatus().name());
            ps.setTimestamp(9, Timestamp.valueOf(reserva.getCriadaEm()));
            if (reserva.getGrupoRecorrencia() == null) {
                ps.setNull(10, Types.VARCHAR);
            } else {
                ps.setString(10, reserva.getGrupoRecorrencia());
            }
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    reserva.setId(chaves.getInt(1));
                }
            }
        }
        return reserva;
    }

    public Optional<Reserva> buscarPorId(int id) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM reservas WHERE id = ?";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    /** J03: agenda de um laboratório em um intervalo de datas (apenas reservas ativas). */
    public List<Reserva> listarAgenda(int laboratorioId, LocalDate de, LocalDate ate) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM reservas "
                + "WHERE laboratorio_id = ? AND data BETWEEN ? AND ? AND " + ATIVAS + " "
                + "ORDER BY data, hora_inicio";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, laboratorioId);
            ps.setDate(2, Date.valueOf(de));
            ps.setDate(3, Date.valueOf(ate));
            return executarLista(ps);
        }
    }

    /** J03: todas as reservas de um usuário, das mais recentes para as mais antigas. */
    public List<Reserva> listarPorUsuario(int usuarioId) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM reservas WHERE usuario_id = ? "
                + "ORDER BY data DESC, hora_inicio DESC";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            return executarLista(ps);
        }
    }

    /** J03: reservas pendentes de aprovação, das mais próximas para as mais distantes. */
    public List<Reserva> listarPendentes() throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM reservas WHERE status = 'PENDENTE' "
                + "ORDER BY data, hora_inicio, id";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            return executarLista(ps);
        }
    }

    /** A01: todas as reservas, com filtros opcionais de status e laboratório (uso do administrador). */
    public List<Reserva> listarTodas(StatusReserva status, Integer laboratorioId) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT " + COLUNAS + " FROM reservas WHERE 1 = 1");
        if (status != null) {
            sql.append(" AND status = ?");
        }
        if (laboratorioId != null) {
            sql.append(" AND laboratorio_id = ?");
        }
        sql.append(" ORDER BY data DESC, hora_inicio DESC, id DESC");
        try (PreparedStatement ps = conexao.prepareStatement(sql.toString())) {
            int i = 1;
            if (status != null) {
                ps.setString(i++, status.name());
            }
            if (laboratorioId != null) {
                ps.setInt(i, laboratorioId);
            }
            return executarLista(ps);
        }
    }

    /** J03: reservas ativas que se sobrepõem a uma faixa de horário. */
    public List<Reserva> listarConflitantes(int laboratorioId, LocalDate data,
                                            LocalTime inicio, LocalTime fim) throws SQLException {
        return listarConflitantes(laboratorioId, data, inicio, fim, 0);
    }

    /**
     * J03: igual ao anterior, mas ignora a reserva {@code ignorarId}
     * (usado ao aprovar uma pendente, para ela não conflitar consigo mesma).
     * Passe 0 para não ignorar nenhuma.
     * Há sobreposição quando: inicio_existente &lt; fim_novo E fim_existente &gt; inicio_novo.
     * Assim, uma reserva que termina às 10:00 não conflita com outra que começa às 10:00.
     */
    public List<Reserva> listarConflitantes(int laboratorioId, LocalDate data,
                                            LocalTime inicio, LocalTime fim,
                                            int ignorarId) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM reservas "
                + "WHERE laboratorio_id = ? AND data = ? AND " + ATIVAS + " "
                + "AND hora_inicio < ? AND hora_fim > ? AND id <> ? "
                + "ORDER BY hora_inicio";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, laboratorioId);
            ps.setDate(2, Date.valueOf(data));
            ps.setTime(3, Time.valueOf(fim));
            ps.setTime(4, Time.valueOf(inicio));
            ps.setInt(5, ignorarId);
            return executarLista(ps);
        }
    }

    /** Conta as reservas ativas do usuário que ainda não começaram (limite do aluno: 2). */
    public int contarFuturasAtivas(int usuarioId, LocalDateTime agora) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservas WHERE usuario_id = ? AND " + ATIVAS + " "
                + "AND (data > ? OR (data = ? AND hora_inicio > ?))";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setDate(2, Date.valueOf(agora.toLocalDate()));
            ps.setDate(3, Date.valueOf(agora.toLocalDate()));
            ps.setTime(4, Time.valueOf(agora.toLocalTime()));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Altera o status de uma reserva; devolve false se o id não existir. */
    public boolean atualizarStatus(int id, StatusReserva status) throws SQLException {
        String sql = "UPDATE reservas SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Reserva> executarLista(PreparedStatement ps) throws SQLException {
        List<Reserva> reservas = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                reservas.add(mapear(rs));
            }
        }
        return reservas;
    }

    private Reserva mapear(ResultSet rs) throws SQLException {
        Reserva r = new Reserva();
        r.setId(rs.getInt("id"));
        r.setLaboratorioId(rs.getInt("laboratorio_id"));
        r.setUsuarioId(rs.getInt("usuario_id"));
        r.setData(rs.getDate("data").toLocalDate());
        r.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
        r.setHoraFim(rs.getTime("hora_fim").toLocalTime());
        r.setParticipantes(rs.getInt("participantes"));
        r.setFinalidade(rs.getString("finalidade"));
        r.setStatus(StatusReserva.valueOf(rs.getString("status")));
        r.setCriadaEm(rs.getTimestamp("criada_em").toLocalDateTime());
        r.setGrupoRecorrencia(rs.getString("grupo_recorrencia"));
        return r;
    }
}
