public class InimigoComum extends Inimigo {
    public InimigoComum(int l, int c, Tabuleiro t) { super(l, c, t, 700, 'C'); }
    @Override protected void agir() { moverAleatorio(); }
}
