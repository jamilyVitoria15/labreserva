package br.edu.ifsp.labreserva.dto;

/** Saída JSON de laboratório. */
public class LaboratorioDTO {

    private final int id;
    private final String codigo;
    private final String nome;
    private final int capacidade;
    private final String recursos;
    private final boolean ativo;

    public LaboratorioDTO(int id, String codigo, String nome, int capacidade, String recursos, boolean ativo) {
        this.id = id;
        this.codigo = codigo;
        this.nome = nome;
        this.capacidade = capacidade;
        this.recursos = recursos;
        this.ativo = ativo;
    }

    public int getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public int getCapacidade() { return capacidade; }
    public String getRecursos() { return recursos; }
    public boolean isAtivo() { return ativo; }
}
