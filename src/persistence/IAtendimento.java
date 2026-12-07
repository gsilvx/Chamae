package persistence;

import model.Atendimento;

import java.io.IOException;
import java.util.List;

// Mesmo padrao da IAtendente, mas para os atendimentos.
// O AtendenteController usa so o listar(), para checar historico antes de excluir.
public interface IAtendimento {
    void salvar(Atendimento atendimento) throws IOException;

    List<Atendimento> listar() throws IOException;

    void atualizar(Atendimento atendimento) throws IOException;

    Atendimento buscarPorId(int id) throws IOException;
}
