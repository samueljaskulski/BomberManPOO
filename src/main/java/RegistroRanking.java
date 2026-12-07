public class RegistroRanking implements Comparable<RegistroRanking> {
    private final String nome;
    private final int pontos;
    public RegistroRanking(String nome, int pontos) { this.nome = nome; this.pontos = pontos; }
    public String getNome() { return nome; }
    public int getPontos() { return pontos; }
    @Override public int compareTo(RegistroRanking o) { return Integer.compare(o.pontos, pontos); }
}
