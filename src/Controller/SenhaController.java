package Controller;

import dto.SenhaDTO;
import enums.ModoFila;
import enums.Prioridade;
import enums.StatusSenha;
import model.Cliente;
import model.Senha;
import model.Servico;
import persistence.ICliente;
import persistence.IServico;
import service.SistemaFila;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SenhaController {
    private final SistemaFila sistemaFila;
    private final ICliente clienteDAO;
    private final IServico servicoDAO;

    public SenhaController(SistemaFila sistemaFila, ICliente clienteDAO, IServico servicoDAO) {
        this.sistemaFila = sistemaFila;
        this.clienteDAO = clienteDAO;
        this.servicoDAO = servicoDAO;
    }

    public SenhaDTO emitirSenha(String nomeCliente, int idServico, Prioridade prioridade)
            throws IOException {

        Servico servico = servicoDAO.buscarPorId(idServico);

        if (servico == null) {
            throw new IllegalArgumentException("Servico nao encontrado!");
        }

        Cliente cliente = new Cliente(nomeCliente);

        clienteDAO.salvar(cliente);

        return paraDTO(sistemaFila.emitirSenha(cliente, servico, prioridade));
    }

    // Retorna null quando nao ha ninguem aguardando.
    public SenhaDTO chamarProximo() throws IOException {

        Senha senha = sistemaFila.chamarProximo();

        return senha == null ? null : paraDTO(senha);
    }

    public void cancelarSenha(String numero) throws IOException {

        sistemaFila.cancelarSenha(numero);
    }

    // Senhas aguardando, ja na ordem de chamada do modo atual.
    public List<SenhaDTO> listarAguardando() {

        if (sistemaFila.getFila().getModo() == ModoFila.FIFO) {
            sistemaFila.getFila().ordenarFIFO();
        } else {
            sistemaFila.getFila().ordenarPorPrioridade();
        }

        List<SenhaDTO> lista = new ArrayList<>();

        for (Senha senha : sistemaFila.getFila().getSenhas()) {
            if (senha.getStatus() == StatusSenha.AGUARDANDO) {
                lista.add(paraDTO(senha));
            }
        }

        return lista;
    }

    public void alterarModo(ModoFila modo) {

        sistemaFila.getFila().setModo(modo);
    }

    public ModoFila getModo() {

        return sistemaFila.getFila().getModo();
    }

    private SenhaDTO paraDTO(Senha senha) {

        return new SenhaDTO(
                senha.getNumero(),
                senha.getHorarioChegada(),
                senha.getPrioridade(),
                senha.getStatus(),
                senha.getCliente().getNome(),
                senha.getServico().getNome()
        );
    }
}
