package persistence;

import model.Atendimento;

import java.io.IOException;
import java.util.List;

public interface IAtendimento {
    void salvar(Atendimento atendimento) throws IOException;

    List<Atendimento> listar() throws IOException;

    void atualizar(Atendimento atendimento) throws IOException;

    Atendimento buscarPorId(int id) throws IOException;
}
