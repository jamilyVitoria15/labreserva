package br.edu.ifsp.labreserva.web.api;

/** Resultado de um comando: status HTTP e o objeto que vira JSON (pode ser nulo). */
public final class RespostaApi {

    private final int status;
    private final Object corpo;

    private RespostaApi(int status, Object corpo) {
        this.status = status;
        this.corpo = corpo;
    }

    public static RespostaApi ok(Object corpo) {
        return new RespostaApi(200, corpo);
    }

    public static RespostaApi criado(Object corpo) {
        return new RespostaApi(201, corpo);
    }

    public static RespostaApi semConteudo() {
        return new RespostaApi(204, null);
    }

    public int getStatus() {
        return status;
    }

    public Object getCorpo() {
        return corpo;
    }
}
