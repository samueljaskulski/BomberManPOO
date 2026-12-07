public class Bomba extends Entidade implements Runnable {
    public static final int TEMPO_MS = 3000;
    private final int raio;
    private final Tabuleiro tab;
    private volatile boolean ativa = true;
    private volatile int decorrido = 0;

    public Bomba(int l, int c, int raio, Tabuleiro tab) {
        super(l, c);
        this.raio = raio;
        this.tab = tab;
    }

    public int getRaio() { return raio; }
    public boolean isAtiva() { return ativa; }
    public boolean naMetadeInicial() { return ativa && decorrido < TEMPO_MS / 2; }
    public void desarmar() { ativa = false; }

    public void forcarDetonacao() {
        if (!ativa) return;
        ativa = false;
        tab.detonar(this);
    }

    @Override
    public void run() {
        while (ativa && decorrido < TEMPO_MS && !tab.terminou()) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                return;
            }
            if (!tab.isPausado()) decorrido += 50;
        }
        if (ativa && !tab.terminou()) {
            ativa = false;
            tab.detonar(this);
        }
    }
}