import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Tabuleiro {
    public static final int EM_ANDAMENTO = 0, VENCEU = 1, PERDEU = 2, ENCERRADO = 3;
    private static final int[][] DIRS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private final int n;
    private final String[] inicial;
    private final Random rnd = new Random();
    private Bloco[][] blocos;
    private Item[][] itens;
    private boolean[][] fogo;
    private final List<Inimigo> inimigos = new ArrayList<Inimigo>();
    private final List<Bomba> bombas = new ArrayList<Bomba>();
    private final Personagem jogador;
    private volatile int estado = EM_ANDAMENTO;
    private volatile boolean pausado = false, debug = false;
    private int dicas;
    private OuvinteJogo ouvinte;

    public Tabuleiro(String[] linhas, Personagem jogador, int dicas) {
        this.inicial = linhas;
        this.n = linhas.length;
        this.jogador = jogador;
        this.dicas = dicas;
        carregar();
    }

    private void carregar() {
        blocos = new Bloco[n][n];
        itens = new Item[n][n];
        fogo = new boolean[n][n];
        inimigos.clear();
        bombas.clear();
        for (int l = 0; l < n; l++) {
            for (int c = 0; c < n; c++) {
                switch (inicial[l].charAt(c)) {
                    case '#': blocos[l][c] = new BlocoIndestrutivel(l, c); break;
                    case '*': blocos[l][c] = new BlocoDestrutivel(l, c, null); break;
                    case 'r': blocos[l][c] = new BlocoDestrutivel(l, c, new PowerUpRaio(l, c)); break;
                    case 'b': blocos[l][c] = new BlocoDestrutivel(l, c, new PowerUpBomba(l, c)); break;
                    case 'D': blocos[l][c] = new BlocoDestrutivel(l, c, new Porta(l, c)); break;
                    case '1': itens[l][c] = new PowerUpRaio(l, c); break;
                    case '2': itens[l][c] = new PowerUpBomba(l, c); break;
                    case 'E': itens[l][c] = new Porta(l, c); break;
                    case 'T': blocos[l][c] = new Armadilha(l, c, true); break;
                    case 't': blocos[l][c] = new Armadilha(l, c, false); break;
                    case 'P': jogador.setPosicao(l, c); break;
                    case 'C': inimigos.add(new InimigoComum(l, c, this)); break;
                    case 'R': inimigos.add(new InimigoRastreador(l, c, this)); break;
                    case 'S': inimigos.add(new InimigoSabotador(l, c, this)); break;
                    default: break;
                }
            }
        }
    }

    public synchronized void iniciar() {
        for (Inimigo e : inimigos) {
            Thread t = new Thread(e);
            t.setDaemon(true);
            t.start();
        }
    }

    public int getTamanho() { return n; }
    public Bloco getBloco(int l, int c) { return blocos[l][c]; }
    public Item getItem(int l, int c) { return itens[l][c]; }
    public boolean isFogo(int l, int c) { return fogo[l][c]; }

    public synchronized List<Inimigo> getInimigos() { return new ArrayList<Inimigo>(inimigos); }
    public synchronized List<Bomba> getBombas() { return new ArrayList<Bomba>(bombas); }
    public Personagem getJogador() { return jogador; }
    public int getDicas() { return dicas; }
    public int getEstado() { return estado; }
    public boolean terminou() { return estado != EM_ANDAMENTO; }
    public boolean isPausado() { return pausado; }
    public void setPausado(boolean p) { pausado = p; notificar(); }
    public boolean isDebug() { return debug; }
    public void alternarDebug() { debug = !debug; notificar(); }
    public void setOuvinte(OuvinteJogo o) { ouvinte = o; }

    private boolean dentro(int l, int c) { return l >= 0 && c >= 0 && l < n && c < n; }

    private Bomba bombaEm(int l, int c) {
        for (Bomba b : bombas) {
            if (b.getLinha() == l && b.getColuna() == c) return b;
        }
        return null;
    }

    public synchronized boolean caminhoLivre(int l1, int c1, int l2, int c2) {
        int dl = Integer.signum(l2 - l1), dc = Integer.signum(c2 - c1);
        int l = l1 + dl, c = c1 + dc;
        while (l != l2 || c != c2) {
            if (blocos[l][c] != null || bombaEm(l, c) != null) return false;
            l += dl;
            c += dc;
        }
        return true;
    }

    public synchronized void moverJogador(int dl, int dc) throws MovimentoInvalidoException {
        if (estado != EM_ANDAMENTO || isPausado()) return;
        int nl = jogador.getLinha() + dl, nc = jogador.getColuna() + dc;
        if (!dentro(nl, nc)) throw new MovimentoInvalidoException("Movimento inválido: fora do mapa.");
        Bloco b = blocos[nl][nc];
        if (b instanceof Armadilha) {
            ((Armadilha) b).sofrerExplosao(this);
            return;
        }
        if (b != null) throw new MovimentoInvalidoException("Movimento inválido: há um bloco no caminho.");
        if (bombaEm(nl, nc) != null) throw new MovimentoInvalidoException("Movimento inválido: há uma bomba no caminho.");
        Item it = itens[nl][nc];
        if (it instanceof Porta && !inimigos.isEmpty()) {
            throw new MovimentoInvalidoException("A porta está obstruída: elimine todos os inimigos.");
        }
        jogador.setPosicao(nl, nc);
        if (it instanceof Porta) {
            vencer();
            return;
        }
        if (it != null) {
            it.aplicar(jogador);
            itens[nl][nc] = null;
            jogador.addPontos(50);
        }
        if (fogo[nl][nc]) {
            perderVida();
            return;
        }
        for (Inimigo e : inimigos) {
            if (e.getLinha() == nl && e.getColuna() == nc) {
                perderVida();
                return;
            }
        }
        notificar();
    }

    public synchronized void plantarBomba() throws LimiteDeBombasAtingidoException, MovimentoInvalidoException {
        if (estado != EM_ANDAMENTO || isPausado()) return;
        if (bombas.size() >= jogador.getMaxBombas()) {
            throw new LimiteDeBombasAtingidoException(jogador.getMaxBombas());
        }
        if (bombaEm(jogador.getLinha(), jogador.getColuna()) != null) {
            throw new MovimentoInvalidoException("Já existe uma bomba nesta posição.");
        }
        Bomba b = new Bomba(jogador.getLinha(), jogador.getColuna(), jogador.getRaio(), this);
        bombas.add(b);
        Thread t = new Thread(b);
        t.setDaemon(true);
        t.start();
        notificar();
    }

    public synchronized String dica(int l, int c) {
        if (dicas <= 0) return "Você não tem mais dicas.";
        if (!dentro(l, c)) return "Posição inválida (use 0 a " + (n - 1) + ").";
        dicas--;
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                int a = l + i, b = c + j;
                if (dentro(a, b) && blocos[a][b] instanceof BlocoDestrutivel
                        && ((BlocoDestrutivel) blocos[a][b]).getOculto() instanceof PowerUp) {
                    return "Há um power-up escondido nas proximidades!";
                }
            }
        }
        return "Nenhum power-up escondido nas proximidades.";
    }

    private boolean livreParaInimigo(int l, int c) {
        return dentro(l, c) && blocos[l][c] == null && itens[l][c] == null && bombaEm(l, c) == null;
    }

    public synchronized boolean moverInimigo(Inimigo e, int dl, int dc) {
        if (estado != EM_ANDAMENTO || !e.isVivo()) return false;
        int nl = e.getLinha() + dl, nc = e.getColuna() + dc;
        if (!livreParaInimigo(nl, nc)) return false;
        e.setPosicao(nl, nc);
        if (fogo[nl][nc]) {
            matarInimigo(e);
        } else if (jogador.getLinha() == nl && jogador.getColuna() == nc) {
            perderVida();
            return true;
        }
        notificar();
        return true;
    }

    public synchronized boolean sabotar(Inimigo s) {
        if (estado != EM_ANDAMENTO) return false;
        for (int[] d : DIRS) {
            int l = s.getLinha() + d[0], c = s.getColuna() + d[1];
            Bomba b = bombaEm(l, c);
            if (b != null && b.naMetadeInicial() && !(jogador.getLinha() == l && jogador.getColuna() == c)) {
                b.desarmar();
                bombas.remove(b);
                blocos[l][c] = new Armadilha(l, c, rnd.nextBoolean());
                notificar();
                return true;
            }
        }
        return false;
    }

    public synchronized void matarInimigo(Inimigo e) {
        e.parar();
        if (inimigos.remove(e)) jogador.addPontos(100);
    }

    public synchronized void detonar(Bomba b) {
        if (estado != EM_ANDAMENTO || !bombas.remove(b)) return;
        explodir(b.getLinha(), b.getColuna(), b.getRaio());
    }

    public synchronized void detonarArmadilha(Armadilha a) {
        blocos[a.getLinha()][a.getColuna()] = null;
        explodir(a.getLinha(), a.getColuna(), Math.max(1, jogador.getRaio()));
    }

    public void destruirBloco(BlocoDestrutivel b) {
        blocos[b.getLinha()][b.getColuna()] = null;
        jogador.addPontos(10);
        if (b.getOculto() != null) itens[b.getLinha()][b.getColuna()] = b.getOculto();
    }

    private void explodir(int l0, int c0, int raio) {
        List<int[]> cel = new ArrayList<int[]>();
        List<int[]> fila = new ArrayList<int[]>();
        fila.add(new int[]{l0, c0, raio});
        while (!fila.isEmpty()) {
            int[] o = fila.remove(0);
            cel.add(new int[]{o[0], o[1]});
            for (int[] d : DIRS) {
                for (int i = 1; i <= o[2]; i++) {
                    int l = o[0] + d[0] * i, c = o[1] + d[1] * i;
                    if (!dentro(l, c)) break;
                    Bloco bl = blocos[l][c];
                    if (bl instanceof BlocoIndestrutivel) break;
                    cel.add(new int[]{l, c});
                    if (bl instanceof Armadilha) {
                        blocos[l][c] = null;
                        fila.add(new int[]{l, c, Math.max(1, jogador.getRaio())});
                        break;
                    }
                    if (bl instanceof IDestrutivel) {
                        ((IDestrutivel) bl).sofrerExplosao(this);
                        break;
                    }
                }
            }
        }
        aplicarFogo(cel);
    }

    private void aplicarFogo(List<int[]> cel) {
        boolean atingido = false;
        for (int[] p : cel) {
            fogo[p[0]][p[1]] = true;
            for (Inimigo e : new ArrayList<Inimigo>(inimigos)) {
                if (e.getLinha() == p[0] && e.getColuna() == p[1]) e.sofrerExplosao(this);
            }
            for (Bomba b : new ArrayList<Bomba>(bombas)) {
                if (b.getLinha() == p[0] && b.getColuna() == p[1]) b.forcarDetonacao();
            }
            if (jogador.getLinha() == p[0] && jogador.getColuna() == p[1]) atingido = true;
        }
        Thread t = new Thread(new ApagadorDeFogo(this, cel));
        t.setDaemon(true);
        t.start();
        if (atingido) {
            jogador.sofrerExplosao(this);
        } else {
            notificar();
        }
    }

    public synchronized void apagarFogo(List<int[]> cel) {
        for (int[] p : cel) {
            if (dentro(p[0], p[1])) fogo[p[0]][p[1]] = false;
        }
        notificar();
    }

    public synchronized void perderVida() {
        if (estado != EM_ANDAMENTO) return;
        jogador.perderVida();
        pararEntidades();
        if (jogador.getVidas() <= 0) {
            estado = PERDEU;
            if (ouvinte != null) ouvinte.fimDeJogo(false);
        } else {
            carregar();
            iniciar();
            notificar();
            if (ouvinte != null) ouvinte.vidaPerdida(jogador.getVidas());
        }
    }

    private void vencer() {
        jogador.addPontos(1000);
        estado = VENCEU;
        pararEntidades();
        if (ouvinte != null) ouvinte.fimDeJogo(true);
    }

    private void pararEntidades() {
        for (Inimigo e : inimigos) e.parar();
        for (Bomba b : bombas) b.desarmar();
    }

    public synchronized void encerrar() {
        if (estado == EM_ANDAMENTO) estado = ENCERRADO;
        pararEntidades();
    }

    private void notificar() {
        if (ouvinte != null) ouvinte.atualizado();
    }

    public synchronized Partida instantaneo(String nome, int nivel) {
        char[][] g = new char[n][n];
        for (int l = 0; l < n; l++) {
            for (int c = 0; c < n; c++) {
                char ch = '.';
                Bloco b = blocos[l][c];
                if (b instanceof BlocoIndestrutivel) ch = '#';
                else if (b instanceof BlocoDestrutivel) {
                    Item o = ((BlocoDestrutivel) b).getOculto();
                    ch = (o == null) ? '*' : o.codigoOculto();
                } else if (b instanceof Armadilha) {
                    ch = ((Armadilha) b).pareceParede() ? 'T' : 't';
                } else if (itens[l][c] != null) {
                    ch = itens[l][c].codigoVisivel();
                }
                g[l][c] = ch;
            }
        }
        for (Inimigo e : inimigos) g[e.getLinha()][e.getColuna()] = e.getTipo();
        g[jogador.getLinha()][jogador.getColuna()] = 'P';
        String[] linhas = new String[n];
        for (int l = 0; l < n; l++) linhas[l] = new String(g[l]);
        Partida p = new Partida(nome, nivel, linhas);
        p.definirEstado(jogador.getVidas(), jogador.getMaxBombas(), jogador.getRaio(), jogador.getPontos(), dicas);
        return p;
    }
}