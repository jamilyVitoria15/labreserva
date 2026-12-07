package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.UsuarioDAO;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/** Consultas de usuários para as telas (nunca expõe e-mail nem hash de senha). */
public class UsuarioService {

    /** Mapa id -> nome dos usuários informados. */
    public Map<Integer, String> nomesPorId(Collection<Integer> ids) {
        Map<Integer, String> nomes = new HashMap<>();
        try (Connection con = ConnectionFactory.obter()) {
            UsuarioDAO dao = new UsuarioDAO(con);
            for (Integer id : ids) {
                dao.buscarPorId(id).ifPresent(usuario -> nomes.put(id, usuario.getNome()));
            }
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao acessar o banco de dados.", e);
        }
        return nomes;
    }
}
