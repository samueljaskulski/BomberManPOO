import java.util.Random;

public abstract class Inimigo extends Entidade implements Runnable, IDestrutivel {
    protected static final Random rnd = new Random();
    protected final Tabuleiro tab;
    protected final int atraso;
    private final char tipo;
    private volatile boolean vivo = true;

    public Inimigo(int l, int c, Tabuleiro tab, int atraso, char tipo) {
        super(l, c); this.tab = tab; this.atraso = atraso; this.tipo = tipo;
    }
    public char getTipo() { return tipo; }
    public boolean isVivo() { return vivo; }
    public void parar() { vivo = false; }
    protected abstract void agir();

    @Override public void run() {
        while (vivo && !tab.terminou()) {
            try { Thread.sleep(atraso); } catch (InterruptedException e) { return; }
            if (!tab.isPausado() && vivo) agir();
        }
    }
    protected boolean moverAleatorio() {
        int[][] d = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        int ini = rnd.nextInt(4);
        for (int k = 0; k < 4; k++) {
            int[] x = d[(ini + k) % 4];
            if (tab.moverInimigo(this, x[0], x[1])) return true;
        }
        return false;
    }
    @Override public void sofrerExplosao(Tabuleiro t) { t.matarInimigo(this); }
}
