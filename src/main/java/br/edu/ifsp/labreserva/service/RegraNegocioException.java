package br.edu.ifsp.labreserva.service;

import java.util.List;

/** Regra de negócio violada (antecedência, duração, limite, prazo...) (HTTP 422). */
public class RegraNegocioException extends AplicacaoException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }

    public RegraNegocioException(String mensagem, List<String> detalhes) {
        super(mensagem, detalhes);
    }
}
