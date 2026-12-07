public class Partida {
    public static final String[] NIVEIS = {"Fácil", "Médio", "Difícil"};
    private final String nome;
    private final int nivel;
    private final String[] mapa;
    private int vidas = 3, maxBombas = 1, raio = 1, pontos = 0, dicas = 3;
    private int vidasIniciais = 3, maxBombasIniciais = 1, raioInicial = 1, pontosIniciais = 0, dicasIniciais = 3;

    public Partida(String nome, int nivel, String[] mapa) {
        this.nome = nome;
        this.nivel = nivel;
        this.mapa = mapa;
    }

    public void definirEstado(int vidas, int maxBombas, int raio, int pontos, int dicas) {
        this.vidas = vidas;
        this.maxBombas = maxBombas;
        this.raio = raio;
        this.pontos = pontos;
        this.dicas = dicas;
        this.vidasIniciais = vidas;
        this.maxBombasIniciais = maxBombas;
        this.raioInicial = raio;
        this.pontosIniciais = pontos;
        this.dicasIniciais = dicas;
    }

    public Partida reiniciada() {
        Partida p = new Partida(nome, nivel, mapa);
        p.definirEstado(vidasIniciais, maxBombasIniciais, raioInicial, pontosIniciais, dicasIniciais);
        return p;
    }

    public String getNome() { return nome; }
    public int getNivel() { return nivel; }
    public String[] getMapa() { return mapa; }
    public int getVidas() { return vidas; }
    public int getMaxBombas() { return maxBombas; }
    public int getRaio() { return raio; }
    public int getPontos() { return pontos; }
    public int getDicas() { return dicas; }
}