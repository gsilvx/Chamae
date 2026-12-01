package persistence;

import model.Senha;

import java.io.IOException;
import java.util.List;

public interface ISenha {
    void salvar(Senha senha) throws IOException;

    List<Senha> listar() throws IOException;

    void atualizar(Senha senha) throws IOException;

    Senha buscarPorNumero(String numero) throws IOException;
}
