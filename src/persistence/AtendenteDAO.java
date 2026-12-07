package persistence;

import enums.StatusAtendente;
import model.Atendente;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

// DAO (Data Access Object): unica classe que le/grava atendentes no arquivo.
// POLIMORFISMO: implementa IAtendente, quem usa so enxerga a interface.
public class AtendenteDAO implements IAtendente {

    // private: so o DAO sabe onde ficam os dados. final: nao muda.
    private final String caminho = "src/data/atendentes.csv";

    // @Override: metodo vem do contrato da interface
    @Override
    public void salvar(Atendente atendente) throws IOException {

        List<Atendente> lista = listar(); // le o que ja existe

        // ja tem id = ja foi cadastrado, evita duplicar
        if (atendente.getId() != 0) {
            throw new IllegalArgumentException("Atendente ja cadastrado");
        }

        atendente.setId(gerarId(lista)); // id automatico

        lista.add(atendente);

        salvarArquivo(lista); // regrava o CSV com o novo
    }

    // converte cada linha do CSV em objeto Atendente
    @Override
    public List<Atendente> listar() throws IOException {

        List<Atendente> lista = new ArrayList<>();

        File arquivo = new File(caminho);

        // sem arquivo ainda = nenhum atendente, retorna lista vazia
        if (!arquivo.exists()) {
            return lista;
        }

        // try-with-resources: fecha o arquivo sozinho no final
        try (BufferedReader br = new BufferedReader(
                new FileReader(arquivo))) {

            br.readLine(); // pula o cabecalho

            String linha;

            while ((linha = br.readLine()) != null) {

                // separa as colunas: id;nome;guiche;status
                String[] dados = linha.split(";", -1);

                int id = Integer.parseInt(dados[0]);
                String nome = dados[1];
                int guiche = Integer.parseInt(dados[2]);

                // texto -> enum (ex: "DISPONIVEL")
                StatusAtendente status
                        = StatusAtendente.valueOf(dados[3]);

                // usa o construtor completo da model (com id e status)
                Atendente atendente
                        = new Atendente(nome, id, guiche, status);

                lista.add(atendente);
            }
        }

        return lista;
    }

    // procura pelo id e substitui pelo atendente alterado
    @Override
    public void atualizar(Atendente atendente) throws IOException {

        List<Atendente> lista = listar();

        for (int i = 0; i < lista.size(); i++) {

            if (lista.get(i).getId() == atendente.getId()) {

                lista.set(i, atendente);

                salvarArquivo(lista);
                return; // achou e salvou, sai do metodo
            }
        }

        // percorreu tudo e nao achou
        throw new IllegalArgumentException("Atendente não encontrado!");
    }

    // procura pelo id e remove da lista
    @Override
    public void excluir(int id) throws IOException {

        List<Atendente> lista = listar();

        boolean removido = false; // controla se achou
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

        salvarArquivo(lista); // regrava sem o excluido
    }

    // retorna null se nao achar, quem trata e o controller
    @Override
    public Atendente buscarPorId(int id) throws IOException {

        for (Atendente atendente : listar()) {

            if (atendente.getId() == id) {
                return atendente;
            }
        }

        return null;
    }

    // auto incremento: maior id + 1 (private: uso interno)
    private int gerarId(List<Atendente> lista) {

        int maiorId = 0;

        for (Atendente atendente : lista) {

            if (atendente.getId() > maiorId) {
                maiorId = atendente.getId();
            }
        }

        return maiorId + 1;
    }

    // escreve a lista inteira no CSV (cabecalho + uma linha por atendente)
    private void salvarArquivo(List<Atendente> lista)
            throws IOException {

        new File("src/data").mkdirs(); // cria a pasta se nao existir

        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(caminho))) {

            bw.write("id;nome;guiche;status");
            bw.newLine();

            for (Atendente atendente : lista) {

                String nome = atendente.getNome();

                // segunda protecao: ; ou quebra de linha estragariam o CSV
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
