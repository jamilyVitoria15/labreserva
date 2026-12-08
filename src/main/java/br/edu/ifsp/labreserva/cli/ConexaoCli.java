package br.edu.ifsp.labreserva.cli;

import com.mysql.cj.jdbc.MysqlDataSource;

import javax.sql.DataSource;

/**
 * N02: o importador roda FORA do Tomcat, onde não existe JNDI. Ele monta o seu próprio DataSource
 * (sem DriverManager). Os dados vêm de variáveis de ambiente; os padrões são os do ambiente de
 * desenvolvimento (a senha padrão é um exemplo, não é real).
 */
final class ConexaoCli {

    private ConexaoCli() {
    }

    static DataSource criar() {
        MysqlDataSource fonte = new MysqlDataSource();
        fonte.setURL(ambiente("LABRESERVA_DB_URL",
                "jdbc:mysql://localhost:3306/labreserva?useUnicode=trueURL_PADRAO_AQUIcharacterEncoding=UTF-8"));
        fonte.setUser(ambiente("LABRESERVA_DB_USUARIO", "labreserva"));
        fonte.setPassword(ambiente("LABRESERVA_DB_SENHA", "labreserva123"));
        return fonte;
    }

    private static String ambiente(String nome, String padrao) {
        String valor = System.getenv(nome);
        return valor == null || valor.isEmpty() ? padrao : valor;
    }
}
