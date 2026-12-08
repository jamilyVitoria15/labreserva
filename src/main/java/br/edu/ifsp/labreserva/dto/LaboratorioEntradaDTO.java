package br.edu.ifsp.labreserva.dto;

/** Entrada JSON de POST e PUT /api/laboratorios. */
public class LaboratorioEntradaDTO {

    private String codigo;
    private String nome;
    private int capacidade;
    private String recursos;
    private Boolean ativo;

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public int getCapacidade() { return capacidade; }
    public String getRecursos() { return recursos; }
    public Boolean getAtivo() { return ativo; }
}
