package persistence;
import model.Atendente;

import java.io.IOException;
import java.util.List;

public interface IAtendente {
    void salvar(Atendente atendente) throws IOException;

    List<Atendente> listar() throws IOException;

    void atualizar(Atendente atendente) throws IOException;

    void excluir(int id) throws IOException;

    Atendente buscarPorId(int id) throws IOException;
}
