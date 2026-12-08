package br.edu.ifsp.labreserva.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** D02: consultas agregadas (GROUP BY) do dashboard. Os totais vêm do banco, não de laços em Java. */
public class RelatorioDAO {

    private static final String ATIVAS = "r.status IN ('PENDENTE', 'CONFIRMADA')";

    private final Connection con;

    public RelatorioDAO(Connection con) {
        this.con = con;
    }

    /** Horas ocupadas na semana, por laboratório ativo (inclui os com 0 hora). */
    public Map<String, Double> horasOcupadasPorLaboratorio(LocalDate de, LocalDate ate) throws SQLException {
        String sql = "SELECT l.codigo, COALESCE(SUM(TIME_TO_SEC(TIMEDIFF(r.hora_fim, r.hora_inicio))), 0) / 3600 AS horas "
                + "FROM laboratorios l LEFT JOIN reservas r ON r.laboratorio_id = l.id "
                + "AND r.data BETWEEN ? AND ? AND " + ATIVAS + " "
                + "WHERE l.ativo = TRUE GROUP BY l.id, l.codigo ORDER BY l.codigo";
        Map<String, Double> horas = new LinkedHashMap<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(de));
            ps.setDate(2, java.sql.Date.valueOf(ate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    horas.put(rs.getString("codigo"), rs.getDouble("horas"));
                }
            }
        }
        return horas;
    }

    /** Total de reservas por status. */
    public Map<String, Integer> contarPorStatus() throws SQLException {
        String sql = "SELECT r.status, COUNT(*) AS total FROM reservas r GROUP BY r.status ORDER BY r.status";
        Map<String, Integer> totais = new LinkedHashMap<>();
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                totais.put(rs.getString("status"), rs.getInt("total"));
            }
        }
        return totais;
    }

    /** Os laboratórios com mais reservas ativas, do maior para o menor. */
    public Map<String, Integer> laboratoriosMaisUsados(int limite) throws SQLException {
        String sql = "SELECT l.codigo, COUNT(*) AS total FROM reservas r JOIN laboratorios l ON l.id = r.laboratorio_id "
                + "WHERE " + ATIVAS + " GROUP BY l.id, l.codigo ORDER BY total DESC, l.codigo LIMIT ?";
        Map<String, Integer> ranking = new LinkedHashMap<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ranking.put(rs.getString("codigo"), rs.getInt("total"));
                }
            }
        }
        return ranking;
    }

    /** Hora de início com mais reservas ativas, ou null se não houver reservas. */
    public Integer horaDeMaiorProcura() throws SQLException {
        String sql = "SELECT HOUR(r.hora_inicio) AS hora, COUNT(*) AS total FROM reservas r "
                + "WHERE " + ATIVAS + " GROUP BY HOUR(r.hora_inicio) ORDER BY total DESC, hora LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt("hora") : null;
        }
    }
}
