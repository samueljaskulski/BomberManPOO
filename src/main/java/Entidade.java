public abstract class Entidade {
    protected volatile int linha, coluna;
    public Entidade(int linha, int coluna) { this.linha = linha; this.coluna = coluna; }
    public int getLinha() { return linha; }
    public int getColuna() { return coluna; }
    public void setPosicao(int linha, int coluna) { this.linha = linha; this.coluna = coluna; }
}
