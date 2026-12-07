import java.util.List;

public class ApagadorDeFogo implements Runnable {
    private final Tabuleiro tab;
    private final List<int[]> celulas;
    public ApagadorDeFogo(Tabuleiro tab, List<int[]> celulas) { this.tab = tab; this.celulas = celulas; }
    @Override public void run() {
        try { Thread.sleep(600); } catch (InterruptedException e) { return; }
        tab.apagarFogo(celulas);
    }
}
