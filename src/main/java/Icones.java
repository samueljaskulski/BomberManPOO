import java.net.URL;
import javax.swing.ImageIcon;

public class Icones {
    public static final ImageIcon CHAO = carregar("chao");
    public static final ImageIcon PAREDE = carregar("parede");
    public static final ImageIcon TIJOLO = carregar("tijolo");
    public static final ImageIcon TIJOLO_R = carregar("tijolo_r");
    public static final ImageIcon TIJOLO_B = carregar("tijolo_b");
    public static final ImageIcon TIJOLO_D = carregar("tijolo_d");
    public static final ImageIcon PAREDE_X = carregar("parede_x");
    public static final ImageIcon TIJOLO_X = carregar("tijolo_x");
    public static final ImageIcon ITEM_RAIO = carregar("item_raio");
    public static final ImageIcon ITEM_BOMBA = carregar("item_bomba");
    public static final ImageIcon PORTA_FECHADA = carregar("porta_fechada");
    public static final ImageIcon PORTA_ABERTA = carregar("porta_aberta");
    public static final ImageIcon BOMBA = carregar("bomba");
    public static final ImageIcon FOGO = carregar("fogo");
    public static final ImageIcon JOGADOR = carregar("jogador");
    public static final ImageIcon JOGADOR_BOMBA = carregar("jogador_bomba");
    public static final ImageIcon INIMIGO_C = carregar("inimigo_c");
    public static final ImageIcon INIMIGO_R = carregar("inimigo_r");
    public static final ImageIcon INIMIGO_S = carregar("inimigo_s");

    private static ImageIcon carregar(String nome) {
        URL url = Icones.class.getResource("/img/" + nome + ".png");
        if (url == null) return new ImageIcon();
        return new ImageIcon(url);
    }

    public static ImageIcon inimigo(char tipo) {
        if (tipo == 'C') return INIMIGO_C;
        if (tipo == 'R') return INIMIGO_R;
        return INIMIGO_S;
    }
}
