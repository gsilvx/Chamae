package persistence;
import model.Atendente;

import java.io.IOException;
import java.util.List;

// ABSTRACAO: contrato do CRUD de atendente. Diz O QUE fazer, nao COMO.
// Quem implementa (AtendenteDAO) decide como guardar os dados (hoje CSV).
public interface IAtendente {
    void salvar(Atendente atendente) throws IOException;   // cadastra novo

    List<Atendente> listar() throws IOException;           // retorna todos

    void atualizar(Atendente atendente) throws IOException; // altera existente

    void excluir(int id) throws IOException;                // remove pelo id

    Atendente buscarPorId(int id) throws IOException;      // acha um pelo id

    // throws IOException: a implementacao mexe com arquivo e pode falhar
}
