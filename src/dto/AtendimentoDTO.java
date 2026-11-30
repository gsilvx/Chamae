package dto;

import model.Senha;

import java.time.LocalDateTime;

public class AtendimentoDTO {

    private int id;
    private LocalDateTime inicio, fim;
    private long duracao;
    private Senha senha;

    public AtendimentoDTO(int id, LocalDateTime inicio, LocalDateTime fim, long duracao, Senha senha) {
        this.id = id;
        this.inicio = inicio;
        this.fim = fim;
        this.duracao = duracao;
        this.senha = senha;
    }

    public int getId() {
        return id;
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

    public Senha getSenha() {
        return senha;
    }
}
