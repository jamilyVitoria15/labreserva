package br.edu.ifsp.labreserva.dao;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * N02: as conexões vêm do pool (DataSource) declarado no META-INF/context.xml e obtido por JNDI.
 * Esta classe não abre conexões diretamente com o driver.
 *
 * Fora do Tomcat (o importador de linha de comando) não existe JNDI; ele informa o seu próprio
 * DataSource com {@link #usar(DataSource)} antes de usar os serviços.
 */
public final class ConnectionFactory {

    private static final String NOME_JNDI = "java:comp/env/jdbc/LabReservaDB";

    private static volatile DataSource dataSource;

    private ConnectionFactory() {
    }

    /** Define o DataSource manualmente (usado só pelo importador, que roda fora do Tomcat). */
    public static void usar(DataSource fonte) {
        dataSource = fonte;
    }

    public static Connection obter() throws SQLException {
        return fonte().getConnection();
    }

    private static DataSource fonte() throws SQLException {
        DataSource atual = dataSource;
        if (atual == null) {
            synchronized (ConnectionFactory.class) {
                if (dataSource == null) {
                    try {
                        dataSource = (DataSource) new InitialContext().lookup(NOME_JNDI);
                    } catch (NamingException e) {
                        throw new SQLException("DataSource " + NOME_JNDI + " não encontrado: " + e.getMessage(), e);
                    }
                }
                atual = dataSource;
            }
        }
        return atual;
    }
}
