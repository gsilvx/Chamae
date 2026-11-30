package model;

import enums.ModoFila;
import enums.StatusSenha;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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

    // Retorna a próxima senha AGUARDANDO conforme o modo e marca como EM_ATENDIMENTO.
    // A senha continua na lista para manter o histórico (usado pelos indicadores).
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

    public void ordenarFIFO(){
        senhas.sort(Comparator.comparing(Senha::getHorarioChegada));
    }

    // PRIORITARIO primeiro; empate decidido pela ordem de chegada.
    public void ordenarPorPrioridade(){
        senhas.sort(Comparator.comparing(Senha::getPrioridade, Comparator.reverseOrder())
                .thenComparing(Senha::getHorarioChegada));
    }

    public List<Senha> getSenhas(){
        return Collections.unmodifiableList(senhas);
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
