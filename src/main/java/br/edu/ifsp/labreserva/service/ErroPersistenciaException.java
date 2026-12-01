package br.edu.ifsp.labreserva.service;

/** Falha inesperada ao acessar o banco de dados (HTTP 500). */
public class ErroPersistenciaException extends RuntimeException {

    public ErroPersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
