package br.edu.ifsp.labreserva.service;

import java.util.List;

/** Conflito de horário com outra reserva ativa (HTTP 409). */
public class ConflitoHorarioException extends AplicacaoException {

    public ConflitoHorarioException(String mensagem) {
        super(mensagem);
    }

    public ConflitoHorarioException(String mensagem, List<String> detalhes) {
        super(mensagem, detalhes);
    }
}
