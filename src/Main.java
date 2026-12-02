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

public class Main {

    public static void main(String[] args) {
        // visual Nimbus
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
        }

        SwingUtilities.invokeLater(() -> {
            // cria tudo uma vez só
            try {
                ICliente clienteDAO = new ClienteDAO();
                IServico servicoDAO = new ServicoDAO();
                ISenha senhaDAO = new SenhaDAO(clienteDAO, servicoDAO);
                IAtendente atendenteDAO = new AtendenteDAO();
                IAtendimento atendimentoDAO = new AtendimentoDAO(senhaDAO);

                SistemaFila sistemaFila = new SistemaFila(senhaDAO);
                SenhaController senhaController = new SenhaController(sistemaFila, clienteDAO, servicoDAO);
                AtendenteController atendenteController = new AtendenteController(atendenteDAO, atendimentoDAO);
                AtendimentoController atendimentoController =
                        new AtendimentoController(atendenteDAO, atendimentoDAO, senhaDAO, sistemaFila);
                IndicadoresController indicadoresController = new IndicadoresController(atendimentoDAO, senhaDAO);
                ServicoController servicoController = new ServicoController(servicoDAO, senhaDAO);

                new TelaPrincipal(senhaController, atendenteController,
                        atendimentoController, indicadoresController, servicoController).setVisible(true);
            } catch (java.io.IOException e) {
                JOptionPane.showMessageDialog(null, "Erro ao carregar os dados: " + e.getMessage());
            }
        });
    }
}
