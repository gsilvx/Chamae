package visual;

import Controller.AtendenteController;
import Controller.AtendimentoController;
import dto.AtendenteDTO;
import dto.AtendimentoDTO;
import java.awt.Color;
import java.io.IOException;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Painel de chamada (a tela da TV) — dono: Rafael.
 *
 * É a única tela do sistema desenhada com Graphics2D. Mostra a senha atual em
 * destaque, o guichê, o atendente, as 3 chamadas anteriores e um relógio.
 *
 * Um javax.swing.Timer de 1 s relê os dados e redesenha a tela. O desenho usa
 * medidas proporcionais ao tamanho da janela, então funciona maximizado na TV.
 *
 * Os dados vêm da lista de atendimentos do backend (AtendimentoController).
 */
public class PainelChamada extends javax.swing.JFrame {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    // Cores do painel (fundo escuro, para ler bem de longe).
    private static final Color COR_FUNDO = new Color(15, 23, 42);
    private static final Color COR_TOPO = new Color(30, 41, 59);
    private static final Color COR_LATERAL = new Color(22, 32, 52);
    private static final Color COR_TEXTO = Color.WHITE;
    private static final Color COR_TEXTO_FRACO = new Color(148, 163, 184);
    private static final Color COR_DESTAQUE = new Color(250, 204, 21);
    private static final Color COR_LINHA = new Color(51, 65, 85);

    private final AtendimentoController atendimentoController;
    private final AtendenteController atendenteController;

    // Dados mostrados no painel. senhaAtual == null quer dizer "ninguém chamado ainda".
    private String senhaAtual;
    private String guicheAtual;
    private String atendenteAtual;
    private final List<String[]> chamadasAnteriores = new ArrayList<>(); // {senha, guichê}

    private final javax.swing.Timer timer;

    public PainelChamada(AtendimentoController atendimentoController, AtendenteController atendenteController) {
        this.atendimentoController = atendimentoController;
        this.atendenteController = atendenteController;
        initComponents();
        carregarDados();

        // A cada 1 s: relê os dados e redesenha (o relógio também anda).
        timer = new javax.swing.Timer(1000, e -> {
            carregarDados();
            pnlDesenho.repaint();
        });
        timer.start();
    }

    // ===================== DADOS =====================

    private void carregarDados() {
        // TODO: trocar por um método do backend de "senha atual e últimas chamadas".
        // Enquanto ele não existe, usamos a lista de atendimentos: ela fica na
        // ordem em que foram criados, então o ÚLTIMO é a senha atual e os 3
        // antes dele são as chamadas anteriores.
        try {
            List<AtendimentoDTO> atendimentos = atendimentoController.listar();
            chamadasAnteriores.clear();
            if (atendimentos.isEmpty()) {
                senhaAtual = null;
                return;
            }

            // Lê os atendentes uma vez só, para achar o nome e o guichê de cada chamada.
            List<AtendenteDTO> atendentes = atendenteController.listar();

            AtendimentoDTO atual = atendimentos.get(atendimentos.size() - 1);
            AtendenteDTO atendente = buscarAtendente(atendentes, atual.getIdAtendente());
            senhaAtual = atual.getNumeroSenha();
            atendenteAtual = (atendente == null) ? "?" : atendente.getNome();
            guicheAtual = (atendente == null) ? "?" : String.valueOf(atendente.getGuiche());

            for (int i = atendimentos.size() - 2; i >= 0 && chamadasAnteriores.size() < 3; i--) {
                AtendenteDTO anterior = buscarAtendente(atendentes, atendimentos.get(i).getIdAtendente());
                String guiche = (anterior == null) ? "?" : String.valueOf(anterior.getGuiche());
                chamadasAnteriores.add(new String[] {atendimentos.get(i).getNumeroSenha(), guiche});
            }
        } catch (IOException | RuntimeException e) {
            // O painel atualiza a cada 1 s: em vez de abrir um aviso por segundo,
            // mantém o que já estava na tela e registra o erro no console.
            System.err.println("Painel: erro ao ler os dados: " + e.getMessage());
        }
    }

    /** Procura o atendente pelo id na lista; devolve null se não achar. */
    private AtendenteDTO buscarAtendente(List<AtendenteDTO> atendentes, int id) {
        for (AtendenteDTO atendente : atendentes) {
            if (atendente.getId() == id) {
                return atendente;
            }
        }
        return null;
    }

    // ===================== DESENHO (Graphics2D) =====================

    /**
     * O painel desenhado. O NetBeans cria o pnlDesenho com "new PainelDesenho()"
     * (código de criação personalizado, nas propriedades do componente).
     */
    private class PainelDesenho extends javax.swing.JPanel {

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;

            // Suaviza as bordas das letras e das formas.
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int largura = getWidth();
            int altura = getHeight();
            int margem = largura / 40;

            // Fundo
            g2.setColor(COR_FUNDO);
            g2.fillRect(0, 0, largura, altura);

            int alturaTopo = altura / 8;
            int larguraLateral = largura * 3 / 10;
            int xLateral = largura - larguraLateral;

            desenharTopo(g2, largura, alturaTopo, margem);
            desenharSenhaAtual(g2, xLateral, alturaTopo, altura);
            desenharChamadasAnteriores(g2, xLateral, larguraLateral, alturaTopo, altura, margem);
        }

        /** Barra de cima: nome do sistema à esquerda e relógio à direita. */
        private void desenharTopo(Graphics2D g2, int largura, int alturaTopo, int margem) {
            g2.setColor(COR_TOPO);
            g2.fillRect(0, 0, largura, alturaTopo);

            g2.setFont(new Font("Segoe UI", Font.BOLD, alturaTopo / 2));
            FontMetrics fm = g2.getFontMetrics();
            int y = (alturaTopo + fm.getAscent() - fm.getDescent()) / 2; // centro vertical

            g2.setColor(COR_TEXTO);
            g2.drawString("Chamaê", margem, y);

            String hora = LocalTime.now().format(FORMATO_HORA);
            g2.drawString(hora, largura - margem - fm.stringWidth(hora), y);
        }

        /** Parte principal: a senha atual bem grande, o guichê e o atendente. */
        private void desenharSenhaAtual(Graphics2D g2, int larguraArea, int alturaTopo, int altura) {
            int centroX = larguraArea / 2;
            int alturaArea = altura - alturaTopo;

            g2.setColor(COR_TEXTO_FRACO);
            g2.setFont(new Font("Segoe UI", Font.BOLD, alturaArea / 16));
            desenharCentralizado(g2, "SENHA", centroX, alturaTopo + alturaArea * 18 / 100);

            g2.setColor(COR_DESTAQUE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, alturaArea / 3));
            String senha = (senhaAtual == null) ? "---" : senhaAtual;
            desenharCentralizado(g2, senha, centroX, alturaTopo + alturaArea * 55 / 100);

            g2.setColor(COR_TEXTO);
            if (senhaAtual == null) {
                g2.setFont(new Font("Segoe UI", Font.BOLD, alturaArea / 14));
                desenharCentralizado(g2, "Aguardando chamadas", centroX, alturaTopo + alturaArea * 75 / 100);
            } else {
                g2.setFont(new Font("Segoe UI", Font.BOLD, alturaArea / 9));
                desenharCentralizado(g2, "Guichê " + guicheAtual, centroX, alturaTopo + alturaArea * 75 / 100);
            }

            if (senhaAtual != null) {
                g2.setColor(COR_TEXTO_FRACO);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, alturaArea / 16));
                desenharCentralizado(g2, "Atendente: " + atendenteAtual, centroX, alturaTopo + alturaArea * 88 / 100);
            }
        }

        /** Coluna da direita: as 3 chamadas anteriores, uma por linha. */
        private void desenharChamadasAnteriores(Graphics2D g2, int x, int larguraLateral,
                int alturaTopo, int altura, int margem) {
            g2.setColor(COR_LATERAL);
            g2.fillRect(x, alturaTopo, larguraLateral, altura - alturaTopo);

            int alturaLinha = (altura - alturaTopo) / 5;
            int y = alturaTopo + alturaLinha * 2 / 3;

            g2.setColor(COR_TEXTO_FRACO);
            g2.setFont(new Font("Segoe UI", Font.BOLD, alturaLinha / 4));
            g2.drawString("Últimas chamadas", x + margem, y);

            if (chamadasAnteriores.isEmpty()) {
                g2.setFont(new Font("Segoe UI", Font.PLAIN, alturaLinha / 5));
                g2.drawString("Nenhuma chamada ainda", x + margem, y + alturaLinha);
                return;
            }

            for (String[] chamada : chamadasAnteriores) {
                y += alturaLinha;

                // linha fina separando as chamadas
                g2.setColor(COR_LINHA);
                g2.drawLine(x + margem, y - alturaLinha * 2 / 3, x + larguraLateral - margem, y - alturaLinha * 2 / 3);

                g2.setColor(COR_TEXTO);
                g2.setFont(new Font("Segoe UI", Font.BOLD, alturaLinha / 2));
                g2.drawString(chamada[0], x + margem, y);

                g2.setColor(COR_TEXTO_FRACO);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, alturaLinha / 4));
                String guiche = "Guichê " + chamada[1];
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(guiche, x + larguraLateral - margem - fm.stringWidth(guiche), y);
            }
        }

        /** Escreve o texto com o centro em centroX (y é a linha de base do texto). */
        private void desenharCentralizado(Graphics2D g2, String texto, int centroX, int y) {
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(texto, centroX - fm.stringWidth(texto) / 2, y);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlDesenho = new PainelDesenho();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Painel de chamada");
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosed(java.awt.event.WindowEvent evt) {
                formWindowClosed(evt);
            }
        });

        javax.swing.GroupLayout pnlDesenhoLayout = new javax.swing.GroupLayout(pnlDesenho);
        pnlDesenho.setLayout(pnlDesenhoLayout);
        pnlDesenhoLayout.setHorizontalGroup(
            pnlDesenhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1000, Short.MAX_VALUE)
        );
        pnlDesenhoLayout.setVerticalGroup(
            pnlDesenhoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 600, Short.MAX_VALUE)
        );

        getContentPane().add(pnlDesenho, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowClosed(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosed
        timer.stop(); // a janela fechou: o Timer não precisa mais rodar
    }//GEN-LAST:event_formWindowClosed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlDesenho;
    // End of variables declaration//GEN-END:variables
}
