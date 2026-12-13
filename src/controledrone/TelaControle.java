package controledrone;

import javax.swing.*;
import java.awt.*;

// TelaControle - Interface grafica com botoes
// Aqui voce ve o drone se movendo no painel e controla pelos botoes
public class TelaControle extends JFrame {
    private Drone drone = new Drone();
    
    private TelloConexao tello = new TelloConexao();
    private boolean modoReal = false; // false = Simulador, true = Tello Real
    
    private JLabel lblBateria, lblAltura, lblStatus, lblPos;
    private JProgressBar barraBateria;
    private PainelMapa painelMapa;
    private JTextArea log;
    private JTextField txtMissao;
    private JButton btnMissao;

    public TelaControle() {
        setTitle("Teco Teco Show - Drone");
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0,0));
        getContentPane().setBackground(new Color(26,29,35));

        // =====  TOPO  ===== APARTIR DAQUI TIVR QUE PEDIR MUITA AJUDA PARA IA MAS CONSEGUI ENTENDER BEM OS CODIGOS
        JPanel hud = new JPanel(new GridLayout(1,4,10,10));
        hud.setBackground(new Color(26,29,35));
        hud.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

        lblBateria = criarLabelHUD("BATERIA", "100%", new Color(0,230,120));
        lblAltura = criarLabelHUD("ALTURA", "0 cm", Color.WHITE);
        lblStatus = criarLabelHUD("STATUS", "DESLIGADO", Color.RED);
        lblPos = criarLabelHUD("POSICAO", "(0, 0)", new Color(0,180,255));

        hud.add(criarCardHUD(" BATERIA", lblBateria));
        hud.add(criarCardHUD(" ALTURA", lblAltura));
        hud.add(criarCardHUD(" STATUS", lblStatus));
        hud.add(criarCardHUD(" POSICAO", lblPos));
        add(hud, BorderLayout.NORTH);

        // ===== CENTRO DO MAPA =====
        painelMapa = new PainelMapa(drone);
        painelMapa.setBackground(new Color(30,34,42));
        painelMapa.setBorder(BorderFactory.createLineBorder(new Color(60,65,80), 2));
        add(painelMapa, BorderLayout.CENTER);

        // ===== DIREITA: PAINEL DE CONTROLE =====
        JPanel painelControle = new JPanel(new BorderLayout());
        painelControle.setBackground(new Color(26,29,35));
        painelControle.setBorder(BorderFactory.createEmptyBorder(0,10,10,12));

        JLabel tituloControle = new JLabel(" CONTROLE", SwingConstants.CENTER);
        tituloControle.setForeground(Color.WHITE);
        tituloControle.setFont(new Font("Arial", Font.BOLD, 14));
        painelControle.add(tituloControle, BorderLayout.NORTH);

        JPanel botoes = new JPanel(new GridLayout(14,1,5,5));
        botoes.setBackground(new Color(26,29,35));
        
                botoes.add(criarBotao("  CONECTAR TELLO", new Color(255, 200, 0), () -> {
                String msg = tello.conectar();
                if (tello.isConectado()) {
                modoReal = true;
                registrar(">> MODO REAL ATIVADO - " + msg);
                registrar(">> Bateria real: " + tello.bateria() + "%");
                } else {
                registrar(">> " + msg);
                 }
                }));

        botoes.add(criarBotao("  LIGAR", new Color(0,180,100), () -> { drone.ligar(); registrar(">> Drone ligado."); }));
        botoes.add(criarBotao("  DECOLAR", new Color(0,140,255), () -> registrar(drone.decolar())));
        botoes.add(criarBotao("  POUSAR", new Color(255,165,0), () -> registrar(drone.pousar())));
        botoes.add(criarBotao("  SUBIR  [R]", new Color(60,65,80), () -> registrar(drone.subir())));
        botoes.add(criarBotao("  DESCER  [F]", new Color(60,65,80), () -> registrar(drone.descer())));
        botoes.add(criarBotao("  FRENTE  [W]", new Color(60,65,80), () -> registrar(drone.frente())));
        botoes.add(criarBotao("  TRAS  [S]", new Color(60,65,80), () -> registrar(drone.tras())));
        botoes.add(criarBotao("  ESQUERDA  [A]", new Color(60,65,80), () -> registrar(drone.esquerda())));
        botoes.add(criarBotao("  DIREITA  [D]", new Color(60,65,80), () -> registrar(drone.direita())));
        botoes.add(criarBotao("  GIRAR ESQ.  [Q]", new Color(60,65,80), () -> registrar(drone.girarEsquerda())));
        botoes.add(criarBotao("  GIRAR DIR.  [E]", new Color(60,65,80), () -> registrar(drone.girarDireita())));
        botoes.add(criarBotao("  MUDAR VISAO", new Color(130,80,200), () -> {
            painelMapa.trocarVisao();
            registrar(">> Visao: " + painelMapa.getNomeVisao());
        }));
        botoes.add(criarBotao("  EMERGENCIA  [ESC]", new Color(220,40,40), () -> registrar(drone.emergencia())));
        botoes.add(criarBotao("  CARREGAR  [C]", new Color(0,180,100), () -> { drone.carregar(); registrar(">> Bateria 100%"); }));

        painelControle.add(botoes, BorderLayout.CENTER);
                // ===== PAINEL MISSAO AUTOMATICA =====
        JPanel painelMissao = new JPanel(new BorderLayout(5,5));
        painelMissao.setBackground(new Color(26,29,35));
        painelMissao.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0,180,255), 1),
            " MISSAO AUTOMATICA"
        ));
        ((javax.swing.border.TitledBorder) painelMissao.getBorder()).setTitleColor(Color.WHITE);

        txtMissao = new JTextField("subir, frente, frente, girar, descer, pousar");
        txtMissao.setBackground(new Color(15,17,22));
        txtMissao.setForeground(Color.WHITE);
        txtMissao.setFont(new Font("Consolas", Font.PLAIN, 11));

        btnMissao = new JButton(" EXECUTAR MISSAO");
        btnMissao.setBackground(new Color(0,180,255));
        btnMissao.setForeground(Color.WHITE);
        btnMissao.setFont(new Font("Arial", Font.BOLD, 11));
        btnMissao.setFocusPainted(false);
        btnMissao.addActionListener(e -> executarMissao());

        JLabel lblExemplo = new JLabel("<html><font color='#969ba5'>Ex: subir, frente, girar, descer, pousar<br>Comandos: subir, descer, frente, tras,<br>esquerda, direita, girar, decolar, pousar</font></html>", SwingConstants.CENTER);
        lblExemplo.setFont(new Font("Arial", Font.PLAIN, 10));

        painelMissao.add(txtMissao, BorderLayout.NORTH);
        painelMissao.add(btnMissao, BorderLayout.CENTER);
        painelMissao.add(lblExemplo, BorderLayout.SOUTH);
        painelControle.add(painelMissao, BorderLayout.SOUTH);
        add(painelControle, BorderLayout.EAST);

        // ===== EMBAIXO: LOG + BATERIA =====
        JPanel baixo = new JPanel(new BorderLayout());
        baixo.setBackground(new Color(26,29,35));
        baixo.setBorder(BorderFactory.createEmptyBorder(8,12,12,12));

        barraBateria = new JProgressBar(0,100);
        barraBateria.setValue(100);
        barraBateria.setStringPainted(true);
        barraBateria.setString("BATERIA 100%");
        barraBateria.setForeground(new Color(0,230,120));
        barraBateria.setBackground(new Color(50,55,65));
        barraBateria.setFont(new Font("Arial", Font.BOLD, 11));

        log = new JTextArea(5,20);
        log.setEditable(false);
        log.setBackground(new Color(15,17,22));
        log.setForeground(new Color(0,255,150));
        log.setFont(new Font("Consolas", Font.PLAIN, 12));
        log.setText("=== DRONE SIMULATOR INICIADO ===\n>> Aperte L para ligar | ESPACO para decolar\n");

        JLabel lblTeclado = new JLabel("W/A/S/D ou Setas = mover  |  R = subir  |  F = descer  |  Q/E = girar  |  ESPACO = decolar/pousar  |  ESC = emergencia", SwingConstants.CENTER);
        lblTeclado.setForeground(new Color(150,155,165));
        lblTeclado.setFont(new Font("Arial", Font.BOLD, 11));

        baixo.add(lblTeclado, BorderLayout.NORTH);
        baixo.add(barraBateria, BorderLayout.CENTER);
        baixo.add(new JScrollPane(log), BorderLayout.SOUTH);
        add(baixo, BorderLayout.SOUTH);

        configurarTeclado();
        atualizar();
    }

    // Cria um label branco e grande
    private JLabel criarLabelHUD(String titulo, String valor, Color cor) {
        JLabel l = new JLabel(valor, SwingConstants.CENTER);
        l.setForeground(cor);
        l.setFont(new Font("Arial", Font.BOLD, 18));
        return l;
    }

    // Cria um card e
    private JPanel criarCardHUD(String titulo, JLabel valor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(35,39,48));
        card.setBorder(BorderFactory.createLineBorder(new Color(60,65,80), 1));
        JLabel t = new JLabel(titulo, SwingConstants.CENTER);
        t.setForeground(new Color(150,155,165));
        t.setFont(new Font("Arial", Font.BOLD, 10));
        card.add(t, BorderLayout.NORTH);
        card.add(valor, BorderLayout.CENTER);
        return card;
    }
    
    // TECLADO - Controle pelo teclado (WASD + Setas + Espaco)
    // W / Seta Cima = Frente | S / Seta Baixo = Tras
    // A / Seta Esq. = Esquerda | D / Seta Dir. = Direita
    // Q / E = Girar | R = Subir | F = Descer | Espaco = Decolar/Pousar
    // L = Ligar | C = Carregar | Esc = Emergencia
    private void configurarTeclado() {
        setFocusable(true);
        // Garante que a janela receba o foco do teclado ao abrir
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowOpened(java.awt.event.WindowEvent e) { 
                requestFocusInWindow(); 
            }
        });
        // Clicar no mapa tambem devolve o foco para o teclado funcionar
        painelMapa.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { 
                requestFocusInWindow(); 
            }
        });

        addKeyListener(new java.awt.event.KeyAdapter() {
            @Override public void keyPressed(java.awt.event.KeyEvent e) {
                int tecla = e.getKeyCode();
                String msg = null;

                if (tecla == java.awt.event.KeyEvent.VK_W || tecla == java.awt.event.KeyEvent.VK_UP) {
                    msg = drone.frente();
                }
                else if (tecla == java.awt.event.KeyEvent.VK_S || tecla == java.awt.event.KeyEvent.VK_DOWN) {
                    msg = drone.tras();
                }
                else if (tecla == java.awt.event.KeyEvent.VK_A || tecla == java.awt.event.KeyEvent.VK_LEFT) {
                    msg = drone.esquerda();
                }
                else if (tecla == java.awt.event.KeyEvent.VK_D || tecla == java.awt.event.KeyEvent.VK_RIGHT) {
                    msg = drone.direita();
                }
                else if (tecla == java.awt.event.KeyEvent.VK_R) {
                    msg = drone.subir();
                }
                else if (tecla == java.awt.event.KeyEvent.VK_F) {
                    msg = drone.descer();
                }
                else if (tecla == java.awt.event.KeyEvent.VK_Q) {
                    msg = drone.girarEsquerda();
                }
                else if (tecla == java.awt.event.KeyEvent.VK_E) {
                    msg = drone.girarDireita();
                }
                else if (tecla == java.awt.event.KeyEvent.VK_L) {
                    drone.ligar();
                    msg = "Drone ligado. (tecla L)";
                }
                else if (tecla == java.awt.event.KeyEvent.VK_C) {
                    drone.carregar();
                    msg = "Bateria carregada: 100% (tecla C)";
                }
                else if (tecla == java.awt.event.KeyEvent.VK_ESCAPE) {
                    msg = drone.emergencia();
                }
                else if (tecla == java.awt.event.KeyEvent.VK_SPACE) {
                    // Espaco alterna: se esta voando, pousa. Se esta no chao, decola.
                    msg = drone.isVoando() ? drone.pousar() : drone.decolar();
                }

                if (msg != null) {
                    registrar(msg);
                    atualizar();
                }
            }
        });
    }
    

    // Cria um botao e ja liga ele a uma acao
    // Botao estilo : escuro, com cor por funcao
    private JButton criarBotao(String texto, Color corFundo, Runnable acao) {
        JButton b = new JButton(texto);
        b.setBackground(corFundo);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 11));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(new Color(255,255,255,40), 1));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> { acao.run(); atualizar(); requestFocusInWindow(); });
        return b;
    }
    
        // MISSAO AUTOMATICA - Executa os comandos um por um, com pausa
    // Funciona no simulador e no Tello real (usa o executar() que ja temos)
    private void executarMissao() {
        String texto = txtMissao.getText().trim();
        if (texto.isEmpty()) {
            registrar(">> Digite uma missao primeiro!");
            return;
        }

        // Separa por virgula: "subir, frente, girar" -> ["subir", "frente", "girar"]
        String[] passos = texto.split(",");
        registrar(">>  Iniciando missao com " + passos.length + " passos...");

        btnMissao.setEnabled(false);
        btnMissao.setText(" VOANDO MISSAO...");

        // Thread separada pra nao travar a tela enquanto voa
        new Thread(() -> {
            for (int i = 0; i < passos.length; i++) {
                String comando = passos[i].trim().toLowerCase();
                String resultado = "";

                // Traduz cada palavra para o comando do drone
                if (comando.equals("decolar")) resultado = executar("decolar", () -> drone.decolar(), () -> tello.decolar());
                else if (comando.equals("pousar")) resultado = executar("pousar", () -> drone.pousar(), () -> tello.pousar());
                else if (comando.equals("subir")) resultado = executar("subir", () -> drone.subir(), () -> tello.subir());
                else if (comando.equals("descer")) resultado = executar("descer", () -> drone.descer(), () -> tello.descer());
                else if (comando.equals("frente")) resultado = executar("frente", () -> drone.frente(), () -> tello.frente());
                else if (comando.equals("tras") || comando.equals("trás")) resultado = executar("tras", () -> drone.tras(), () -> tello.tras());
                else if (comando.equals("esquerda")) resultado = executar("esquerda", () -> drone.esquerda(), () -> tello.esquerda());
                else if (comando.equals("direita")) resultado = executar("direita", () -> drone.direita(), () -> tello.direita());
                else if (comando.equals("girar") || comando.equals("girar direita")) resultado = executar("girar", () -> drone.girarDireita(), () -> tello.girarDireita());
                else if (comando.equals("girar esquerda")) resultado = executar("girar esq", () -> drone.girarEsquerda(), () -> tello.girarEsquerda());
                else resultado = "Comando desconhecido: " + comando;

                final String msgFinal = ">> Passo " + (i+1) + "/" + passos.length + " - " + comando + " -> " + resultado;
                // Atualiza a tela na thread certa do Swing
                javax.swing.SwingUtilities.invokeLater(() -> {
                    registrar(msgFinal);
                    atualizar();
                });

                // Pausa de 1.5 segundos entre cada comando
                // No Tello real ele precisa desse tempo pra terminar o movimento
                try { Thread.sleep(1500); } catch (Exception e) {}
            }

            javax.swing.SwingUtilities.invokeLater(() -> {
                registrar(">>  Missao concluida!");
                btnMissao.setEnabled(true);
                btnMissao.setText(" EXECUTAR MISSAO");
            });
        }).start();
    }

    // Escreve no log e atualiza mapa
    private void registrar(String msg) {
        log.append(msg + "\n");
        painelMapa.repaint();
    }

    // Atualiza todos os labels com os dados atuais do drone
    // Atualiza com os dados do drone
    private void atualizar() {
        lblBateria.setText(drone.getBateria() + "%");
        lblAltura.setText(drone.getAltura() + " cm");
        lblPos.setText("(" + drone.getPosX() + ", " + drone.getPosY() + ")");

        // Status com cor
        if (drone.isVoando()) {
            lblStatus.setText("VOANDO");
            lblStatus.setForeground(new Color(0,230,120));
        } else if (drone.isLigado()) {
            lblStatus.setText("LIGADO NO CHAO");
            lblStatus.setForeground(new Color(255,200,0));
        } else {
            lblStatus.setText("DESLIGADO");
            lblStatus.setForeground(Color.RED);
        }

        // Bateria muda de cor
        barraBateria.setValue(drone.getBateria());
        barraBateria.setString("BATERIA " + drone.getBateria() + "%");
        if (drone.getBateria() < 20) {
            barraBateria.setForeground(Color.RED);
            lblBateria.setForeground(Color.RED);
        } else if (drone.getBateria() < 50) {
            barraBateria.setForeground(new Color(255,200,0));
            lblBateria.setForeground(new Color(255,200,0));
        } else {
            barraBateria.setForeground(new Color(0,230,120));
            lblBateria.setForeground(new Color(0,230,120));
        }
        painelMapa.repaint();
    }

    // Painel interno que desenha o drone como um circulo no mapa
    // Painel que desenha o drone como um drone de verdade: corpo + 4 helices
    // Painel que desenha o drone em 3 visoes: TOPO / LATERAL / FRENTE
    static class PainelMapa extends JPanel {
        private Drone d;
        private int visao = 0; // 0 = Topo, 1 = Lateral, 2 = Frente

        PainelMapa(Drone d){ this.d = d; }

        // Troca a visao e redesenha
        public void trocarVisao() {
            visao++;
            if (visao > 2) visao = 0;
            repaint();
        }

        public String getNomeVisao() {
            if (visao == 0) return "Topo";
            if (visao == 1) return "Lateral";
            return "Frente";
        }

        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (visao == 0) desenharTopo(g2);
            else if (visao == 1) desenharLateral(g2);
            else desenharFrente(g2);

            // Mostra qual visao esta ativa no canto
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            g2.drawString("Visao: " + getNomeVisao(), 10, 20);
        }

        // VISAO 1 - DE CIMA (a que voce ja tem)
        private void desenharTopo(Graphics2D g2) {
            int cx = getWidth()/2 + d.getPosX();
            int cy = getHeight()/2 + d.getPosY();

            g2.setColor(new Color(230,230,230));
            for(int x=0;x<getWidth();x+=40) g2.drawLine(x,0,x,getHeight());
            for(int y=0;y<getHeight();y+=40) g2.drawLine(0,y,getWidth(),y);

            int sombra = 50 - (d.getAltura() / 10);
            if (sombra < 18) sombra = 18;
            g2.setColor(new Color(0,0,0,40));
            g2.fillOval(cx - sombra/2, cy - sombra/2 + 8, sombra, sombra);

            boolean voando = d.isVoando();
            g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(50,50,50));
            g2.drawLine(cx-28, cy-28, cx+28, cy+28);
            g2.drawLine(cx+28, cy-28, cx-28, cy+28);

            int[][] motores = {{cx-30,cy-30},{cx+30,cy-30},{cx-30,cy+30},{cx+30,cy+30}};
            for(int i=0;i<4;i++){
                int mx = motores[i][0];
                int my = motores[i][1];
                if(voando){
                    g2.setColor(new Color(180,180,180,120));
                    g2.setStroke(new BasicStroke(3));
                    g2.drawOval(mx-16, my-6, 32, 12);
                } else {
                    g2.setColor(Color.LIGHT_GRAY);
                    g2.setStroke(new BasicStroke(3));
                    g2.drawLine(mx-14, my, mx+14, my);
                }
                g2.setColor(new Color(30,30,30));
                g2.fillOval(mx-8, my-8, 16, 16);
            }
            Color corCorpo = voando ? new Color(0,120,255) : Color.GRAY;
            g2.setColor(corCorpo);
            g2.fillRoundRect(cx-18, cy-14, 36, 28, 12, 12);
            g2.setColor(Color.WHITE);
            g2.fillOval(cx-5, cy-8, 10, 10);
            g2.setColor(Color.BLACK);
            g2.fillOval(cx-2, cy-5, 4, 4);
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString("Alt: " + d.getAltura() + "cm", cx-24, cy+48);
        }

        // VISAO 2 - DE LADO (mostra a altura de verdade!)
        private void desenharLateral(Graphics2D g2) {
            int chaoY = getHeight() - 60;
            // chao
            g2.setColor(new Color(100,180,100));
            g2.fillRect(0, chaoY, getWidth(), 60);
            g2.setColor(Color.BLACK);
            g2.drawLine(0, chaoY, getWidth(), chaoY);

            // altura: quanto maior, mais em cima ele fica
            int alturaPx = d.getAltura(); // 0 a 300cm vira pixel
            if (alturaPx > 220) alturaPx = 220;
            int cx = getWidth()/2 + d.getPosX();
            int cy = chaoY - 40 - alturaPx;

            // linha tracejada da altura
            g2.setColor(Color.RED);
            g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{6}, 0));
            g2.drawLine(cx, cy+20, cx, chaoY);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString(d.getAltura() + "cm", cx+10, (cy+chaoY)/2);

            // corpo de lado
            boolean voando = d.isVoando();
            g2.setColor(voando ? new Color(0,120,255) : Color.GRAY);
            g2.fillRoundRect(cx-50, cy-12, 100, 24, 12, 12);

            // helices de lado - girando se voando
            g2.setStroke(new BasicStroke(4));
            g2.setColor(voando ? new Color(180,180,180,150) : Color.DARK_GRAY);
            g2.drawLine(cx-70, cy-14, cx-30, cy-14);
            g2.drawLine(cx+30, cy-14, cx+70, cy-14);

            // perninhas
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(3));
            g2.drawLine(cx-30, cy+12, cx-30, cy+28);
            g2.drawLine(cx+30, cy+12, cx+30, cy+28);

            // camera
            g2.setColor(Color.BLACK);
            g2.fillOval(cx+38, cy-2, 12, 12);
        }

        // VISAO 3 - DE FRENTE (mostra o drone vindo pra voce)
        private void desenharFrente(Graphics2D g2) {
            int chaoY = getHeight() - 60;
            g2.setColor(new Color(100,180,100));
            g2.fillRect(0, chaoY, getWidth(), 60);
            g2.setColor(Color.BLACK);
            g2.drawLine(0, chaoY, getWidth(), chaoY);

            int alturaPx = d.getAltura();
            if (alturaPx > 220) alturaPx = 220;
            int cx = getWidth()/2;
            int cy = chaoY - 50 - alturaPx;

            // corpo grande de frente
            boolean voando = d.isVoando();
            g2.setColor(voando ? new Color(0,120,255) : Color.GRAY);
            g2.fillRoundRect(cx-45, cy-20, 90, 40, 15, 15);

            // 2 olhos / cameras
            g2.setColor(Color.WHITE);
            g2.fillOval(cx-30, cy-10, 16, 16);
            g2.fillOval(cx+14, cy-10, 16, 16);
            g2.setColor(Color.BLACK);
            g2.fillOval(cx-25, cy-5, 6, 6);
            g2.fillOval(cx+19, cy-5, 6, 6);

            // bracos laterais
            g2.setStroke(new BasicStroke(6));
            g2.setColor(new Color(50,50,50));
            g2.drawLine(cx-45, cy, cx-85, cy-25);
            g2.drawLine(cx+45, cy, cx+85, cy-25);

            // helices
            g2.setStroke(new BasicStroke(3));
            g2.setColor(voando ? new Color(180,180,180,150) : Color.DARK_GRAY);
            g2.drawOval(cx-100, cy-38, 32, 10);
            g2.drawOval(cx+68, cy-38, 32, 10);

            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString("Alt: " + d.getAltura() + "cm | Bat: " + d.getBateria() + "%", cx-70, cy+45);
        }
    }
}
