package persistence;

import enums.Prioridade;
import enums.StatusSenha;
import model.Cliente;
import model.Senha;
import model.Servico;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SenhaDAO implements ISenha {
    private final String caminho = "src/data/senhas.csv";

    private final ICliente clienteDAO;
    private final IServico servicoDAO;

    public SenhaDAO(ICliente clienteDAO, IServico servicoDAO) {
        this.clienteDAO = clienteDAO;
        this.servicoDAO = servicoDAO;
    }

    @Override
    public void salvar(Senha senha) throws IOException {

        if (senha == null) {
            throw new IllegalArgumentException("Senha invalida");
        }

        if (senha.getCliente().getId() <= 0 || senha.getServico().getId() <= 0) {
            throw new IllegalArgumentException("Cliente e servico devem estar cadastrados");
        }

        List<Senha> lista = listar();

        for (Senha existente : lista) {

            if (existente.getNumero().equals(senha.getNumero())) {
                throw new IllegalArgumentException("Senha ja cadastrada");
            }
        }

        lista.add(senha);

        salvarArquivo(lista);
    }

    @Override
    public List<Senha> listar() throws IOException {

        List<Senha> lista = new ArrayList<>();

        File arquivo = new File(caminho);

        if (!arquivo.exists()) {
            return lista;
        }

        // Carrega clientes e serviços uma vez, em vez de reler o CSV a cada linha.
        Map<Integer, Cliente> clientes = new HashMap<>();
        for (Cliente cliente : clienteDAO.listar()) {
            clientes.put(cliente.getId(), cliente);
        }

        Map<Integer, Servico> servicos = new HashMap<>();
        for (Servico servico : servicoDAO.listar()) {
            servicos.put(servico.getId(), servico);
        }

        try (BufferedReader br = new BufferedReader(new FileReader(arquivo))) {

            br.readLine(); // cabeçalho

            String linha;

            while ((linha = br.readLine()) != null) {

                if (linha.isBlank()) {
                    continue;
                }

                String[] dados = linha.split(";", -1);

                Cliente cliente = clientes.get(Integer.parseInt(dados[4]));
                Servico servico = servicos.get(Integer.parseInt(dados[5]));

                if (cliente == null || servico == null) {
                    throw new IOException("Cliente ou servico da senha " + dados[0] + " não encontrado!");
                }

                lista.add(new Senha(
                        dados[0],
                        LocalDateTime.parse(dados[1]),
                        Prioridade.valueOf(dados[2]),
                        StatusSenha.valueOf(dados[3]),
                        cliente,
                        servico
                ));
            }
        }

        return lista;
    }

    @Override
    public void atualizar(Senha senha) throws IOException {

        List<Senha> lista = listar();

        for (int i = 0; i < lista.size(); i++) {

            if (lista.get(i).getNumero().equals(senha.getNumero())) {

                lista.set(i, senha);

                salvarArquivo(lista);
                return;
            }
        }

        throw new IllegalArgumentException("Senha não encontrada!");
    }

    @Override
    public Senha buscarPorNumero(String numero) throws IOException {

        for (Senha senha : listar()) {

            if (senha.getNumero().equals(numero)) {
                return senha;
            }
        }

        return null;
    }

    private void salvarArquivo(List<Senha> lista) throws IOException {

        new File(caminho).getParentFile().mkdirs();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(caminho))) {

            bw.write("numero;horarioChegada;prioridade;status;idCliente;idServico");
            bw.newLine();

            for (Senha senha : lista) {

                bw.write(
                        senha.getNumero() + ";" +
                                senha.getHorarioChegada() + ";" +
                                senha.getPrioridade() + ";" +
                                senha.getStatus() + ";" +
                                senha.getCliente().getId() + ";" +
                                senha.getServico().getId()
                );

                bw.newLine();
            }
        }
    }
}
