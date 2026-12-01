package br.edu.ifsp.labreserva.service;

import java.util.List;

/** Perfil sem permissão para a operação (HTTP 403). */
public class AcessoNegadoException extends AplicacaoException {

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }

    public AcessoNegadoException(String mensagem, List<String> detalhes) {
        super(mensagem, detalhes);
    }
}
