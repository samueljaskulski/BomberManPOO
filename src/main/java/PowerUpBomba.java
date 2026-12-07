public class PowerUpBomba extends PowerUp {
    public PowerUpBomba(int l, int c) { super(l, c); }
    @Override public void aplicar(Personagem p) { p.aumentarBombas(); }
    @Override public char codigoOculto() { return 'b'; }
    @Override public char codigoVisivel() { return '2'; }
}
