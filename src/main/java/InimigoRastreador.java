public class InimigoRastreador extends Inimigo {
    public InimigoRastreador(int l, int c, Tabuleiro t) { super(l, c, t, 350, 'R'); }
    @Override protected void agir() {
        Personagem j = tab.getJogador();
        int dl = 0, dc = 0;
        if (j.getLinha() == linha && tab.caminhoLivre(linha, coluna, j.getLinha(), j.getColuna()))
            dc = Integer.signum(j.getColuna() - coluna);
        else if (j.getColuna() == coluna && tab.caminhoLivre(linha, coluna, j.getLinha(), j.getColuna()))
            dl = Integer.signum(j.getLinha() - linha);
        if ((dl != 0 || dc != 0) && tab.moverInimigo(this, dl, dc)) return;
        moverAleatorio();
    }
}
