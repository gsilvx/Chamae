package dto;

public class IndicadoresDTO {
    private double tempoMedioEspera;
    private double duracaoMedia;
    private int quantidadeAtendimentos;
    private double taxaConclusao;

    public IndicadoresDTO(double tempoMedioEspera, double duracaoMedia, int quantidadeAtendimentos,
                          double taxaConclusao) {

        this.tempoMedioEspera = tempoMedioEspera;
        this.duracaoMedia = duracaoMedia;
        this.quantidadeAtendimentos = quantidadeAtendimentos;
        this.taxaConclusao = taxaConclusao;
    }

    public double getTempoMedioEspera() {
        return tempoMedioEspera;
    }

    public double getDuracaoMedia() {
        return duracaoMedia;
    }

    public int getQuantidadeAtendimentos() {
        return quantidadeAtendimentos;
    }

    public double getTaxaConclusao() {
        return taxaConclusao;
    }
}
