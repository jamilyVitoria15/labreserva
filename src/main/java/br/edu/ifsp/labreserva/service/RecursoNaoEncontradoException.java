package br.edu.ifsp.labreserva.service;

import java.util.List;

/** Registro não encontrado (HTTP 404). */
public class RecursoNaoEncontradoException extends AplicacaoException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    public RecursoNaoEncontradoException(String mensagem, List<String> detalhes) {
        super(mensagem, detalhes);
    }
}
