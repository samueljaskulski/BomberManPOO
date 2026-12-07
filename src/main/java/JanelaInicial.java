import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;

public class JanelaInicial extends JFrame implements ActionListener {
    private final JButton btnJogar = new JButton("Jogar"), btnRanking = new JButton("Ranking"), btnSair = new JButton("Sair");

    public JanelaInicial() {
        super("Bomberman POO");
        setLayout(new GridLayout(0, 1, 8, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        JLabel t = new JLabel("BOMBERMAN POO", SwingConstants.CENTER);
        t.setFont(new Font("SansSerif", Font.BOLD, 26));
        add(t); add(btnJogar); add(btnRanking); add(btnSair);
        btnJogar.addActionListener(this); btnRanking.addActionListener(this); btnSair.addActionListener(this);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    @Override public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnJogar) {
            JanelaNovoJogo d = new JanelaNovoJogo(this);
            d.setVisible(true);
            Partida p = d.getPartida();
            if (p != null) { setVisible(false); new JogoFrame(p, this).setVisible(true); }
        } else if (e.getSource() == btnRanking) {
            mostrarRanking();
        } else {
            String[] op = {"Encerrar", "Cancelar"};
            int r = JOptionPane.showOptionDialog(this, "Deseja encerrar o jogo?\n(Para salvar, use o botão Sair durante a partida.)",
                    "Sair", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, op, op[1]);
            if (r == 0) System.exit(0);
        }
    }

    private void mostrarRanking() {
        try {
            List<RegistroRanking> r = Ranking.listar();
            StringBuilder sb = new StringBuilder("TOP 10 (por pontuação)\n\n");
            if (r.isEmpty()) sb.append("Ainda não há registros.");
            for (int i = 0; i < r.size(); i++)
                sb.append(i + 1).append("º  ").append(r.get(i).getNome()).append("  -  ").append(r.get(i).getPontos()).append("\n");
            JOptionPane.showMessageDialog(this, sb.toString(), "Ranking", JOptionPane.INFORMATION_MESSAGE);
        } catch (ArquivoJogoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
