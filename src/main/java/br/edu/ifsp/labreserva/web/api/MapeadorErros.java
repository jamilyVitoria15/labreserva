package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.service.AcessoNegadoException;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.ConflitoHorarioException;
import br.edu.ifsp.labreserva.service.CredenciaisInvalidasException;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.RecursoNaoEncontradoException;
import br.edu.ifsp.labreserva.service.RegraNegocioException;

/** Traduz as exceções da aplicação em status HTTP. Fica na web: os serviços não conhecem HTTP. */
public final class MapeadorErros {

    private MapeadorErros() {
    }

    public static int statusDe(AplicacaoException e) {
        if (e instanceof ConflitoHorarioException) {
            return 409;
        }
        if (e instanceof RegraNegocioException) {
            return 422;
        }
        if (e instanceof RecursoNaoEncontradoException) {
            return 404;
        }
        if (e instanceof AcessoNegadoException) {
            return 403;
        }
        if (e instanceof DadosInvalidosException) {
            return 400;
        }
        if (e instanceof CredenciaisInvalidasException) {
            return 401;
        }
        return 500;   // ErroPersistenciaException e qualquer outra
    }
}
