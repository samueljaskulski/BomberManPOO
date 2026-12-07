public class PowerUpRaio extends PowerUp {
    public PowerUpRaio(int l, int c) { super(l, c); }
    @Override public void aplicar(Personagem p) { p.aumentarRaio(); }
    @Override public char codigoOculto() { return 'r'; }
    @Override public char codigoVisivel() { return '1'; }
}
