package model;

import enums.Prioridade;
import enums.StatusSenha;

import java.time.LocalDateTime;

public class Senha {
    private String numero;
    private LocalDateTime horarioChegada;
    private Prioridade prioridade;
    private StatusSenha status;
    private Cliente cliente;
    private Servico servico;

    // Nova senha: chegada agora, status AGUARDANDO.
    public Senha(String numero, Prioridade prioridade, Cliente cliente, Servico servico){
        this(numero, LocalDateTime.now(), prioridade, StatusSenha.AGUARDANDO, cliente, servico);
    }

    // Usado pelo SenhaDAO ao carregar do CSV.
    public Senha(String numero, LocalDateTime horarioChegada, Prioridade prioridade,
                 StatusSenha status, Cliente cliente, Servico servico){
        if(numero == null || numero.isBlank()){
            throw new IllegalArgumentException("Número da senha não pode estar vazio");
        }
        if(horarioChegada == null || prioridade == null || status == null
                || cliente == null || servico == null){
            throw new IllegalArgumentException("Chegada, prioridade, status, cliente e serviço são obrigatórios");
        }
        this.numero = numero;
        this.horarioChegada = horarioChegada;
        this.prioridade = prioridade;
        this.status = status;
        this.cliente = cliente;
        this.servico = servico;
    }

    public String getNumero(){
        return numero;
    }

    public LocalDateTime getHorarioChegada(){
        return horarioChegada;
    }

    public Prioridade getPrioridade(){
        return prioridade;
    }

    public StatusSenha getStatus(){
        return status;
    }

    public Cliente getCliente(){
        return cliente;
    }

    public Servico getServico(){
        return servico;
    }

    public void alterarStatus(StatusSenha novoStatus){
        if(novoStatus == null){
            throw new IllegalArgumentException("Status não pode ser nulo");
        }
        if(status == StatusSenha.CONCLUIDA || status == StatusSenha.CANCELADA){
            throw new IllegalStateException("Senha " + numero + " já foi finalizada (" + status + ")");
        }
        this.status = novoStatus;
    }

    @Override
    public String toString() {
        return numero + " - " + cliente.getNome() + " - " + servico.getNome() + " [" + status + "]";
    }
}
