package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.dto.UsuarioLogado;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import com.google.gson.JsonParseException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;

/** O que um Comando enxerga da requisição: parâmetros da rota, da URL, corpo JSON e usuário logado. */
public final class ContextoApi {

    private final HttpServletRequest requisicao;
    private final Map<String, String> parametrosRota;

    ContextoApi(HttpServletRequest requisicao, Map<String, String> parametrosRota) {
        this.requisicao = requisicao;
        this.parametrosRota = parametrosRota;
    }

    /** Valor de {nome} na rota, por exemplo {id} em /reservas/{id}/aprovar. */
    public String parametroRota(String nome) {
        return parametrosRota.get(nome);
    }

    /** Parâmetro numérico da rota; texto que não seja número vira 400. */
    public int idDaRota(String nome) {
        try {
            return Integer.parseInt(parametrosRota.get(nome));
        } catch (NumberFormatException e) {
            throw new DadosInvalidosException("O identificador '" + nome + "' deve ser um número.");
        }
    }

    /** Parâmetro da query string (?lab=1), ou null. */
    public String parametro(String nome) {
        return requisicao.getParameter(nome);
    }

    /** Lê o corpo JSON como o tipo pedido; corpo vazio ou malformado vira 400. */
    public <T> T corpo(Class<T> tipo) {
        try (BufferedReader leitor = requisicao.getReader()) {
            StringBuilder texto = new StringBuilder();
            String linha;
            while ((linha = leitor.readLine()) != null) {
                texto.append(linha);
            }
            if (texto.toString().isBlank()) {
                throw new DadosInvalidosException("O corpo da requisição está vazio.");
            }
            T valor = Json.GSON.fromJson(texto.toString(), tipo);
            if (valor == null) {
                throw new DadosInvalidosException("O corpo da requisição está vazio.");
            }
            return valor;
        } catch (JsonParseException e) {
            throw new DadosInvalidosException("JSON inválido: " + e.getMessage());
        } catch (IOException e) {
            throw new DadosInvalidosException("Não foi possível ler o corpo da requisição.");
        }
    }

    /** Quantos usuários autenticados estão on-line (contador mantido pelo SessoesListener). */
    public int usuariosOnline() {
        Object contador = requisicao.getServletContext().getAttribute("usuariosOnline");
        return contador instanceof java.util.concurrent.atomic.AtomicInteger n ? n.get() : 0;
    }

    /** Abre a sessão do usuário autenticado: novo identificador (evita fixação) e só id, nome e perfil. */
    public void iniciarSessao(Usuario usuario) {
        HttpSession sessao = requisicao.getSession();
        requisicao.changeSessionId();
        sessao.setAttribute(UsuarioLogado.ATRIBUTO_SESSAO, new UsuarioLogado(usuario));
    }

    /** Encerra a sessão, se existir. */
    public void encerrarSessao() {
        HttpSession sessao = requisicao.getSession(false);
        if (sessao != null) {
            sessao.invalidate();
        }
    }

    /** Usuário da sessão (só id, nome e perfil), ou null se não houver sessão. */
    public Usuario usuario() {
        HttpSession sessao = requisicao.getSession(false);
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
}
