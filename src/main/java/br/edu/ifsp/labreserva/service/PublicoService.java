package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.FaixaOcupadaDTO;

import java.time.LocalDate;
import java.util.List;

/** Contrato (D03) da agenda pública: sem login e sem dados pessoais. */
public interface PublicoService {

    /** Faixas ocupadas da semana (segunda a sexta) que contém a data. Laboratório inexistente: 404. */
    List<FaixaOcupadaDTO> agendaDaSemana(String codigoLaboratorio, LocalDate data);
}
