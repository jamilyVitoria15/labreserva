package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import java.time.LocalDate;
import java.util.List;

/**
 * Contrato (L01) de ReservaService. Quem usa o serviço depende desta interface; a regra mora em ReservaServiceImpl.
 */
public interface ReservaService {

    /**
     * J05: cria uma reserva. A verificação de conflito e a inserção acontecem na MESMA transação,
     * com a linha do laboratório travada (SELECT ... FOR UPDATE). Assim, duas requisições
     * simultâneas para a mesma faixa não geram duas reservas: a segunda espera a primeira
     * terminar e então enxerga o conflito.
     */
    Reserva reservar(Usuario usuario, Reserva pedido);

    /**
     * J06: reserva recorrente (professor e administrador): a mesma faixa, toda semana,
     * por 2 a 8 semanas. É tudo ou nada: se qualquer semana conflitar, nenhuma reserva é gravada
     * e o erro informa as datas que falharam.
     * As regras de formato (inclusive a antecedência de 30 dias) valem para a PRIMEIRA data;
     * as semanas seguintes só precisam estar livres.
     */
    List<Reserva> reservarRecorrente(Usuario usuario, Reserva modelo, int semanas);

    /**
     * J07: aprova uma reserva pendente. Verifica os conflitos DE NOVO (a situação pode ter mudado
     * desde o pedido) e altera o status na mesma transação.
     */
    Reserva aprovar(Usuario admin, int reservaId);

    /** Agenda de um laboratório entre duas datas (reservas pendentes e confirmadas). */
    List<Reserva> agenda(int laboratorioId, LocalDate de, LocalDate ate);

    /** Todas as reservas do usuário autenticado. */
    List<Reserva> minhasReservas(Usuario usuario);

    /** Reservas pendentes de aprovação (somente administrador). */
    List<Reserva> pendentes(Usuario admin);

    /**
     * Regra 6: o dono cancela até 1 hora antes do início; depois disso, só o administrador,
     * que cancela qualquer reserva a qualquer momento. A reserva cancelada libera a faixa.
     */
    Reserva cancelar(Usuario usuario, int reservaId);

    /** Regra 7: o administrador recusa uma reserva pendente. */
    Reserva recusar(Usuario admin, int reservaId);

    /**
     * A01: lista de reservas. O administrador vê todas (com filtros opcionais de status e laboratório);
     * os demais perfis veem só as suas.
     */
    List<Reserva> listarReservas(Usuario usuario, StatusReserva status, Integer laboratorioId);
}
