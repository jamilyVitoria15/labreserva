package br.edu.ifsp.labreserva.service;

import java.util.List;

/** Dados obrigatórios ausentes ou malformados (HTTP 400). */
public class DadosInvalidosException extends AplicacaoException {

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }

    public DadosInvalidosException(String mensagem, List<String> detalhes) {
        super(mensagem, detalhes);
    }
}
