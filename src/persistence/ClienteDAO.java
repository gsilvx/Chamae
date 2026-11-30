package persistence;

import model.Cliente;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO implements ICliente {
    private final String caminho = "src/data/clientes.csv";

    @Override
    public void salvar(Cliente cliente) throws IOException {

        if (cliente == null) {
            throw new IllegalArgumentException("Cliente invalido");
        }

        if (cliente.getId() != 0) {
            throw new IllegalArgumentException("Cliente ja cadastrado");
        }

        List<Cliente> lista = listar();

        cliente.setId(gerarId(lista));

        lista.add(cliente);

        salvarArquivo(lista);
    }

    @Override
    public List<Cliente> listar() throws IOException {

        List<Cliente> lista = new ArrayList<>();

        File arquivo = new File(caminho);

        if (!arquivo.exists()) {
            return lista;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(arquivo))) {

            br.readLine(); // cabeçalho

            String linha;

            while ((linha = br.readLine()) != null) {

                if (linha.isBlank()) {
                    continue;
                }

                String[] dados = linha.split(";", -1);

                lista.add(new Cliente(Integer.parseInt(dados[0]), dados[1]));
            }
        }

        return lista;
    }

    @Override
    public Cliente buscarPorId(int id) throws IOException {

        for (Cliente cliente : listar()) {

            if (cliente.getId() == id) {
                return cliente;
            }
        }

        return null;
    }

    private int gerarId(List<Cliente> lista) {

        int maiorId = 0;

        for (Cliente cliente : lista) {

            if (cliente.getId() > maiorId) {
                maiorId = cliente.getId();
            }
        }

        return maiorId + 1;
    }

    private void salvarArquivo(List<Cliente> lista) throws IOException {

        new File(caminho).getParentFile().mkdirs();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(caminho))) {

            bw.write("id;nome");
            bw.newLine();

            for (Cliente cliente : lista) {

                bw.write(cliente.getId() + ";" + cliente.getNome());
                bw.newLine();
            }
        }
    }
}
