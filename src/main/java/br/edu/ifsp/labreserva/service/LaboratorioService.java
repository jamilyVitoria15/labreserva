package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Usuario;
import java.util.List;

/**
 * Contrato (L01) de LaboratorioService. Quem usa o serviço depende desta interface; a regra mora em LaboratorioServiceImpl.
 */
public interface LaboratorioService {

    List<Laboratorio> listar();

    List<Laboratorio> listarAtivos();

    Laboratorio buscar(int id);

    /** Somente administrador. Código duplicado é rejeitado. */
    Laboratorio cadastrar(Usuario admin, Laboratorio lab);

    /** Somente administrador. O laboratório precisa existir. */
    Laboratorio atualizar(Usuario admin, Laboratorio lab);
}
