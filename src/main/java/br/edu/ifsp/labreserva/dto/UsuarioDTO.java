package br.edu.ifsp.labreserva.dto;

import br.edu.ifsp.labreserva.model.enums.Perfil;

/** Saída JSON de usuário: NUNCA inclui a senha nem o hash (D01). */
public class UsuarioDTO {

    private final int id;
    private final String nome;
    private final Perfil perfil;

    public UsuarioDTO(int id, String nome, Perfil perfil) {
        this.id = id;
        this.nome = nome;
        this.perfil = perfil;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public Perfil getPerfil() { return perfil; }
}
