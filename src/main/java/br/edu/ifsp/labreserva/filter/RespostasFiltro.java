package br.edu.ifsp.labreserva.filter;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Respostas de erro em JSON no formato da API: {"erro": "..."} (W06). */
final class RespostasFiltro {

    private RespostasFiltro() {
    }

    static void erroJson(HttpServletResponse res, int status, String mensagem) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write("{\"erro\": \"" + escapar(mensagem) + "\"}");
    }

    private static String escapar(String texto) {
        StringBuilder sb = new StringBuilder();
        for (char c : texto.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }
}
