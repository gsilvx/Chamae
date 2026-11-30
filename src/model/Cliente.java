package model;

public class Cliente {
    private int id;
    private String nome;

    public Cliente(int id, String nome){
        validarNome(nome);
        this.id = id;
        this.nome = nome;
    }

    public int getId(){
        return id;
    }

    public String getNome(){
        return nome;
    }

    private void validarNome(String nome){
        if(nome == null || nome.isBlank()){
            throw new IllegalArgumentException("Nome do cliente não pode estar vazio");
        }
    }

    @Override
    public String toString() {
        return "Cliente: " + id + " - " + nome;
    }
}
