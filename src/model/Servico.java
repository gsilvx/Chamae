package model;

public class Servico {
    private int id;
    private String nome;
    private String descricao;

    // Novo serviço: o id é gerado pelo ServicoDAO ao salvar.
    public Servico(String nome, String descricao){
        editarServico(nome, descricao);
    }

    // Usado pelo DAO ao carregar do CSV.
    public Servico(int id, String nome, String descricao){
        setId(id);
        editarServico(nome, descricao);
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

    public String getDescricao(){
        return descricao;
    }

    public void editarServico(String nome, String descricao){
        if(nome == null || nome.isBlank()){
            throw new IllegalArgumentException("Nome do serviço não pode estar vazio");
        }
        if(descricao == null){
            descricao = "";
        }
        validarTextoCsv(nome);
        validarTextoCsv(descricao);
        this.nome = nome;
        this.descricao = descricao;
    }

    private void validarTextoCsv(String texto){
        if(texto.contains(";") || texto.contains("\n") || texto.contains("\r") || texto.contains("\"")){
            throw new IllegalArgumentException("Texto possui caracteres invalidos");
        }
    }

    @Override
    public String toString() {
        return "Servico: " + id + " - " + nome;
    }
}
