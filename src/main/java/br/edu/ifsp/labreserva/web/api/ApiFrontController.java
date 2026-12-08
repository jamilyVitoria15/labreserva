package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.service.AplicacaoException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Front Controller da API (W05): TODA requisição /api/* entra por aqui. Ele escolhe o Comando pela
 * tabela de rotas, executa, converte o resultado em JSON e traduz as exceções em status HTTP.
 * Os filtros (autenticação, autorização) já rodaram antes, porque o mapeamento deles é /*.
 */
@WebServlet("/api/*")
public class ApiFrontController extends HttpServlet {

    private final Roteador roteador = new Roteador();

    @Override
    public void init() {
        RegistroDeComandos.registrar(roteador);
    }

    /** Sobrescreve service() para tratar todos os métodos (GET, POST, PUT, PATCH, DELETE) no mesmo lugar. */
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String metodo = req.getMethod().toUpperCase();
        String caminho = req.getPathInfo() == null ? "/" : req.getPathInfo();
        try {
            Roteador.Resolucao rota = roteador.resolver(metodo, caminho);
            if (rota == null) {
                Set<String> permitidos = roteador.metodosDoCaminho(caminho);
                if (permitidos.isEmpty()) {
                    responderErro(res, 404, "Endpoint não encontrado.", null);
                } else {
                    res.setHeader("Allow", String.join(", ", permitidos));
                    responderErro(res, 405, "Método " + metodo + " não permitido neste endpoint.", null);
                }
                return;
            }
            RespostaApi resposta = rota.comando().executar(new ContextoApi(req, rota.parametros()));
            responder(res, resposta.getStatus(), resposta.getCorpo());
        } catch (AplicacaoException e) {
            int status = MapeadorErros.statusDe(e);
            if (status == 500) {
                e.printStackTrace();   // o detalhe vai para o log; o cliente recebe só uma mensagem genérica
                responderErro(res, 500, "Erro interno ao processar a requisição.", null);
            } else {
                responderErro(res, status, e.getMessage(), e.getDetalhes());
            }
        } catch (Exception e) {
            e.printStackTrace();
            responderErro(res, 500, "Erro interno ao processar a requisição.", null);
        }
    }

    private void responderErro(HttpServletResponse res, int status, String mensagem, List<String> detalhes)
            throws IOException {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("erro", mensagem);
        if (detalhes != null && !detalhes.isEmpty()) {
            corpo.put("detalhes", detalhes);
        }
        responder(res, status, corpo);
    }

    private void responder(HttpServletResponse res, int status, Object corpo) throws IOException {
        res.setStatus(status);
        if (corpo == null) {
            return;
        }
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write(Json.GSON.toJson(corpo));
    }
}
