package br.edu.ifsp.labreserva.service;

import java.util.List;

/** Falha de autenticação: e-mail inexistente ou senha errada (HTTP 401). */
public class CredenciaisInvalidasException extends AplicacaoException {

    public CredenciaisInvalidasException(String mensagem) {
        super(mensagem);
    }

    public CredenciaisInvalidasException(String mensagem, List<String> detalhes) {
        super(mensagem, detalhes);
    }
}
