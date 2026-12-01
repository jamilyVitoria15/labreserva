package br.edu.ifsp.labreserva.dao;

import br.edu.ifsp.labreserva.model.Laboratorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LaboratorioDAO {

    private static final String COLUNAS = "id, codigo, nome, capacidade, recursos, ativo";

    private final Connection conexao;

    public LaboratorioDAO(Connection conexao) {
        this.conexao = conexao;
    }

    /** Insere o laboratório e devolve o mesmo objeto com o id gerado pelo banco (J04). */
    public Laboratorio inserir(Laboratorio lab) throws SQLException {
        String sql = "INSERT INTO laboratorios (codigo, nome, capacidade, recursos, ativo) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, lab.getCodigo());
            ps.setString(2, lab.getNome());
            ps.setInt(3, lab.getCapacidade());
            ps.setString(4, lab.getRecursos());
            ps.setBoolean(5, lab.isAtivo());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    lab.setId(chaves.getInt(1));
                }
            }
        }
        return lab;
    }

    /** Atualiza o laboratório; devolve false se o id não existir. */
    public boolean atualizar(Laboratorio lab) throws SQLException {
        String sql = "UPDATE laboratorios SET codigo = ?, nome = ?, capacidade = ?, recursos = ?, ativo = ? WHERE id = ?";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, lab.getCodigo());
            ps.setString(2, lab.getNome());
            ps.setInt(3, lab.getCapacidade());
            ps.setString(4, lab.getRecursos());
            ps.setBoolean(5, lab.isAtivo());
            ps.setInt(6, lab.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public Optional<Laboratorio> buscarPorId(int id) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM laboratorios WHERE id = ?";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public Optional<Laboratorio> buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM laboratorios WHERE codigo = ?";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public List<Laboratorio> listarTodos() throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM laboratorios ORDER BY codigo";
        List<Laboratorio> labs = new ArrayList<>();
        try (PreparedStatement ps = conexao.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                labs.add(mapear(rs));
            }
        }
        return labs;
    }

    /**
     * Busca o laboratório e bloqueia a linha até o fim da transação (SELECT ... FOR UPDATE).
     * Usado em J05-J07 para serializar as reservas de um mesmo laboratório:
     * duas requisições simultâneas passam por aqui uma de cada vez.
     */
    public Optional<Laboratorio> bloquearPorId(int id) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM laboratorios WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    private Laboratorio mapear(ResultSet rs) throws SQLException {
        Laboratorio l = new Laboratorio();
        l.setId(rs.getInt("id"));
        l.setCodigo(rs.getString("codigo"));
        l.setNome(rs.getString("nome"));
        l.setCapacidade(rs.getInt("capacidade"));
        l.setRecursos(rs.getString("recursos"));
        l.setAtivo(rs.getBoolean("ativo"));
        return l;
    }
}
