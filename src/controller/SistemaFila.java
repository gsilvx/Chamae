package controller;

import enums.Prioridade;
import enums.StatusSenha;
import model.Atendente;
import model.Atendimento;
import model.Cliente;
import model.Fila;
import model.Senha;
import model.Servico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SistemaFila {
    private Fila fila;
    private List<Atendente> atendentes;
    private List<Servico> servicos;
    private List<Atendimento> atendimentos;
    private int contadorSenha;

    public SistemaFila(){
        this.fila = new Fila();
        this.atendentes = new ArrayList<>();
        this.servicos = new ArrayList<>();
        this.atendimentos = new ArrayList<>();
        this.contadorSenha = 0;
    }

    public Senha emitirSenha(Cliente cliente, Servico servico, Prioridade prioridade){
        if(!servicos.contains(servico)){
            throw new IllegalArgumentException("Serviço não cadastrado no sistema");
        }
        Senha senha = new Senha(gerarNumeroSenha(prioridade), prioridade, cliente, servico);
        fila.adicionarSenha(senha);
        return senha;
    }

    public Senha chamarProximo(){
        return fila.chamarProxima();
    }

    public void cancelarSenha(Senha senha){
        if(senha == null){
            throw new IllegalArgumentException("Senha não pode ser nula");
        }
        senha.alterarStatus(StatusSenha.CANCELADA);
    }

    public void cadastrarAtendente(Atendente atendente){
        if(atendente == null){
            throw new IllegalArgumentException("Atendente não pode ser nulo");
        }
        if(!atendentes.contains(atendente)){
            atendentes.add(atendente);
        }
    }

    public void removerAtendente(Atendente atendente){
        atendentes.remove(atendente);
    }

    public void cadastrarServico(Servico servico){
        if(servico == null){
            throw new IllegalArgumentException("Serviço não pode ser nulo");
        }
        if(!servicos.contains(servico)){
            servicos.add(servico);
        }
    }

    public void removerServico(Servico servico){
        servicos.remove(servico);
    }

    public void registrarAtendimento(Atendimento atendimento){
        if(atendimento == null){
            throw new IllegalArgumentException("Atendimento não pode ser nulo");
        }
        atendimentos.add(atendimento);
    }

    public Fila getFila(){
        return fila;
    }

    public List<Atendente> getAtendentes(){
        return Collections.unmodifiableList(atendentes);
    }

    public List<Servico> getServicos(){
        return Collections.unmodifiableList(servicos);
    }

    public List<Atendimento> getAtendimentos(){
        return Collections.unmodifiableList(atendimentos);
    }

    // Ex.: P001 para prioritário, N002 para normal. Contador único para as duas.
    private String gerarNumeroSenha(Prioridade prioridade){
        contadorSenha++;
        String prefixo = (prioridade == Prioridade.PRIORITARIO) ? "P" : "N";
        return prefixo + String.format("%03d", contadorSenha);
    }
}
