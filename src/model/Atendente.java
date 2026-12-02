package model;

import enums.StatusAtendente;

public class Atendente {

    private String nome;
    private int id;
    private int guiche;
    private StatusAtendente statusAtendente;

    public Atendente(String nome, int guiche) {
        setNome(nome);
        setGuiche(guiche);
        this.statusAtendente = StatusAtendente.DISPONIVEL;
    }

    public Atendente(String nome, int id, int guiche, StatusAtendente statusAtendente) {
        setNome(nome);
        setId(id);
        setGuiche(guiche);
        this.statusAtendente = statusAtendente;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {

        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "O nome nao pode estar vazio ou nulo"
            );
        }

        if (nome.contains(";") || nome.contains("\n")
                || nome.contains("\r") || nome.contains("\"")) {

            throw new IllegalArgumentException(
                    "Nome possui caracteres invalidos"
            );
        }

        this.nome = nome;
    }

    public int getGuiche() {
        return guiche;
    }

    public void setGuiche(int guiche) {
        if (guiche <= 0) {
            throw new IllegalArgumentException("O guiche deve ser maior que zero");
        }
        this.guiche = guiche;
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

    public StatusAtendente getStatusAtendente() {
        return statusAtendente;
    }

    public Atendimento iniciarAtendimento(Senha senha) {

        if (statusAtendente == StatusAtendente.EM_ATENDIMENTO) {
            throw new IllegalStateException("Atendente ocupado");
        }

        if (id <= 0) {
            throw new IllegalStateException("Atendente nao cadastrado");
        }

        if (senha == null) {
            throw new IllegalArgumentException("Senha invalida");
        }

        Atendimento atendimento = new Atendimento(this.id, senha);

        atendimento.iniciar();

        statusAtendente = StatusAtendente.EM_ATENDIMENTO;

        return atendimento;
    }

    public void finalizarAtendimento(Atendimento atendimento) {

        if (statusAtendente != StatusAtendente.EM_ATENDIMENTO) {
            throw new IllegalStateException("Atendente nao esta ocupado!");
        }

        if (atendimento == null) {
            throw new IllegalArgumentException("Atendimento invalido");
        }

        if (atendimento.getIdAtendente() != this.id) {
            throw new IllegalArgumentException("Atendimento pertence a outro atendente");
        }

        if (atendimento.getFim() != null) {
            throw new IllegalStateException("Atendimento ja finalizado");
        }

        atendimento.finalizar();

        statusAtendente = StatusAtendente.DISPONIVEL;
    }
}