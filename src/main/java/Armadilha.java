public class Armadilha extends Bloco implements IDestrutivel {
    private boolean pareceParede;
    public Armadilha(int l, int c, boolean pareceParede) { super(l, c); this.pareceParede = pareceParede; }
    public boolean pareceParede() { return pareceParede; }
    @Override public void sofrerExplosao(Tabuleiro t) { t.detonarArmadilha(this); }
}
