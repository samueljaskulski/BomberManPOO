import java.awt.*;
import java.awt.event.*;
import java.io.File;
import javax.swing.*;

public class JanelaNovoJogo extends JDialog implements ActionListener {
    private final JTextField txtNome = new JTextField(15);
    private final JComboBox<String> cmbNivel = new JComboBox<String>(Partida.NIVEIS);
    private final JButton btnIniciar = new JButton("Iniciar"),
            btnCarregar = new JButton("Carregar jogo salvo"),
            btnCancelar = new JButton("Cancelar");
    private Partida partida;

    public JanelaNovoJogo(JFrame dono) {
        super(dono, "Novo Jogo", true);
        setLayout(new GridLayout(0, 1, 6, 6));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        add(new JLabel("Nome do jogador (para o ranking):"));
        add(txtNome);
        add(new JLabel("Dificuldade (Fácil não tem o Sabotador):"));
        add(cmbNivel);
        add(btnIniciar);
        add(btnCarregar);
        add(btnCancelar);
        btnIniciar.addActionListener(this);
        btnCarregar.addActionListener(this);
        btnCancelar.addActionListener(this);
        pack();
        setLocationRelativeTo(dono);
    }

    public Partida getPartida() { return partida; }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == btnIniciar) {
                String nome = txtNome.getText().trim();
                if (nome.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Digite seu nome.");
                    return;
                }
                int nivel = cmbNivel.getSelectedIndex();
                File f = MapaGerador.gerar(nivel);
                partida = new Partida(nome, nivel, Arquivos.lerMapa(f));
                dispose();
            } else if (e.getSource() == btnCarregar) {
                Partida carregada = Arquivos.carregarJogo(this);
                if (carregada != null) {
                    partida = carregada;
                    dispose();
                }
            } else {
                dispose();
            }
        } catch (ArquivoJogoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}