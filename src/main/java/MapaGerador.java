import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MapaGerador {
    private static final int N = 21;
    private static final int[][] INIMIGOS = {{4, 2, 0}, {5, 3, 2}, {6, 4, 4}};

    public static File gerar(int nivel) throws ArquivoJogoException {
        Random r = new Random();
        char[][] g = new char[N][N];
        for (int l = 0; l < N; l++)
            for (int c = 0; c < N; c++) {
                boolean fixo = l == 0 || c == 0 || l == N - 1 || c == N - 1 || (l % 2 == 0 && c % 2 == 0);
                g[l][c] = fixo ? '#' : (r.nextInt(100) < 40 ? '*' : '.');
            }
        g[1][1] = 'P'; g[1][2] = '.'; g[2][1] = '.';
        char[] tipos = {'C', 'R', 'S'};
        for (int t = 0; t < 3; t++) colocar(g, r, '.', tipos[t], INIMIGOS[nivel][t], true);
        colocar(g, r, '*', 'D', 1, false);
        colocar(g, r, '*', 'r', 4, false);
        colocar(g, r, '*', 'b', 4, false);

        File dir = new File("mapas");
        dir.mkdirs();
        File f = new File(dir, "mapa_" + Partida.NIVEIS[nivel].toLowerCase().replace("á", "a").replace("é", "e").replace("í", "i") + ".txt");
        List<String> linhas = new ArrayList<String>();
        for (int l = 0; l < N; l++) linhas.add(new String(g[l]));
        try {
            Arquivos.gravarLinhas(f, linhas);
        } catch (IOException e) {
            throw new ArquivoJogoException("Não foi possível gravar o mapa: " + e.getMessage());
        }
        return f;
    }

    private static void colocar(char[][] g, Random r, char de, char para, int qtd, boolean longe) {
        int feitos = 0, tentativas = 0;
        while (feitos < qtd && tentativas++ < 10000) {
            int l = r.nextInt(N), c = r.nextInt(N);
            if (g[l][c] != de) continue;
            if (longe && Math.abs(l - 1) + Math.abs(c - 1) < 6) continue;
            g[l][c] = para; feitos++;
        }
    }
}
