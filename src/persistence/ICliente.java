package persistence;

import model.Cliente;

import java.io.IOException;
import java.util.List;

public interface ICliente {
    void salvar(Cliente cliente) throws IOException;

    List<Cliente> listar() throws IOException;

    Cliente buscarPorId(int id) throws IOException;
}
