package dto;

import java.time.LocalDateTime;

public class AtendimentoDTO {

    private final int id;
    private final int idAtendente;
    private final String numeroSenha;
    private final String nomeCliente;
    private final LocalDateTime inicio;
    private final LocalDateTime fim;
    private final long duracao;

    public AtendimentoDTO(int id, int idAtendente,
                          String numeroSenha,
                          String nomeCliente,
                          LocalDateTime inicio,
                          LocalDateTime fim, long duracao) {

        this.id = id;
        this.idAtendente = idAtendente;
        this.numeroSenha = numeroSenha;
        this.nomeCliente = nomeCliente;
        this.inicio = inicio;
        this.fim = fim;
        this.duracao = duracao;
    }

    public int getId() {
        return id;
    }

    public int getIdAtendente() {
        return idAtendente;
    }

    public String getNumeroSenha() {
        return numeroSenha;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public long getDuracao() {
        return duracao;
    }
}