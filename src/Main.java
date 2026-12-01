import Controller.AtendenteController;
import Controller.AtendimentoController;
import Controller.IndicadoresController;
import Controller.SenhaController;
import Controller.ServicoController;
import persistence.AtendenteDAO;
import persistence.AtendimentoDAO;
import persistence.ClienteDAO;
import persistence.IAtendente;
import persistence.IAtendimento;
import persistence.ICliente;
import persistence.ISenha;
import persistence.IServico;
import persistence.SenhaDAO;
import persistence.ServicoDAO;
import service.SistemaFila;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import visual.TelaPrincipal;

/** Ponto de entrada do Chamaê: cria os controllers e abre a tela principal. */
public class Main {

    public static void main(String[] args) {
        // Mesmo visual (Nimbus) que o NetBeans usa nos JFrame Form.
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Se o Nimbus não existir, fica o visual padrão do Java.
        }

        SwingUtilities.invokeLater(() -> {
            // Os controllers são criados UMA vez só. Todas as telas recebem estas
            // mesmas instâncias, para enxergarem a mesma fila.
            try {
                // DAOs: leem e gravam os arquivos CSV em src/data.
                ICliente clienteDAO = new ClienteDAO();
                IServico servicoDAO = new ServicoDAO();
                ISenha senhaDAO = new SenhaDAO(clienteDAO, servicoDAO);
                IAtendente atendenteDAO = new AtendenteDAO();
                IAtendimento atendimentoDAO = new AtendimentoDAO(senhaDAO);

                // A fila em memória e os controllers que as telas usam.
                SistemaFila sistemaFila = new SistemaFila(senhaDAO);
                SenhaController senhaController = new SenhaController(sistemaFila, clienteDAO, servicoDAO);
                AtendenteController atendenteController = new AtendenteController(atendenteDAO, atendimentoDAO);
                AtendimentoController atendimentoController =
                        new AtendimentoController(atendenteDAO, atendimentoDAO, senhaDAO, sistemaFila);
                IndicadoresController indicadoresController = new IndicadoresController(atendimentoDAO, senhaDAO);
                ServicoController servicoController = new ServicoController(servicoDAO, senhaDAO);

                new TelaPrincipal(sistemaFila, senhaController, atendenteController,
                        atendimentoController, indicadoresController, servicoController).setVisible(true);
            } catch (java.io.IOException e) {
                JOptionPane.showMessageDialog(null, "Erro ao carregar os dados: " + e.getMessage());
            }
        });
    }
}
