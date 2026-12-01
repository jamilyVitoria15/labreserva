package br.edu.ifsp.labreserva.service;

import java.util.List;

/**
 * Base das exceções de negócio. A web e a API traduzem cada subclasse
 * para um status HTTP; os serviços nunca conhecem HTTP.
 */
public class AplicacaoException extends RuntimeException {

    private final List<String> detalhes;

    public AplicacaoException(String mensagem) {
        this(mensagem, List.of());
    }

    public AplicacaoException(String mensagem, List<String> detalhes) {
        super(mensagem);
        this.detalhes = List.copyOf(detalhes);
    }

    public List<String> getDetalhes() {
        return detalhes;
    }
}
