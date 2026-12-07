import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public class PainelTabuleiro extends JPanel {
    private static final Color COR_FUNDO = new Color(30, 30, 45);
    private static final Color COR_CHAO = new Color(45, 130, 55);
    private static final int TAM_PADRAO = 28;
    private final Tabuleiro tab;

    public PainelTabuleiro(Tabuleiro tab) {
        this.tab = tab;
        int n = tab.getTamanho();
        setBackground(COR_FUNDO);
        setPreferredSize(new Dimension(n * TAM_PADRAO, n * TAM_PADRAO));
    }

    public void atualizar() {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int n = tab.getTamanho();
        if (n <= 0) return;

        int tam = Math.max(12, Math.min(getWidth(), getHeight()) / n);
        int larguraTotal = tam * n;
        int alturaTotal = tam * n;
        int offsetX = (getWidth() - larguraTotal) / 2;
        int offsetY = (getHeight() - alturaTotal) / 2;

        g.setColor(COR_CHAO);
        g.fillRect(offsetX, offsetY, larguraTotal, alturaTotal);

        List<Inimigo> inimigos = tab.getInimigos();
        List<Bomba> bombas = tab.getBombas();

        for (int l = 0; l < n; l++) {
            for (int c = 0; c < n; c++) {
                ImageIcon icone = escolherIcone(l, c, inimigos, bombas);
                if (icone != null) {
                    Image img = icone.getImage();
                    int x = offsetX + c * tam;
                    int y = offsetY + l * tam;
                    g.drawImage(img, x, y, tam, tam, this);
                }
            }
        }
    }

    private ImageIcon escolherIcone(int l, int c, List<Inimigo> inimigos, List<Bomba> bombas) {
        boolean temBomba = false;
        for (Bomba b : bombas) {
            if (b.getLinha() == l && b.getColuna() == c) temBomba = true;
        }
        Personagem p = tab.getJogador();
        if (p.getLinha() == l && p.getColuna() == c) return temBomba ? Icones.JOGADOR_BOMBA : Icones.JOGADOR;
        for (Inimigo e : inimigos) {
            if (e.getLinha() == l && e.getColuna() == c) return Icones.inimigo(e.getTipo());
        }
        if (temBomba) return Icones.BOMBA;
        if (tab.isFogo(l, c)) return Icones.FOGO;
        Bloco b = tab.getBloco(l, c);
        if (b != null) return iconeBloco(b);
        Item it = tab.getItem(l, c);
        if (it != null) return iconeItem(it, inimigos.isEmpty());
        return Icones.CHAO;
    }

    private ImageIcon iconeBloco(Bloco b) {
        boolean parede = b instanceof BlocoIndestrutivel || (b instanceof Armadilha && ((Armadilha) b).pareceParede());
        if (tab.isDebug()) {
            if (b instanceof Armadilha) return parede ? Icones.PAREDE_X : Icones.TIJOLO_X;
            if (b instanceof BlocoDestrutivel) {
                Item o = ((BlocoDestrutivel) b).getOculto();
                if (o instanceof PowerUpRaio) return Icones.TIJOLO_R;
                if (o instanceof PowerUpBomba) return Icones.TIJOLO_B;
                if (o instanceof Porta) return Icones.TIJOLO_D;
            }
        }
        return parede ? Icones.PAREDE : Icones.TIJOLO;
    }

    private ImageIcon iconeItem(Item it, boolean portaAberta) {
        if (it instanceof PowerUpRaio) return Icones.ITEM_RAIO;
        if (it instanceof PowerUpBomba) return Icones.ITEM_BOMBA;
        return portaAberta ? Icones.PORTA_ABERTA : Icones.PORTA_FECHADA;
    }
}