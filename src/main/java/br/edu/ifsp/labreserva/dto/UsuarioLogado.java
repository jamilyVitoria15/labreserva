package br.edu.ifsp.labreserva.dto;

import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.Perfil;

import java.io.Serializable;

/**
 * O que a sessão guarda sobre o usuário autenticado: apenas id, nome e perfil (S03).
 * Nunca o e-mail nem a senha (nem o hash).
 */
public final class UsuarioLogado implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Nome do atributo de sessão onde este objeto é guardado. */
    public static final String ATRIBUTO_SESSAO = "usuarioLogado";

    private final int id;
    private final String nome;
    private final Perfil perfil;

    public UsuarioLogado(Usuario usuario) {
        this.id = usuario.getId();
        this.nome = usuario.getNome();
        this.perfil = usuario.getPerfil();
    }

    public int getId() { return id; }

    public String getNome() { return nome; }

    public Perfil getPerfil() { return perfil; }
}
