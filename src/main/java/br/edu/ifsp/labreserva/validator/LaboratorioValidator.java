package br.edu.ifsp.labreserva.validator;

import br.edu.ifsp.labreserva.model.Laboratorio;

import java.util.ArrayList;
import java.util.List;

/** Valida os dados de um laboratório e devolve TODAS as mensagens de erro de uma vez (W02). */
public class LaboratorioValidator {

    public List<String> validar(Laboratorio lab) {
        List<String> erros = new ArrayList<>();
        if (lab == null) {
            erros.add("Dados do laboratório não informados.");
            return erros;
        }
        String codigo = lab.getCodigo() == null ? "" : lab.getCodigo().trim();
        if (!codigo.matches("[A-Z0-9]{3,20}")) {
            erros.add("O código deve ter de 3 a 20 letras maiúsculas ou números (ex.: LAB01).");
        }
        String nome = lab.getNome() == null ? "" : lab.getNome().trim();
        if (nome.isEmpty() || nome.length() > 100) {
            erros.add("O nome é obrigatório e deve ter até 100 caracteres.");
        }
        if (lab.getCapacidade() < 1) {
            erros.add("A capacidade deve ser de pelo menos 1.");
        }
        if (lab.getRecursos() != null && lab.getRecursos().length() > 255) {
            erros.add("Os recursos devem ter até 255 caracteres.");
        }
        return erros;
    }
}
