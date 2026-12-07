package br.edu.ifsp.labreserva.web;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Cookies da aplicação: e-mail lembrado no login (S04) e último laboratório consultado (S05). */
public final class Cookies {

    private static final String EMAIL_LEMBRADO = "emailLembrado";
    private static final String ULTIMO_LAB = "ultimoLab";
    private static final int TRINTA_DIAS = 30 * 24 * 60 * 60;

    private Cookies() {
    }

    /** S04: devolve o e-mail lembrado, ou "" se não houver. */
    public static String lerEmailLembrado(HttpServletRequest req) {
        String valor = ler(req, EMAIL_LEMBRADO);
        return valor == null ? "" : URLDecoder.decode(valor, StandardCharsets.UTF_8);
    }

    /** S04: guarda SÓ o e-mail (nunca a senha), por 30 dias. */
    public static void gravarEmailLembrado(HttpServletRequest req, HttpServletResponse res, String email) {
        adicionar(req, res, EMAIL_LEMBRADO, URLEncoder.encode(email, StandardCharsets.UTF_8), TRINTA_DIAS);
    }

    public static void apagarEmailLembrado(HttpServletRequest req, HttpServletResponse res) {
        adicionar(req, res, EMAIL_LEMBRADO, "", 0);
    }

    /** S05: id do último laboratório consultado na agenda, ou null se não houver (ou for inválido). */
    public static Integer lerUltimoLab(HttpServletRequest req) {
        String valor = ler(req, ULTIMO_LAB);
        if (valor == null) {
            return null;
        }
        try {
            return Integer.valueOf(valor);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** S05: lembra o último laboratório por 30 dias; sobrevive ao logout e à expiração da sessão. */
    public static void gravarUltimoLab(HttpServletRequest req, HttpServletResponse res, int laboratorioId) {
        adicionar(req, res, ULTIMO_LAB, String.valueOf(laboratorioId), TRINTA_DIAS);
    }


    private static String ler(HttpServletRequest req, String nome) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (nome.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    /** HttpOnly (JavaScript não lê), SameSite=Lax, restrito ao contexto da aplicação. */
    private static void adicionar(HttpServletRequest req, HttpServletResponse res,
                                  String nome, String valor, int segundos) {
        Cookie cookie = new Cookie(nome, valor);
        cookie.setHttpOnly(true);
        cookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
        cookie.setMaxAge(segundos);
        cookie.setSecure(req.isSecure());
        cookie.setAttribute("SameSite", "Lax");
        res.addCookie(cookie);
    }
}
