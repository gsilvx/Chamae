package service;

import enums.StatusSenha;
import model.Atendimento;
import model.Senha;
import java.time.Duration;
import java.util.List;


public class Indicadores {

    public double calcularTempoMedioEspera(List<Atendimento> atendimentos){
        long tempoTotal = 0;
        int quantidade = 0;

        for(Atendimento atendimento : atendimentos){
            if(atendimento.getInicio() != null){
                long espera = Duration.between(
                        //Ajustar esse get na implementacao
                        atendimento.getSenha().getHorarioChegada(),
                        atendimento.getInicio()
                ).toMinutes();

                tempoTotal += espera;
                quantidade++;
            }
        }
        if(quantidade == 0 ) {
            return 0;
        }
        return (double) tempoTotal / quantidade;
    }

    public double calcularDuracaoMedia(List<Atendimento> atendimentos){
       long total = 0;
       int quantidade = 0;

       for(Atendimento atendimento : atendimentos){
           if(atendimento.getFim() != null) {
               total += atendimento.calcularDuracao();
               quantidade++;
           }
       }
       if (quantidade == 0){
           return 0;
       }
       return (double) total / quantidade;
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

    // Taxa = concluidas / (concluidas + canceladas), de 0 a 100.
    // Senhas aguardando ou em atendimento ainda nao terminaram: ficam fora da conta.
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
}
