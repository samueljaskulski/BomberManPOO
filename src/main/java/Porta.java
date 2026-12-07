public class Porta extends Item {
    public Porta(int l, int c) { super(l, c); }
    @Override public void aplicar(Personagem p) { }
    @Override public char codigoOculto() { return 'D'; }
    @Override public char codigoVisivel() { return 'E'; }
}
