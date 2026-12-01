package dto;

import enums.StatusAtendente;

public class AtendenteDTO {

    private int id;
    private String nome;
    private StatusAtendente statusAtendente;

    public AtendenteDTO(int id, String nome, StatusAtendente statusAtendente) {
        this.id = id;
        this.nome = nome;
        this.statusAtendente = statusAtendente;
    }

    public int getId() {
        return id;
    }


    public String getNome() {
        return nome;
    }

    public StatusAtendente getStatusAtendente() {
        return statusAtendente;
    }
}
