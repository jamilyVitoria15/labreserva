package br.edu.ifsp.labreserva.web.api;

/**
 * Padrão Command (W05): cada endpoint da API é um Comando. O Front Controller não sabe o que cada
 * um faz; ele só encontra o comando da rota e o executa.
 */
@FunctionalInterface
public interface Comando {

    RespostaApi executar(ContextoApi contexto) throws Exception;
}
