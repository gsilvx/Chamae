package visual;

import Controller.AtendenteController;
import Controller.AtendimentoController;
import Controller.SenhaController;
import dto.AtendenteDTO;
import dto.AtendimentoDTO;
import dto.SenhaDTO;
import enums.ModoFila;
import enums.Prioridade;
import enums.StatusAtendente;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Tela "Fila" — dono: Rafael.
 *
 * Mostra as senhas aguardando (na ordem FIFO ou Prioridade), chama a próxima
 * senha para um atendente livre e finaliza os atendimentos. Os dados vêm dos
 * controllers do backend; a tela só mostra e repassa os cliques.
 */
public class TelaFila extends javax.swing.JFrame {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final SenhaController senhaController;
    private final AtendenteController atendenteController;
    private final AtendimentoController atendimentoController;
    private final TelaPrincipal telaPrincipal;

    // O combo e a tabela "Em atendimento" mostram textos; estas listas guardam
    // os objetos na mesma ordem, para saber qual foi escolhido (pelo índice).
    private final List<AtendenteDTO> atendentesLivres = new ArrayList<>();
    private final List<AtendimentoDTO> emAtendimento = new ArrayList<>();

    // A cada 30 s a tabela de aguardando é recarregada, para a coluna Espera
    // não ficar parada. javax.swing.Timer roda na thread da tela.
    private final javax.swing.Timer timerEspera
            = new javax.swing.Timer(30000, e -> carregarAguardando());

    public TelaFila(SenhaController senhaController, AtendenteController atendenteController,
            AtendimentoController atendimentoController, TelaPrincipal telaPrincipal) {
        this.senhaController = senhaController;
        this.atendenteController = atendenteController;
        this.atendimentoController = atendimentoController;
        this.telaPrincipal = telaPrincipal;
        
        initComponents();
        timerEspera.start();
    }

    // ===================== CARREGAR OS DADOS =====================
    /**
     * Recarrega as duas tabelas e o combo.
     */
    private void carregarDados() {
        carregarAguardando();
        try {
            carregarAtendentesLivres();
            carregarEmAtendimento();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao ler os dados: " + e.getMessage());
        }
    }

    private void carregarAguardando() {
        // Avisa o backend a estratégia escolhida; ele devolve a lista já na ordem de chamada.
        senhaController.alterarModo(rbPrioridade.isSelected() ? ModoFila.PRIORIDADE : ModoFila.FIFO);

        DefaultTableModel modelo = (DefaultTableModel) tblAguardando.getModel();
        modelo.setRowCount(0); // limpa a tabela

        for (SenhaDTO senha : senhaController.listarAguardando()) {
            String tipo = (senha.getPrioridade() == Prioridade.PRIORITARIO) ? "Prioritário" : "Normal";
            long espera = Duration.between(senha.getHorarioChegada(), LocalDateTime.now()).toMinutes();
            modelo.addRow(new Object[]{
                senha.getNumero(),
                senha.getNomeCliente(),
                senha.getNomeServico(),
                tipo,
                senha.getHorarioChegada().format(FORMATO_HORA),
                espera + " min"
            });
        }

        lblAguardando.setText("Aguardando: " + modelo.getRowCount());
    }

    private void carregarAtendentesLivres() throws IOException {
        atendentesLivres.clear();
        cmbAtendente.removeAllItems();

        for (AtendenteDTO atendente : atendenteController.listar()) {
            if (atendente.getStatusAtendente() == StatusAtendente.DISPONIVEL) {
                atendentesLivres.add(atendente);
                // TODO: mostrar também o guichê quando o backend tiver esse campo.
                cmbAtendente.addItem(atendente.getNome());
            }
        }
    }

    private void carregarEmAtendimento() throws IOException {
        emAtendimento.clear();
        DefaultTableModel modelo = (DefaultTableModel) tblEmAtendimento.getModel();
        modelo.setRowCount(0);

        for (AtendimentoDTO atendimento : atendimentoController.listar()) {
            if (atendimento.getFim() == null) { // ainda não foi finalizado
                emAtendimento.add(atendimento);
                modelo.addRow(new Object[]{
                    atendimento.getNumeroSenha(),
                    "—", // TODO: o atendimento do backend ainda não traz o nome do cliente
                    nomeDoAtendente(atendimento.getIdAtendente()),
                    "—", // TODO: guichê, quando o backend tiver esse campo
                    atendimento.getInicio().format(FORMATO_HORA)
                });
            }
        }
    }

    private String nomeDoAtendente(int id) throws IOException {
        AtendenteDTO atendente = atendenteController.buscarPorId(id);
        return (atendente == null) ? "?" : atendente.getNome();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        grupoEstrategia = new javax.swing.ButtonGroup();
        lblEstrategia = new javax.swing.JLabel();
        rbFifo = new javax.swing.JRadioButton();
        rbPrioridade = new javax.swing.JRadioButton();
        lblAguardando = new javax.swing.JLabel();
        lblSenhasAguardando = new javax.swing.JLabel();
        scrollAguardando = new javax.swing.JScrollPane();
        tblAguardando = new javax.swing.JTable();
        lblAtendente = new javax.swing.JLabel();
        cmbAtendente = new javax.swing.JComboBox<>();
        btnChamar = new javax.swing.JButton();
        lblEmAtendimento = new javax.swing.JLabel();
        scrollEmAtendimento = new javax.swing.JScrollPane();
        tblEmAtendimento = new javax.swing.JTable();
        btnFinalizar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        jButton_voltar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Fila");
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowActivated(java.awt.event.WindowEvent evt) {
                formWindowActivated(evt);
            }
            public void windowClosed(java.awt.event.WindowEvent evt) {
                formWindowClosed(evt);
            }
        });

        lblEstrategia.setText("Estratégia:");

        grupoEstrategia.add(rbFifo);
        rbFifo.setSelected(true);
        rbFifo.setText("FIFO");
        rbFifo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbFifoActionPerformed(evt);
            }
        });

        grupoEstrategia.add(rbPrioridade);
        rbPrioridade.setText("Prioridade");
        rbPrioridade.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbPrioridadeActionPerformed(evt);
            }
        });

        lblAguardando.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblAguardando.setText("Aguardando: 0");

        lblSenhasAguardando.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblSenhasAguardando.setText("Senhas aguardando");

        tblAguardando.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Senha", "Cliente", "Serviço", "Tipo", "Chegada", "Espera"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblAguardando.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollAguardando.setViewportView(tblAguardando);

        lblAtendente.setText("Atendente livre:");

        btnChamar.setText("Chamar próxima");
        btnChamar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChamarActionPerformed(evt);
            }
        });

        lblEmAtendimento.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblEmAtendimento.setText("Em atendimento");

        tblEmAtendimento.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Senha", "Cliente", "Atendente", "Guichê", "Início"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblEmAtendimento.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollEmAtendimento.setViewportView(tblEmAtendimento);

        btnFinalizar.setText("Finalizar");
        btnFinalizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFinalizarActionPerformed(evt);
            }
        });

        btnCancelar.setText("Cancelar");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });

        jButton_voltar.setText("Voltar");
        jButton_voltar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton_voltarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollAguardando, javax.swing.GroupLayout.DEFAULT_SIZE, 860, Short.MAX_VALUE)
                    .addComponent(scrollEmAtendimento)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblEstrategia)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(rbFifo)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(rbPrioridade)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblAguardando))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jButton_voltar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnFinalizar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCancelar))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblSenhasAguardando)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblAtendente)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbAtendente, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnChamar))
                            .addComponent(lblEmAtendimento))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblEstrategia)
                    .addComponent(rbFifo)
                    .addComponent(rbPrioridade)
                    .addComponent(lblAguardando))
                .addGap(18, 18, 18)
                .addComponent(lblSenhasAguardando)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollAguardando, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAtendente)
                    .addComponent(cmbAtendente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnChamar))
                .addGap(18, 18, 18)
                .addComponent(lblEmAtendimento)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollEmAtendimento, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnFinalizar)
                            .addComponent(btnCancelar))
                        .addGap(20, 20, 20))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jButton_voltar)
                        .addContainerGap())))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // ===================== EVENTOS =====================

    private void formWindowActivated(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowActivated
        // Voltando de um aviso (JOptionPane) desta própria tela, não recarrega:
        // se o aviso fosse um erro, ele apareceria de novo sem parar.
        if (evt.getOppositeWindow() instanceof java.awt.Dialog) {
            return;
        }
        // Sempre que a janela volta a ficar ativa, relê tudo: algo pode ter
        // mudado em outra tela (ex.: uma senha emitida).
        carregarDados();
    }//GEN-LAST:event_formWindowActivated

    private void formWindowClosed(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosed
        timerEspera.stop(); // a janela fechou: o Timer não precisa mais rodar
    }//GEN-LAST:event_formWindowClosed

    private void rbFifoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbFifoActionPerformed
        carregarAguardando(); // trocar a estratégia muda a ordem da tabela
    }//GEN-LAST:event_rbFifoActionPerformed

    private void rbPrioridadeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbPrioridadeActionPerformed
        carregarAguardando();
    }//GEN-LAST:event_rbPrioridadeActionPerformed

    private void btnChamarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChamarActionPerformed
        int indice = cmbAtendente.getSelectedIndex();
        if (indice == -1) {
            JOptionPane.showMessageDialog(this, "Nenhum atendente livre.");
            return;
        }
        AtendenteDTO atendente = atendentesLivres.get(indice);

        try {
            // 1) A fila marca a próxima senha (na estratégia escolhida) como em atendimento.
            SenhaDTO senha = senhaController.chamarProximo();
            if (senha == null) {
                JOptionPane.showMessageDialog(this, "Não há senhas aguardando.");
                return;
            }
            // 2) Registra o atendimento dessa senha com o atendente escolhido.
            // TODO: pedir ao backend um método só que faça os dois passos juntos.
            atendimentoController.iniciarAtendimento(atendente.getId(), senha.getNumero());
        } catch (IOException | RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        carregarDados();
    }//GEN-LAST:event_btnChamarActionPerformed

    private void btnFinalizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFinalizarActionPerformed
        int linha = tblEmAtendimento.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um atendimento na tabela \"Em atendimento\".");
            return;
        }

        try {
            atendimentoController.finalizarAtendimento(emAtendimento.get(linha).getId());
        } catch (IOException | RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        carregarDados();
    }//GEN-LAST:event_btnFinalizarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        int linha = tblEmAtendimento.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um atendimento na tabela \"Em atendimento\".");
            return;
        }

        // TODO: o backend ainda não tem como cancelar um atendimento em andamento
        // (o cancelarSenha só vale para senha aguardando). Quando tiver:
        // 1) pedir confirmação com JOptionPane.showConfirmDialog;
        // 2) chamar o método do backend; 3) carregarDados().
        JOptionPane.showMessageDialog(this,
                "Cancelar um atendimento em andamento ainda não está disponível.");
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void jButton_voltarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton_voltarActionPerformed
        telaPrincipal.setVisible(true);
        dispose();
    }//GEN-LAST:event_jButton_voltarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnChamar;
    private javax.swing.JButton btnFinalizar;
    private javax.swing.JComboBox<String> cmbAtendente;
    private javax.swing.ButtonGroup grupoEstrategia;
    private javax.swing.JButton jButton_voltar;
    private javax.swing.JLabel lblAguardando;
    private javax.swing.JLabel lblAtendente;
    private javax.swing.JLabel lblEmAtendimento;
    private javax.swing.JLabel lblEstrategia;
    private javax.swing.JLabel lblSenhasAguardando;
    private javax.swing.JRadioButton rbFifo;
    private javax.swing.JRadioButton rbPrioridade;
    private javax.swing.JScrollPane scrollAguardando;
    private javax.swing.JScrollPane scrollEmAtendimento;
    private javax.swing.JTable tblAguardando;
    private javax.swing.JTable tblEmAtendimento;
    // End of variables declaration//GEN-END:variables
}
