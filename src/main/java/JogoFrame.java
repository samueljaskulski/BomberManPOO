import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class JogoFrame extends JFrame implements ActionListener, KeyListener, OuvinteJogo {
    private final Partida partida;
    private final JanelaInicial menu;
    private final Tabuleiro tab;
    private final PainelTabuleiro painel;
    private final JLabel lblVidas = new JLabel(), lblBombas = new JLabel(), lblRaio = new JLabel(),
            lblPontos = new JLabel(), lblDicas = new JLabel(), lblMsg = new JLabel(" ");
    private final JButton btnPausa = new JButton("Pausar"), btnDica = new JButton("Dica"),
            btnDebug = new JButton("DEBUG"), btnSair = new JButton("Sair");

    public JogoFrame(Partida partida, JanelaInicial menu) {
        super("Bomberman POO - " + partida.getNome() + " (" + Partida.NIVEIS[partida.getNivel()] + ")");
        this.partida = partida;
        this.menu = menu;
        Personagem p = new Personagem(partida.getVidas(), partida.getMaxBombas(), partida.getRaio(), partida.getPontos());
        tab = new Tabuleiro(partida.getMapa(), p, partida.getDicas());
        painel = new PainelTabuleiro(tab);

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        topo.add(lblVidas);
        topo.add(lblBombas);
        topo.add(lblRaio);
        topo.add(lblPontos);
        topo.add(lblDicas);
        JButton[] bs = {btnPausa, btnDica, btnDebug, btnSair};
        for (JButton b : bs) {
            b.setFocusable(false);
            b.addActionListener(this);
            topo.add(b);
        }
        topo.setBackground(new Color(35, 35, 70));
        JLabel[] ls = {lblVidas, lblBombas, lblRaio, lblPontos, lblDicas, lblMsg};
        for (JLabel l : ls) {
            l.setForeground(Color.WHITE);
            l.setFont(new Font("SansSerif", Font.BOLD, 13));
        }
        lblMsg.setOpaque(true);
        lblMsg.setBackground(new Color(35, 35, 70));
        setLayout(new BorderLayout());
        add(topo, BorderLayout.NORTH);
        add(painel, BorderLayout.CENTER);
        add(lblMsg, BorderLayout.SOUTH);
        addKeyListener(this);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(760, 740);
        setMinimumSize(new Dimension(640, 620));
        setLocationRelativeTo(null);
        tab.setOuvinte(this);
        atualizarHud();
        tab.iniciar();
        requestFocusInWindow();
    }

    private void atualizarHud() {
        Personagem p = tab.getJogador();
        lblVidas.setText("Vidas: " + p.getVidas());
        lblBombas.setText("Bombas: " + tab.getBombas().size() + "/" + p.getMaxBombas());
        lblRaio.setText("Raio: " + p.getRaio());
        lblPontos.setText("Pontuação: " + p.getPontos());
        lblDicas.setText("Dicas: " + tab.getDicas());
        btnPausa.setText(tab.isPausado() ? "Continuar" : "Pausar");
    }

    @Override
    public void atualizado() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                atualizarHud();
                painel.atualizar();
            }
        });
    }

    @Override
    public void vidaPerdida(final int vidasRestantes) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (vidasRestantes <= 0) {
                    lblMsg.setText("Você perdeu a última vida! Sem vidas restantes.");
                    JOptionPane.showMessageDialog(JogoFrame.this,
                            "Você perdeu uma vida e não tem mais vidas restantes!",
                            "Vida perdida", JOptionPane.WARNING_MESSAGE);
                } else {
                    lblMsg.setText("Você perdeu uma vida! Vidas restantes: " + vidasRestantes);
                    JOptionPane.showMessageDialog(JogoFrame.this,
                            "Você perdeu uma vida! Vidas restantes: " + vidasRestantes,
                            "Vida perdida", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
    }

    @Override
    public void fimDeJogo(final boolean venceu) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                atualizarHud();
                painel.atualizar();
                finalizar(venceu);
            }
        });
    }

    private void finalizar(boolean venceu) {
        int pts = tab.getJogador().getPontos();
        try {
            Ranking.adicionar(partida.getNome(), pts);
        } catch (ArquivoJogoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Ranking", JOptionPane.WARNING_MESSAGE);
        }
        String titulo = venceu ? "Você GANHOU!" : "Você MORREU!";
        String[] op = {"Reiniciar Jogo", "Novo Jogo"};
        int r = JOptionPane.showOptionDialog(this, titulo + "\nPontuação: " + pts,
                "Fim de jogo", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, op, op[0]);
        if (r == 0) reiniciar();
        else voltarMenu();
    }

    private void reiniciar() {
        tab.encerrar();
        dispose();
        new JogoFrame(partida.reiniciada(), menu).setVisible(true);
    }

    private void voltarMenu() {
        tab.encerrar();
        dispose();
        menu.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        if (o == btnPausa) {
            tab.setPausado(!tab.isPausado());
            atualizarHud();
        } else if (o == btnDebug) {
            tab.alternarDebug();
        } else if (o == btnDica) {
            dica();
        } else if (o == btnSair) {
            sair();
        }
        requestFocusInWindow();
    }

    private void dica() {
        boolean antes = tab.isPausado();
        tab.setPausado(true);

        final JDialog dlg = new JDialog(this, "Dica", true);
        dlg.setLayout(new GridLayout(0, 1, 6, 6));
        ((JComponent) dlg.getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        final JTextField txtLinha = new JTextField(6);
        final JTextField txtColuna = new JTextField(6);
        JPanel campos = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        campos.add(new JLabel("Linha:"));
        campos.add(txtLinha);
        campos.add(new JLabel("Coluna:"));
        campos.add(txtColuna);

        JButton btnConsultar = new JButton("Consultar");
        JButton btnFechar = new JButton("Cancelar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        botoes.add(btnConsultar);
        botoes.add(btnFechar);

        dlg.add(new JLabel("Informe a posição (0 a " + (tab.getTamanho() - 1) + "):"));
        dlg.add(campos);
        dlg.add(botoes);

        btnConsultar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int l = Integer.parseInt(txtLinha.getText().trim());
                    int c = Integer.parseInt(txtColuna.getText().trim());
                    String msg = tab.dica(l, c);
                    dlg.dispose();
                    JOptionPane.showMessageDialog(JogoFrame.this, msg, "Dica", JOptionPane.INFORMATION_MESSAGE);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dlg, "Digite dois números inteiros válidos.", "Dica", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        btnFechar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dlg.dispose();
            }
        });

        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);

        tab.setPausado(antes);
        atualizarHud();
    }

    private void sair() {
        boolean antes = tab.isPausado();
        tab.setPausado(true);
        String[] op = {"Salvar e ir ao menu", "Sair do jogo", "Reiniciar Jogo", "Fechar tudo", "Continuar"};
        int r = JOptionPane.showOptionDialog(this, "O que você deseja fazer?", "Sair",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, op, op[4]);
        if (r == 0) {
            try {
                Arquivos.salvarJogo(tab.instantaneo(partida.getNome(), partida.getNivel()), this);
                voltarMenu();
            } catch (ArquivoJogoException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Salvar", JOptionPane.ERROR_MESSAGE);
                tab.setPausado(antes);
                atualizarHud();
            }
        } else if (r == 1) {
            voltarMenu();
        } else if (r == 2) {
            reiniciar();
        } else if (r == 3) {
            tab.encerrar();
            System.exit(0);
        } else {
            tab.setPausado(antes);
            atualizarHud();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (tab.isPausado()) return;
        try {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_W:
                case KeyEvent.VK_UP:
                    tab.moverJogador(-1, 0);
                    break;
                case KeyEvent.VK_S:
                case KeyEvent.VK_DOWN:
                    tab.moverJogador(1, 0);
                    break;
                case KeyEvent.VK_A:
                case KeyEvent.VK_LEFT:
                    tab.moverJogador(0, -1);
                    break;
                case KeyEvent.VK_D:
                case KeyEvent.VK_RIGHT:
                    tab.moverJogador(0, 1);
                    break;
                case KeyEvent.VK_SPACE:
                case KeyEvent.VK_B:
                    tab.plantarBomba();
                    break;
                default:
                    return;
            }
            lblMsg.setText(" ");
        } catch (MovimentoInvalidoException ex) {
            lblMsg.setText(ex.getMessage());
        } catch (LimiteDeBombasAtingidoException ex) {
            lblMsg.setText(ex.getMessage());
        }
    }

    @Override
    public void keyReleased(KeyEvent e) { }

    @Override
    public void keyTyped(KeyEvent e) { }
}