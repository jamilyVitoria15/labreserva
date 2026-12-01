package br.edu.ifsp.labreserva.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica de conexões PROVISÓRIA, usada na entrega parcial.
 * Na entrega final (N01-N03) será substituída por lookup JNDI do DataSource.
 */
public final class ConnectionFactory {

    // Ajuste a porta se o seu MySQL não estiver na 3306.
    private static final String URL =
            "jdbc:mysql://localhost:3306/labreserva?useUnicode=true&characterEncoding=UTF-8";
    private static final String USUARIO = "labreserva";
    private static final String SENHA = "labreserva123"; // senha de exemplo, não é real

    private ConnectionFactory() {
    }

    public static Connection obter() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
