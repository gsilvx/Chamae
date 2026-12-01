package persistence;

//CORRIGIR SENHA DURANTE A IMPLEMENTACAO DE AMBOS CODIGOS

import model.Atendimento;
import model.Senha;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AtendimentoDAO implements IAtendimento {
    private final String caminho = "src/data/atendimentos.csv";

    private final ISenha senhaDAO;

    public AtendimentoDAO(ISenha senhaDAO) {
        this.senhaDAO = senhaDAO;
    }

    @Override
    public void salvar(Atendimento atendimento) throws IOException {

        if (atendimento == null) {
            throw new IllegalArgumentException("Atendimento invalido");
        }

        if (atendimento.getInicio() == null) {
            throw new IllegalStateException("Atendimento nao iniciado");
        }

        if (atendimento.getIdAtendente() <= 0) {
            throw new IllegalArgumentException("Atendente invalido");
        }

        if (atendimento.getSenha() == null) {
            throw new IllegalArgumentException("Senha invalida");
        }

        if (atendimento.getId() != 0) {
            throw new IllegalArgumentException("Atendimento ja cadastrado");
        }

        List<Atendimento> lista = listar();

        atendimento.setId(gerarId(lista));

        lista.add(atendimento);

        salvarArquivo(lista);
    }

    @Override
    public List<Atendimento> listar() throws IOException {

        List<Atendimento> lista = new ArrayList<>();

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

                int idAtendente = Integer.parseInt(dados[1]);

                Senha senha = senhaDAO.buscarPorNumero(dados[2]);

                if (senha == null) {
                    throw new IOException("Senha não encontrada!");
                }

                LocalDateTime inicio =
                        LocalDateTime.parse(dados[3]);

                LocalDateTime fim = dados[4].isEmpty()
                        ? null
                        : LocalDateTime.parse(dados[4]);

                long duracao = Long.parseLong(dados[5]);

                Atendimento atendimento = new Atendimento(
                        id,
                        idAtendente,
                        senha,
                        inicio,
                        fim,
                        duracao
                );

                lista.add(atendimento);
            }
        }

        return lista;
    }

    @Override
    public void atualizar(Atendimento atendimento)
            throws IOException {

        List<Atendimento> lista = listar();

        for (int i = 0; i < lista.size(); i++) {

            if (lista.get(i).getId() == atendimento.getId()) {

                lista.set(i, atendimento);

                salvarArquivo(lista);
                return;
            }
        }

        throw new IllegalArgumentException(
                "Atendimento não encontrado!"
        );
    }

    @Override
    public Atendimento buscarPorId(int id) throws IOException {

        for (Atendimento atendimento : listar()) {

            if (atendimento.getId() == id) {
                return atendimento;
            }
        }

        return null;
    }

    private int gerarId(List<Atendimento> lista) {

        int maiorId = 0;

        for (Atendimento atendimento : lista) {

            if (atendimento.getId() > maiorId) {
                maiorId = atendimento.getId();
            }
        }

        return maiorId + 1;
    }

    private void salvarArquivo(List<Atendimento> lista)
            throws IOException {

        new File("src/data").mkdirs();

        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(caminho))) {

            bw.write("id;idAtendente;numeroSenha;inicio;fim;duracao");
            bw.newLine();

            for (Atendimento atendimento : lista) {

                bw.write(
                        atendimento.getId() + ";" +
                                atendimento.getIdAtendente() + ";" +
                                atendimento.getSenha().getNumero() + ";" +
                                atendimento.getInicio() + ";" +
                                (atendimento.getFim() == null
                                        ? "" : atendimento.getFim()) + ";" +
                                atendimento.calcularDuracao()
                );

                bw.newLine();
            }
        }
    }
}
