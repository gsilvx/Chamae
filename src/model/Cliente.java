package model;

public class Cliente {
    private int id;
    private String nome;

    // Novo cliente: o id é gerado pelo ClienteDAO ao salvar.
    public Cliente(String nome){
        setNome(nome);
    }

    // Usado pelo DAO ao carregar do CSV.
    public Cliente(int id, String nome){
        setId(id);
        setNome(nome);
    }

    public int getId(){
        return id;
    }

    public void setId(int id){
        if(id <= 0){
            throw new IllegalArgumentException("ID invalido");
        }
        this.id = id;
    }

    public String getNome(){
        return nome;
    }

    public void setNome(String nome){
        if(nome == null || nome.isBlank()){
            throw new IllegalArgumentException("Nome do cliente não pode estar vazio");
        }
        if(nome.contains(";") || nome.contains("\n") || nome.contains("\r") || nome.contains("\"")){
            throw new IllegalArgumentException("Nome possui caracteres invalidos");
        }
        this.nome = nome;
    }

    @Override
    public String toString() {
        return "Cliente: " + id + " - " + nome;
    }
}
