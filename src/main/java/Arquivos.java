import java.awt.Component;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;

public class Arquivos {
    public static List<String> lerLinhas(File f) throws IOException {
        List<String> linhas = new ArrayList<String>();
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(f));
            String s;
            while ((s = br.readLine()) != null) {
                if (!s.isEmpty()) linhas.add(s);
            }
        } finally {
            if (br != null) {
                try { br.close(); } catch (IOException e) { }
            }
        }
        return linhas;
    }

    public static void gravarLinhas(File f, List<String> linhas) throws IOException {
        PrintWriter pw = null;
        try {
            pw = new PrintWriter(new FileWriter(f));
            for (String s : linhas) pw.println(s);
        } finally {
            if (pw != null) pw.close();
        }
    }

    public static String[] lerMapa(File f) throws ArquivoJogoException {
        try {
            List<String> linhas = lerLinhas(f);
            if (linhas.isEmpty()) throw new ArquivoJogoException("Arquivo de mapa vazio.");
            int n = linhas.size();
            for (String s : linhas) {
                if (s.length() != n) {
                    throw new ArquivoJogoException("Mapa inválido: a grade deve ser quadrada (" + n + "x" + n + ").");
                }
            }
            return linhas.toArray(new String[n]);
        } catch (IOException e) {
            throw new ArquivoJogoException("Erro ao ler o mapa: " + e.getMessage());
        }
    }

    public static void salvarJogo(Partida p) throws ArquivoJogoException {
        salvarJogo(p, null);
    }

    public static void salvarJogo(Partida p, Component pai) throws ArquivoJogoException {
        JFileChooser fc = new JFileChooser(".");
        String nomeLimpo = p.getNome().trim().replaceAll("\\s+", "_");
        if (nomeLimpo.isEmpty()) nomeLimpo = "jogador";
        fc.setSelectedFile(new File("partida_" + nomeLimpo + ".txt"));
        if (fc.showSaveDialog(pai) != JFileChooser.APPROVE_OPTION) return;

        File destino = fc.getSelectedFile();
        List<String> linhas = new ArrayList<String>();
        linhas.add(p.getNome().trim() + ";" + p.getNivel() + ";" + p.getVidas() + ";"
                + p.getMaxBombas() + ";" + p.getRaio() + ";" + p.getPontos() + ";" + p.getDicas());
        for (String l : p.getMapa()) linhas.add(l);
        try {
            gravarLinhas(destino, linhas);
        } catch (IOException e) {
            throw new ArquivoJogoException("Não foi possível salvar a partida: " + e.getMessage());
        }
    }

    public static Partida carregarJogo() throws ArquivoJogoException {
        return carregarJogo(null);
    }

    public static Partida carregarJogo(Component pai) throws ArquivoJogoException {
        JFileChooser fc = new JFileChooser(".");
        if (fc.showOpenDialog(pai) != JFileChooser.APPROVE_OPTION) return null;
        try {
            List<String> linhas = lerLinhas(fc.getSelectedFile());
            if (linhas.size() < 2) throw new ArquivoJogoException("Arquivo de partida inválido.");
            String[] d = linhas.get(0).split(";");
            if (d.length != 7) throw new ArquivoJogoException("Cabeçalho do arquivo de partida inválido.");
            String[] mapa = new String[linhas.size() - 1];
            int n = mapa.length;
            for (int i = 0; i < n; i++) {
                mapa[i] = linhas.get(i + 1);
                if (mapa[i].length() != n) throw new ArquivoJogoException("Mapa salvo com dimensões inválidas.");
            }
            Partida p = new Partida(d[0].trim(), Integer.parseInt(d[1].trim()), mapa);
            p.definirEstado(
                    Integer.parseInt(d[2].trim()),
                    Integer.parseInt(d[3].trim()),
                    Integer.parseInt(d[4].trim()),
                    Integer.parseInt(d[5].trim()),
                    Integer.parseInt(d[6].trim())
            );
            return p;
        } catch (IOException e) {
            throw new ArquivoJogoException("Erro ao ler o arquivo: " + e.getMessage());
        } catch (NumberFormatException e) {
            throw new ArquivoJogoException("Dados corrompidos no arquivo salvo.");
        }
    }
}