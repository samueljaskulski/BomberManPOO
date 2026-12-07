public class InimigoSabotador extends Inimigo {
    public InimigoSabotador(int l, int c, Tabuleiro t) { super(l, c, t, 500, 'S'); }
    @Override protected void agir() {
        if (tab.sabotar(this)) return;
        moverAleatorio();
    }
}
