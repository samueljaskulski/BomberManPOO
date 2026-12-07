import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Ranking {
    private static final String ARQ = "ranking.txt";

    public static List<RegistroRanking> listar() throws ArquivoJogoException {
        List<RegistroRanking> r = new ArrayList<RegistroRanking>();
        File f = new File(ARQ);
        if (!f.exists()) return r;
        try {
            for (String linha : Arquivos.lerLinhas(f)) {
                String[] p = linha.split(";");
                if (p.length != 2) continue;
                try {
                    r.add(new RegistroRanking(p[0].trim(), Integer.parseInt(p[1].trim())));
                } catch (NumberFormatException e) {
                }
            }
        } catch (IOException e) {
            throw new ArquivoJogoException("Erro ao ler o ranking: " + e.getMessage());
        }
        Collections.sort(r);
        while (r.size() > 10) r.remove(r.size() - 1);
        return r;
    }

    public static void adicionar(String nome, int pontos) throws ArquivoJogoException {
        List<RegistroRanking> r = listar();
        String nomeLimpo = nome == null ? "jogador" : nome.trim().replace(";", " ");
        if (nomeLimpo.isEmpty()) nomeLimpo = "jogador";
        r.add(new RegistroRanking(nomeLimpo, pontos));
        Collections.sort(r);
        List<String> linhas = new ArrayList<String>();
        for (int i = 0; i < r.size() && i < 10; i++) {
            linhas.add(r.get(i).getNome() + ";" + r.get(i).getPontos());
        }
        try {
            Arquivos.gravarLinhas(new File(ARQ), linhas);
        } catch (IOException e) {
            throw new ArquivoJogoException("Erro ao gravar o ranking: " + e.getMessage());
        }
    }
}