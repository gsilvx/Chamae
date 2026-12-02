package model;

import enums.ModoFila;
import enums.Prioridade;
import enums.StatusSenha;

import java.util.ArrayList;
import java.util.List;

public class Fila {
    private List<Senha> senhas;
    private ModoFila modo;

    public Fila(){
        this.senhas = new ArrayList<>();
        this.modo = ModoFila.PRIORIDADE;
    }

    public void adicionarSenha(Senha senha){
        if(senha == null){
            throw new IllegalArgumentException("Senha não pode ser nula");
        }
        senhas.add(senha);
    }

    public void removerSenha(Senha senha){
        senhas.remove(senha);
    }

    public Senha chamarProxima(){
        if(modo == ModoFila.FIFO){
            ordenarFIFO();
        } else {
            ordenarPorPrioridade();
        }
        for(Senha senha : senhas){
            if(senha.getStatus() == StatusSenha.AGUARDANDO){
                senha.alterarStatus(StatusSenha.EM_ATENDIMENTO);
                return senha;
            }
        }
        return null;
    }

    // selection sort
    public void ordenarFIFO(){
        for(int i = 0; i < senhas.size() - 1; i++){
            int menor = i;
            for(int j = i + 1; j < senhas.size(); j++){
                if(senhas.get(j).getHorarioChegada().isBefore(senhas.get(menor).getHorarioChegada())){
                    menor = j;
                }
            }
            Senha aux = senhas.get(i);
            senhas.set(i, senhas.get(menor));
            senhas.set(menor, aux);
        }
    }

    public void ordenarPorPrioridade(){
        ordenarFIFO();

        List<Senha> prioritarias = new ArrayList<>();
        List<Senha> normais = new ArrayList<>();
        for(Senha senha : senhas){
            if(senha.getPrioridade() == Prioridade.PRIORITARIO){
                prioritarias.add(senha);
            } else {
                normais.add(senha);
            }
        }

        senhas.clear();
        senhas.addAll(prioritarias);
        senhas.addAll(normais);
    }

    // devolve uma cópia
    public List<Senha> getSenhas(){
        return new ArrayList<>(senhas);
    }

    public ModoFila getModo(){
        return modo;
    }

    public void setModo(ModoFila modo){
        if(modo == null){
            throw new IllegalArgumentException("Modo não pode ser nulo");
        }
        this.modo = modo;
    }

    public boolean estaVazia(){
        return senhas.isEmpty();
    }

    public int tamanho(){
        return senhas.size();
    }
}
