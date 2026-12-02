package Controller;
import dto.IndicadoresDTO;
import enums.Prioridade;
import model.Atendimento;
import model.Senha;
import persistence.IAtendimento;
import persistence.ISenha;
import service.Indicadores;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class IndicadoresController {

        private final IAtendimento dao;
        private final ISenha senhaDAO;
        private final Indicadores indicadores;

        public IndicadoresController(IAtendimento dao, ISenha senhaDAO) {
            this.dao = dao;
            this.senhaDAO = senhaDAO;
            this.indicadores = new Indicadores();
        }

        public IndicadoresDTO gerarIndicadores() throws IOException {

            List<Atendimento> atendimentos = dao.listar();

            // A taxa usa as senhas: as canceladas nao chegam a virar atendimento.
            List<Senha> senhas = senhaDAO.listar();

            return new IndicadoresDTO(
                    indicadores.calcularTempoMedioEspera(atendimentos),
                    indicadores.calcularDuracaoMedia(atendimentos),
                    indicadores.contarAtendimentos(atendimentos),
                    indicadores.calcularTaxaConclusao(senhas)
            );
        }

        public Map<String, Integer> contarAtendimentosPorServico()
                throws IOException {

            return indicadores.contarAtendimentosPorServico(
                    dao.listar());
        }

        public Double calcularTempoMedioEsperaPorPrioridade(
                Prioridade prioridade) throws IOException {

            return indicadores.calcularTempoMedioEsperaPorPrioridade(
                    dao.listar(), prioridade);
        }
}
