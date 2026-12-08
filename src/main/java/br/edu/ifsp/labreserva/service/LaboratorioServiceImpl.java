package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.validator.LaboratorioValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;

/** Cadastro e consulta de laboratórios. Não conhece HTTP: recebe o usuário como parâmetro. */
public class LaboratorioServiceImpl implements LaboratorioService {

    private final LaboratorioValidator validator = new LaboratorioValidator();

    @Override
    public List<Laboratorio> listar() {
        return executar(con -> new LaboratorioDAO(con).listarTodos());
    }

    @Override
    public List<Laboratorio> listarAtivos() {
        return listar().stream().filter(Laboratorio::isAtivo).toList();
    }

    @Override
    public Laboratorio buscar(int id) {
        return executar(con -> new LaboratorioDAO(con).buscarPorId(id))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Laboratório não encontrado."));
    }

    /** Somente administrador. Código duplicado é rejeitado. */
    @Override
    public Laboratorio cadastrar(Usuario admin, Laboratorio lab) {
        exigirAdmin(admin);
        validar(lab);
        lab.setCodigo(lab.getCodigo().trim());
        return executar(con -> {
            LaboratorioDAO dao = new LaboratorioDAO(con);
            exigirCodigoLivre(dao, lab.getCodigo(), 0);
            return dao.inserir(lab);
        });
    }

    /** Somente administrador. O laboratório precisa existir. */
    @Override
    public Laboratorio atualizar(Usuario admin, Laboratorio lab) {
        exigirAdmin(admin);
        if (lab == null || lab.getId() == null) {
            throw new DadosInvalidosException("Identificador do laboratório não informado.");
        }
        validar(lab);
        lab.setCodigo(lab.getCodigo().trim());
        return executar(con -> {
            LaboratorioDAO dao = new LaboratorioDAO(con);
            dao.buscarPorId(lab.getId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Laboratório não encontrado."));
            exigirCodigoLivre(dao, lab.getCodigo(), lab.getId());
            dao.atualizar(lab);
            return lab;
        });
    }

    private void validar(Laboratorio lab) {
        List<String> erros = validator.validar(lab);
        if (!erros.isEmpty()) {
            throw new DadosInvalidosException(String.join(" ", erros), erros);
        }
    }

    /** O código é único; ignora o próprio laboratório (idAtual) ao editar. */
    private void exigirCodigoLivre(LaboratorioDAO dao, String codigo, int idAtual) throws SQLException {
        Optional<Laboratorio> existente = dao.buscarPorCodigo(codigo);
        if (existente.isPresent() && existente.get().getId() != idAtual) {
            throw new DadosInvalidosException("Já existe um laboratório com o código " + codigo + ".",
                    List.of("Já existe um laboratório com o código " + codigo + "."));
        }
    }

    private void exigirAdmin(Usuario usuario) {
        if (usuario == null || usuario.getId() == null) {
            throw new AcessoNegadoException("Usuário não autenticado.");
        }
        if (usuario.getPerfil() != Perfil.ADMIN) {
            throw new AcessoNegadoException("Apenas administradores podem executar esta operação.");
        }
    }

    @FunctionalInterface
    private interface Operacao<T> {
        T executar(Connection con) throws SQLException;
    }

    /** A conexão é sempre devolvida (N03), mesmo com exceção. */
    private <T> T executar(Operacao<T> operacao) {
        try (Connection con = ConnectionFactory.obter()) {
            return operacao.executar(con);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DadosInvalidosException("Já existe um laboratório com esse código.");
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao acessar o banco de dados.", e);
        }
    }
}
