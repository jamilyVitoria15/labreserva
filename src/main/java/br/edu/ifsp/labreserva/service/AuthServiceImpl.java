package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.UsuarioDAO;
import br.edu.ifsp.labreserva.model.Usuario;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

/**
 * S01: login por e-mail e senha. A senha fica armazenada como hash BCrypt e a mensagem de erro
 * é a MESMA para e-mail inexistente e senha errada, para não revelar quais e-mails estão cadastrados.
 * Não conhece HTTP nem sessão: quem guarda o resultado é o controller.
 */
public class AuthServiceImpl implements AuthService {

    private static final String MENSAGEM = "E-mail ou senha inválidos.";

    /**
     * Hash de uma senha qualquer. Quando o e-mail não existe, comparamos contra ele só para gastar
     * o mesmo tempo de um login com e-mail existente (evita descobrir e-mails pelo tempo de resposta).
     */
    private static final String HASH_FALSO = "$2a$10$abcdefghijklmnopqrstuu4GiwOG/hJykbcxOdaNQqlq2A2t0sW0m";

    @Override
    public Usuario autenticar(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isEmpty()) {
            throw new CredenciaisInvalidasException(MENSAGEM);
        }
        Optional<Usuario> encontrado = buscarPorEmail(email.trim());
        String hash = encontrado.map(Usuario::getSenhaHash).orElse(HASH_FALSO);
        boolean senhaConfere = BCrypt.checkpw(senha, hash);
        if (encontrado.isEmpty() || !senhaConfere) {
            throw new CredenciaisInvalidasException(MENSAGEM);
        }
        return encontrado.get();
    }

    /** Gera o hash BCrypt de uma senha (para cadastrar usuários e gerar dados de teste). */
    public static String gerarHash(String senha) {
        return BCrypt.hashpw(senha, BCrypt.gensalt());
    }

    private Optional<Usuario> buscarPorEmail(String email) {
        try (Connection con = ConnectionFactory.obter()) {
            return new UsuarioDAO(con).buscarPorEmail(email);
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao acessar o banco de dados.", e);
        }
    }
}
