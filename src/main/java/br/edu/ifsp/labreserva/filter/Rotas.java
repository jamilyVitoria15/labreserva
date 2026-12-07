package br.edu.ifsp.labreserva.filter;

import jakarta.servlet.http.HttpServletRequest;

/** Regras de roteamento compartilhadas pelos filtros. */
final class Rotas {

    private Rotas() {
    }

    /**
     * Caminho já decodificado e normalizado pelo contêiner (servletPath + pathInfo), sem o contexto.
     * É mais seguro que o getRequestURI, que vem "cru" (com ";jsessionid", "//", "..").
     */
    static String caminho(HttpServletRequest req) {
        String servletPath = req.getServletPath() == null ? "" : req.getServletPath();
        String pathInfo = req.getPathInfo() == null ? "" : req.getPathInfo();
        return servletPath + pathInfo;
    }

    static boolean ehApi(String caminho) {
        return caminho.equals("/api") || caminho.startsWith("/api/");
    }

    /** Rotas liberadas sem login: a tela de login, o estilo, o login da API e a API pública. */
    static boolean ehPublica(String caminho) {
        return caminho.equals("/login")
                || caminho.startsWith("/css/")
                || caminho.equals("/api/auth/login")
                || caminho.startsWith("/api/publico/");
    }

    /** Rotas que exigem perfil ADMIN: /admin/*, e as rotas administrativas da API (seção 5.2). */
    static boolean ehAdministrativa(String metodo, String caminho) {
        if (caminho.equals("/admin") || caminho.startsWith("/admin/")) {
            return true;
        }
        if (caminho.equals("/api/dashboard")) {
            return true;
        }
        if (caminho.equals("/api/laboratorios")) {
            return metodo.equalsIgnoreCase("POST");
        }
        if (caminho.startsWith("/api/laboratorios/")) {
            return !metodo.equalsIgnoreCase("GET");
        }
        return caminho.matches("/api/reservas/\\d+/(aprovar|recusar)");
    }
}
