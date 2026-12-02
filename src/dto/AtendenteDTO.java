package dto;

import enums.StatusAtendente;

public class AtendenteDTO {

    private int id;
    private String nome;
    private int guiche;
    private StatusAtendente statusAtendente;

    public AtendenteDTO(int id, String nome, int guiche, StatusAtendente statusAtendente) {
        this.id = id;
        this.nome = nome;
        this.guiche = guiche;
        this.statusAtendente = statusAtendente;
    }

    public int getId() {
        return id;
    }


    public String getNome() {
        return nome;
    }

    public int getGuiche() {
        return guiche;
    }

    public StatusAtendente getStatusAtendente() {
        return statusAtendente;
    }
}
