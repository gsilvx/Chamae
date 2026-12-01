package Controller;
import dto.IndicadoresDTO;
import model.Atendimento;
import persistence.IAtendimento;
import service.Indicadores;

import java.io.IOException;
import java.util.List;

public class IndicadoresController {

        private final IAtendimento dao;
        private final Indicadores indicadores;

        public IndicadoresController(IAtendimento dao) {
            this.dao = dao;
            this.indicadores = new Indicadores();
        }

        public IndicadoresDTO gerarIndicadores() throws IOException {

            List<Atendimento> atendimentos = dao.listar();

            return new IndicadoresDTO(
                    indicadores.calcularTempoMedioEspera(atendimentos),
                    indicadores.calcularDuracaoMedia(atendimentos),
                    indicadores.contarAtendimentos(atendimentos),
                    indicadores.calcularTaxaConclusao(atendimentos)
            );
        }
}
