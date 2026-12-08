package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.dto.FaixaOcupadaDTO;
import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.model.Laboratorio;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

/** D03: converte para FaixaOcupadaDTO, que não tem nome, e-mail nem finalidade. */
public class PublicoServiceImpl implements PublicoService {

    @Override
    public List<FaixaOcupadaDTO> agendaDaSemana(String codigoLaboratorio, LocalDate data) {
        if (codigoLaboratorio == null || codigoLaboratorio.isBlank()) {
            throw new DadosInvalidosException("Informe o laboratório (parâmetro lab).");
        }
        LocalDate base = data == null ? LocalDate.now() : data;
        LocalDate segunda = base.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        try (Connection con = ConnectionFactory.obter()) {
            Laboratorio lab = new LaboratorioDAO(con).buscarPorCodigo(codigoLaboratorio.trim().toUpperCase())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Laboratório não encontrado."));
            return new ReservaDAO(con).listarAgenda(lab.getId(), segunda, segunda.plusDays(4))
                    .stream().map(Montador::paraFaixa).toList();
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao acessar o banco de dados.", e);
        }
    }
}
