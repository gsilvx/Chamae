package model;

public class Servico {
    private int id;
    private String nome;
    private String descricao;

    public Servico(int id, String nome, String descricao){
        validarNome(nome);
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
    }

    public int getId(){
        return id;
    }

    public String getNome(){
        return nome;
    }

    public String getDescricao(){
        return descricao;
    }

    public void editarServico(String nome, String descricao){
        validarNome(nome);
        this.nome = nome;
        this.descricao = descricao;
    }

    private void validarNome(String nome){
        if(nome == null || nome.isBlank()){
            throw new IllegalArgumentException("Nome do serviço não pode estar vazio");
        }
    }

    @Override
    public String toString() {
        return "Servico: " + id + " - " + nome;
    }
}
