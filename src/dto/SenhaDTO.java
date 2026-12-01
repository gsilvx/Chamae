package dto;

import enums.Prioridade;
import enums.StatusSenha;

import java.time.LocalDateTime;

public class SenhaDTO {

    private final String numero;
    private final LocalDateTime horarioChegada;
    private final Prioridade prioridade;
    private final StatusSenha status;
    private final String nomeCliente;
    private final String nomeServico;

    public SenhaDTO(String numero, LocalDateTime horarioChegada, Prioridade prioridade,
                    StatusSenha status, String nomeCliente, String nomeServico) {
        this.numero = numero;
        this.horarioChegada = horarioChegada;
        this.prioridade = prioridade;
        this.status = status;
        this.nomeCliente = nomeCliente;
        this.nomeServico = nomeServico;
    }

    public String getNumero() {
        return numero;
    }

    public LocalDateTime getHorarioChegada() {
        return horarioChegada;
    }

    public Prioridade getPrioridade() {
        return prioridade;
    }

    public StatusSenha getStatus() {
        return status;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public String getNomeServico() {
        return nomeServico;
    }
}
