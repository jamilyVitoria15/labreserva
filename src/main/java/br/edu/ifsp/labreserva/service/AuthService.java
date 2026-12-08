package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.model.Usuario;

/**
 * Contrato (L01) de AuthService. Quem usa o serviço depende desta interface; a regra mora em AuthServiceImpl.
 */
public interface AuthService {

    Usuario autenticar(String email, String senha);
}
