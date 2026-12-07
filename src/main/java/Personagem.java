public class Personagem extends Entidade implements IDestrutivel {
    private int vidas, maxBombas, raio, pontos;

    public Personagem(int vidas, int maxBombas, int raio, int pontos) {
        super(0, 0);
        this.vidas = vidas; this.maxBombas = maxBombas; this.raio = raio; this.pontos = pontos;
    }
    public int getVidas() { return vidas; }
    public int getMaxBombas() { return maxBombas; }
    public int getRaio() { return raio; }
    public int getPontos() { return pontos; }
    public void perderVida() { vidas--; }
    public void aumentarRaio() { raio++; }
    public void aumentarBombas() { maxBombas++; }
    public void addPontos(int p) { pontos += p; }
    @Override public void sofrerExplosao(Tabuleiro t) { t.perderVida(); }
}
