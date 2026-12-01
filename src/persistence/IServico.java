package persistence;

import model.Servico;

import java.io.IOException;
import java.util.List;

public interface IServico {
    void salvar(Servico servico) throws IOException;

    List<Servico> listar() throws IOException;

    void atualizar(Servico servico) throws IOException;

    void excluir(int id) throws IOException;

    Servico buscarPorId(int id) throws IOException;
}
