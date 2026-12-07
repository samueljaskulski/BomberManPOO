public class BlocoDestrutivel extends Bloco implements IDestrutivel {
    private Item oculto;
    public BlocoDestrutivel(int l, int c, Item oculto) { super(l, c); this.oculto = oculto; }
    public Item getOculto() { return oculto; }
    @Override public void sofrerExplosao(Tabuleiro t) { t.destruirBloco(this); }
}
