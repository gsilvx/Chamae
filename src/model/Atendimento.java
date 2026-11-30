package model;

import java.time.LocalDateTime;
import java.time.Duration;

public class Atendimento {

    private int id;
    private int idAtendente;
    private Senha senha;
    private LocalDateTime inicio;
    private LocalDateTime fim;
    private long duracao;

    public Atendimento(int idAtendente, Senha senha) {
        this.idAtendente = idAtendente;
        this.senha = senha;
    }

    public Atendimento(int id, int idAtendente, Senha senha,
                       LocalDateTime inicio, LocalDateTime fim,
                       long duracao) {

        setId(id);
        this.idAtendente = idAtendente;
        this.senha = senha;
        this.inicio = inicio;
        this.fim = fim;
        this.duracao = duracao;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID invalido");
        }

        this.id = id;
    }

    public int getIdAtendente() {
        return idAtendente;
    }

    public Senha getSenha() {
        return senha;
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

    public void iniciar() {

        if (inicio != null) {
            throw new IllegalStateException("Atendimento ja iniciado");
        }

        inicio = LocalDateTime.now();
    }

    public void finalizar() {

        if (inicio == null) {
            throw new IllegalStateException("Atendimento nao iniciado");
        }

        if (fim != null) {
            throw new IllegalStateException("Atendimento ja finalizado");
        }

        fim = LocalDateTime.now();

        duracao = calcularDuracao();
    }

    public long calcularDuracao() {

        if (inicio == null || fim == null) {
            return 0;
        }

        return Duration.between(inicio, fim).toMinutes();
    }
}