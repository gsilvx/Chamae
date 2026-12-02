package persistence;

import enums.StatusAtendente;
import model.Atendente;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class AtendenteDAO implements IAtendente {

    private final String caminho = "src/data/atendentes.csv";

    @Override
    public void salvar(Atendente atendente) throws IOException {

        List<Atendente> lista = listar();

        if (atendente.getId() != 0) {
            throw new IllegalArgumentException("Atendente ja cadastrado");
        }

        atendente.setId(gerarId(lista));

        lista.add(atendente);

        salvarArquivo(lista);
    }

    @Override
    public List<Atendente> listar() throws IOException {

        List<Atendente> lista = new ArrayList<>();

        File arquivo = new File(caminho);

        if (!arquivo.exists()) {
            return lista;
        }

        try (BufferedReader br = new BufferedReader(
                new FileReader(arquivo))) {

            br.readLine();

            String linha;

            while ((linha = br.readLine()) != null) {

                String[] dados = linha.split(";", -1);

                int id = Integer.parseInt(dados[0]);
                String nome = dados[1];
                int guiche = Integer.parseInt(dados[2]);

                StatusAtendente status
                        = StatusAtendente.valueOf(dados[3]);

                Atendente atendente
                        = new Atendente(nome, id, guiche, status);

                lista.add(atendente);
            }
        }

        return lista;
    }

    @Override
    public void atualizar(Atendente atendente) throws IOException {

        List<Atendente> lista = listar();

        for (int i = 0; i < lista.size(); i++) {

            if (lista.get(i).getId() == atendente.getId()) {

                lista.set(i, atendente);

                salvarArquivo(lista);
                return;
            }
        }

        throw new IllegalArgumentException("Atendente não encontrado!");
    }

    @Override
    public void excluir(int id) throws IOException {

        List<Atendente> lista = listar();

        boolean removido = false;
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == id) {
                lista.remove(i);
                removido = true;
                break;
            }
        }

        if (!removido) {
            throw new IllegalArgumentException("Atendente não encontrado!");
        }

        salvarArquivo(lista);
    }

    @Override
    public Atendente buscarPorId(int id) throws IOException {

        for (Atendente atendente : listar()) {

            if (atendente.getId() == id) {
                return atendente;
            }
        }

        return null;
    }

    private int gerarId(List<Atendente> lista) {

        int maiorId = 0;

        for (Atendente atendente : lista) {

            if (atendente.getId() > maiorId) {
                maiorId = atendente.getId();
            }
        }

        return maiorId + 1;
    }

    private void salvarArquivo(List<Atendente> lista)
            throws IOException {

        new File("src/data").mkdirs();

        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(caminho))) {

            bw.write("id;nome;guiche;status");
            bw.newLine();

            for (Atendente atendente : lista) {

                String nome = atendente.getNome();

                if (nome.contains(";") || nome.contains("\n")
                        || nome.contains("\r") || nome.contains("\"")) {
                    throw new IllegalArgumentException("Nome inválido para CSV!");
                }

                bw.write(
                        atendente.getId() + ";"
                        + nome + ";"
                        + atendente.getGuiche() + ";"
                        + atendente.getStatusAtendente()
                );

                bw.newLine();
            }
        }
    }
}
