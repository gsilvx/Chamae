package persistence;

import model.Servico;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ServicoDAO implements IServico {
    private final String caminho = "src/data/servicos.csv";

    @Override
    public void salvar(Servico servico) throws IOException {

        if (servico == null) {
            throw new IllegalArgumentException("Servico invalido");
        }

        if (servico.getId() != 0) {
            throw new IllegalArgumentException("Servico ja cadastrado");
        }

        List<Servico> lista = listar();

        servico.setId(gerarId(lista));

        lista.add(servico);

        salvarArquivo(lista);
    }

    @Override
    public List<Servico> listar() throws IOException {

        List<Servico> lista = new ArrayList<>();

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

                lista.add(new Servico(Integer.parseInt(dados[0]), dados[1], dados[2]));
            }
        }

        return lista;
    }

    @Override
    public void atualizar(Servico servico) throws IOException {

        List<Servico> lista = listar();

        for (int i = 0; i < lista.size(); i++) {

            if (lista.get(i).getId() == servico.getId()) {

                lista.set(i, servico);

                salvarArquivo(lista);
                return;
            }
        }

        throw new IllegalArgumentException("Servico não encontrado!");
    }

    @Override
    public void excluir(int id) throws IOException {

        List<Servico> lista = listar();

        boolean removido = false;
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == id) {
                lista.remove(i);
                removido = true;
                break;
            }
        }

        if (!removido) {
            throw new IllegalArgumentException("Servico não encontrado!");
        }

        salvarArquivo(lista);
    }

    @Override
    public Servico buscarPorId(int id) throws IOException {

        for (Servico servico : listar()) {

            if (servico.getId() == id) {
                return servico;
            }
        }

        return null;
    }

    private int gerarId(List<Servico> lista) {

        int maiorId = 0;

        for (Servico servico : lista) {

            if (servico.getId() > maiorId) {
                maiorId = servico.getId();
            }
        }

        return maiorId + 1;
    }

    private void salvarArquivo(List<Servico> lista) throws IOException {

        new File(caminho).getParentFile().mkdirs();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(caminho))) {

            bw.write("id;nome;descricao");
            bw.newLine();

            for (Servico servico : lista) {

                bw.write(servico.getId() + ";" + servico.getNome() + ";" + servico.getDescricao());
                bw.newLine();
            }
        }
    }
}
