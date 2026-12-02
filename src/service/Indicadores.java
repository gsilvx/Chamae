package service;

import enums.Prioridade;
import enums.StatusSenha;
import model.Atendimento;
import model.Senha;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class Indicadores {

    public double calcularTempoMedioEspera(List<Atendimento> atendimentos){
        long tempoTotal = 0;
        int quantidade = 0;

        for(Atendimento atendimento : atendimentos){
            if(atendimento.getInicio() != null){
                long espera = Duration.between(
                        atendimento.getSenha().getHorarioChegada(),
                        atendimento.getInicio()
                ).toSeconds();

                tempoTotal += espera;
                quantidade++;
            }
        }
        if(quantidade == 0 ) {
            return 0;
        }
        // em minutos
        return (double) tempoTotal / quantidade / 60.0;
    }

    public double calcularDuracaoMedia(List<Atendimento> atendimentos){
       long total = 0;
       int quantidade = 0;

       for(Atendimento atendimento : atendimentos){
           if(atendimento.getFim() != null) {
               total += Duration.between(atendimento.getInicio(), atendimento.getFim()).toSeconds();
               quantidade++;
           }
       }
       if (quantidade == 0){
           return 0;
       }
       // em minutos
       return (double) total / quantidade / 60.0;
    }

    public int contarAtendimentos(List<Atendimento> atendimentos) {

        int quantidade = 0;

        for (Atendimento atendimento : atendimentos) {

            if (atendimento.getFim() != null) {
                quantidade++;
            }
        }

        return quantidade;
    }

    // concluidas / (concluidas + canceladas)
    public double calcularTaxaConclusao(List<Senha> senhas){

        int concluidas = 0;
        int canceladas = 0;

        for(Senha senha : senhas){

            if(senha.getStatus() == StatusSenha.CONCLUIDA){
                concluidas++;
            } else if(senha.getStatus() == StatusSenha.CANCELADA){
                canceladas++;
            }
        }

        if(concluidas + canceladas == 0){
            return 0;
        }
        return (double) concluidas / (concluidas + canceladas) * 100;
    }

    public Map<String, Integer> contarAtendimentosPorServico(
            List<Atendimento> atendimentos) {

        Map<String, Integer> quantidade = new LinkedHashMap<>();

        for (Atendimento atendimento : atendimentos) {

            if (atendimento.getFim() != null) {

                String servico = atendimento.getSenha()
                        .getServico().getNome();

                if (quantidade.containsKey(servico)) {
                    quantidade.put(servico, quantidade.get(servico) + 1);
                } else {
                    quantidade.put(servico, 1);
                }
            }
        }

        return quantidade;
    }

    public Double calcularTempoMedioEsperaPorPrioridade(
            List<Atendimento> atendimentos, Prioridade prioridade) {

        long tempoTotal = 0;
        int quantidade = 0;

        for (Atendimento atendimento : atendimentos) {

            if (atendimento.getSenha().getPrioridade() == prioridade
                    && atendimento.getInicio() != null) {

                tempoTotal += Duration.between(
                        atendimento.getSenha().getHorarioChegada(),
                        atendimento.getInicio()
                ).toSeconds();

                quantidade++;
            }
        }

        if (quantidade == 0) {
            return null;
        }

        return (double) tempoTotal / quantidade / 60.0;
    }
}
