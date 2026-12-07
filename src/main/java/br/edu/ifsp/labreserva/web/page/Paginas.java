package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioLogado;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Apoio comum aos Page Controllers: usuário da sessão, forward, redirect com mensagem (PRG). */
final class Paginas {

    private static final String FLASH = "flash";

    private Paginas() {
    }

    /** Usuário para passar aos serviços (só id, nome e perfil são preenchidos). */
    static Usuario usuarioDaSessao(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        Object atributo = sessao == null ? null : sessao.getAttribute(UsuarioLogado.ATRIBUTO_SESSAO);
        if (!(atributo instanceof UsuarioLogado logado)) {
            return null;
        }
        Usuario usuario = new Usuario();
        usuario.setId(logado.getId());
        usuario.setNome(logado.getNome());
        usuario.setPerfil(logado.getPerfil());
        return usuario;
    }

    /** Forward para uma JSP. Antes, move a mensagem "de uma vez só" da sessão para a requisição. */
    static void encaminhar(HttpServletRequest req, HttpServletResponse res, String jsp)
            throws ServletException, IOException {
        transferirMensagem(req);
        req.getRequestDispatcher("/WEB-INF/jsp/" + jsp + ".jsp").forward(req, res);
    }

    /** PRG (W03): guarda a mensagem de confirmação e redireciona; a próxima página a exibe uma única vez. */
    static void redirecionar(HttpServletRequest req, HttpServletResponse res, String caminho, String mensagem)
            throws IOException {
        req.getSession().setAttribute(FLASH, mensagem);
        res.sendRedirect(req.getContextPath() + caminho);
    }

    private static void transferirMensagem(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        if (sessao == null) {
            return;
        }
        Object mensagem = sessao.getAttribute(FLASH);
        if (mensagem != null) {
            req.setAttribute("mensagem", mensagem);
            sessao.removeAttribute(FLASH);
        }
    }

    /** Mensagens de uma exceção da aplicação: os detalhes, se houver, ou a mensagem principal. */
    static List<String> mensagens(AplicacaoException e) {
        return e.getDetalhes().isEmpty() ? List.of(e.getMessage()) : e.getDetalhes();
    }

    static Map<Integer, String> codigosPorId(List<Laboratorio> laboratorios) {
        Map<Integer, String> codigos = new HashMap<>();
        for (Laboratorio lab : laboratorios) {
            codigos.put(lab.getId(), lab.getCodigo());
        }
        return codigos;
    }

    /** Converte texto em número; devolve o padrão se estiver vazio ou inválido. */
    static int lerInt(String texto, int padrao) {
        if (texto == null || texto.isBlank()) {
            return padrao;
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return padrao;
        }
    }
}
