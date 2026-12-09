package br.edu.ifsp.labreserva.web.api;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tabela de rotas (método + caminho -> Comando). Os caminhos aceitam variáveis entre chaves,
 * como /reservas/{id}/aprovar. Acrescentar um endpoint é registrar uma linha; este código não muda.
 */
public final class Roteador {

    /** Rota encontrada: o comando e os valores das variáveis do caminho. */
    public record Resolucao(Comando comando, Map<String, String> parametros) {
    }

    private record Rota(String metodo, String[] segmentos, Comando comando) {
    }

    private final List<Rota> rotas = new ArrayList<>();

    public void registrar(String metodo, String padrao, Comando comando) {
        rotas.add(new Rota(metodo.toUpperCase(), dividir(padrao), comando));
    }

    /** Comando da rota, ou null se nenhuma combinar com método e caminho. */
    public Resolucao resolver(String metodo, String caminho) {
        String[] segmentos = dividir(caminho);
        for (Rota rota : rotas) {
            if (rota.metodo().equals(metodo)) {
                Map<String, String> parametros = combinar(rota.segmentos(), segmentos);
                if (parametros != null) {
                    return new Resolucao(rota.comando(), parametros);
                }
            }
        }
        return null;
    }

    /** Métodos aceitos pelo caminho (para responder 405 em vez de 404 quando só o método está errado). */
    public Set<String> metodosDoCaminho(String caminho) {
        String[] segmentos = dividir(caminho);
        Set<String> metodos = new LinkedHashSet<>();
        for (Rota rota : rotas) {
            if (combinar(rota.segmentos(), segmentos) != null) {
                metodos.add(rota.metodo());
            }
        }
        return metodos;
    }

    private static Map<String, String> combinar(String[] padrao, String[] real) {
        if (padrao.length != real.length) {
            return null;
        }
        Map<String, String> parametros = new HashMap<>();
        for (int i = 0; i < padrao.length; i++) {
            if (padrao[i].startsWith("{") && padrao[i].endsWith("}")) {
                parametros.put(padrao[i].substring(1, padrao[i].length() - 1), real[i]);
            } else if (!padrao[i].equals(real[i])) {
                return null;
            }
        }
        return parametros;
    }

    private static String[] dividir(String caminho) {
        String limpo = caminho == null ? "" : caminho.replaceAll("^/+|/+$", "");
        return limpo.isEmpty() ? new String[0] : limpo.split("/");
    }
}
