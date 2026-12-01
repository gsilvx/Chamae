package service;

import enums.Prioridade;
import enums.StatusSenha;
import model.Cliente;
import model.Fila;
import model.Senha;
import model.Servico;
import persistence.ISenha;

import java.io.IOException;
import java.util.List;

public class SistemaFila {
    private final Fila fila;
    private final ISenha senhaDAO;
    private int contadorSenha;

    // Recarrega do CSV as senhas que ainda estavam aguardando e continua a numeração.
    public SistemaFila(ISenha senhaDAO) throws IOException {
        this.fila = new Fila();
        this.senhaDAO = senhaDAO;

        List<Senha> salvas = senhaDAO.listar();
        this.contadorSenha = salvas.size();

        for (Senha senha : salvas) {
            if (senha.getStatus() == StatusSenha.AGUARDANDO) {
                fila.adicionarSenha(senha);
            }
        }
    }

    public Senha emitirSenha(Cliente cliente, Servico servico, Prioridade prioridade) throws IOException {
        Senha senha = new Senha(gerarNumeroSenha(prioridade), prioridade, cliente, servico);
        senhaDAO.salvar(senha);
        fila.adicionarSenha(senha);
        return senha;
    }

    public Senha chamarProximo() throws IOException {
        Senha senha = fila.chamarProxima();
        if (senha != null) {
            try {
                senhaDAO.atualizar(senha);
            } catch (IOException | RuntimeException e) {
                // Nao gravou no arquivo: desfaz na memoria, a senha continua aguardando.
                senha.alterarStatus(StatusSenha.AGUARDANDO);
                throw e;
            }
        }
        return senha;
    }

    // Volta uma senha chamada para AGUARDANDO (quando o atendimento dela nao pode ser registrado).
    public void devolverSenha(Senha senha) throws IOException {
        senha.alterarStatus(StatusSenha.AGUARDANDO);
        senhaDAO.atualizar(senha);
    }

    public void cancelarSenha(String numero) throws IOException {
        for (Senha senha : fila.getSenhas()) {
            if (senha.getNumero().equals(numero) && senha.getStatus() == StatusSenha.AGUARDANDO) {
                senha.alterarStatus(StatusSenha.CANCELADA);
                senhaDAO.atualizar(senha);
                return;
            }
        }
        throw new IllegalArgumentException("Senha " + numero + " não está aguardando na fila");
    }

    public Fila getFila() {
        return fila;
    }

    // Ex.: P001 para prioritário, N002 para normal. Contador único para as duas.
    private String gerarNumeroSenha(Prioridade prioridade) {
        contadorSenha++;
        String prefixo = (prioridade == Prioridade.PRIORITARIO) ? "P" : "N";
        return prefixo + String.format("%03d", contadorSenha);
    }
}
