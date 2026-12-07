import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class BenchmarkStore {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static File getPastaBenchmarks() {
        File pastaRaiz = new File("benchmarks");
        if (!pastaRaiz.exists()) {
            File pastaPai = new File("../benchmarks");
            if (pastaPai.exists()) {
                pastaRaiz = pastaPai;
            } else {
                pastaRaiz.mkdirs();
            }
        }
        return pastaRaiz;
    }

    public static File getArquivoCsv() {
        return new File(getPastaBenchmarks(), "resultados.csv");
    }

    public static File getArquivoCsvRede() {
        return new File(getPastaBenchmarks(), "resultados_rede.csv");
    }

    public static void salvar(String questao, String modo, int clientes, long n, long bloco, long tempoMs, String resultado) {
        salvarEm(getArquivoCsv(), questao, modo, clientes, n, bloco, tempoMs, resultado);
    }

    public static void salvarRede(String questao, String modo, int clientes, long n, long bloco, long tempoMs, String resultado) {
        salvarEm(getArquivoCsvRede(), questao, modo, clientes, n, bloco, tempoMs, resultado);
    }

    private static void salvarEm(File csv, String questao, String modo, int clientes, long n, long bloco, long tempoMs, String resultado) {
        boolean novoArquivo = !csv.exists() || csv.length() == 0;

        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(csv, true), StandardCharsets.UTF_8))) {
            if (novoArquivo) {
                pw.println("data_hora,questao,modo,clientes,n,tamanho_bloco,tempo_ms,resultado");
            }
            String agora = LocalDateTime.now().format(FMT);
            pw.printf("%s,%s,%s,%d,%d,%d,%d,%s%n",
                    agora, questao, modo, clientes, n, bloco, tempoMs, resultado);
            System.out.println("-> Resultado salvo em: " + csv.getPath());
        } catch (IOException e) {
            System.err.println("Erro ao salvar benchmark: " + e.getMessage());
        }
    }

    public static void mostrarComparacaoGeral() {
        File csvLocal = getArquivoCsv();
        File csvRede = getArquivoCsvRede();

        boolean temLocal = csvLocal.exists() && csvLocal.length() > 0;
        boolean temRede = csvRede.exists() && csvRede.length() > 0;

        if (!temLocal && !temRede) {
            System.out.println("\nNenhum benchmark encontrado em " + getPastaBenchmarks().getPath());
            System.out.println("Execute os testes pelas opções 1, 2 ou 4 primeiro.");
            return;
        }

        if (temLocal) {
            mostrarTabela(csvLocal, "MODO LOCAL (1 PC)");
        }
        if (temRede) {
            mostrarTabela(csvRede, "MODO REDE (2+ PCs)");
        }
    }

    private static void mostrarTabela(File csv, String titulo) {
        Map<String, Long> tempos = new LinkedHashMap<>();
        Map<String, String> configs = new LinkedHashMap<>();
        int totalRegistros = 0;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(csv), StandardCharsets.UTF_8))) {
            String linha = br.readLine();
            while ((linha = br.readLine()) != null) {
                if (linha.trim().isEmpty()) continue;
                String[] p = linha.split(",");
                if (p.length < 7) continue;
                totalRegistros++;
                String questao = p[1].trim();
                String modo = p[2].trim();
                String clientes = p[3].trim();
                String n = p[4].trim();
                String bloco = p[5].trim();
                long tempoMs = Long.parseLong(p[6].trim());

                String chave = questao + "|" + modo + "|" + clientes;
                tempos.put(chave, tempoMs);
                configs.put(questao, "N=" + n + ", bloco=" + bloco);
            }
        } catch (Exception e) {
            System.err.println("Erro ao ler benchmarks (" + csv.getName() + "): " + e.getMessage());
            return;
        }

        String[] questoes = {"Q1_SOMA", "Q2_PRIMOS"};
        String[] nomesQuestoes = {"Q1 - Soma dos Quadrados", "Q2 - Contagem de Primos"};
        String[] modos = {"CONCORRENTE", "PARALELO", "PARALELO_AFINIDADE"};
        String[] nomesModos = {"Concorrente", "Paralelo (sem afin.)", "Paralelo (com afin.)"};
        int[] qtdsClientes = {1, 2, 3, 4};

        System.out.println("\n=========================================================================");
        System.out.println("  COMPARAÇÃO DE DESEMPENHO — " + titulo);
        System.out.println("  Fonte: " + csv.getPath() + " | Registros: " + totalRegistros + " (último de cada)");
        System.out.println("=========================================================================");

        int feitos = 0;
        int totalEsperado = questoes.length * modos.length * qtdsClientes.length;

        for (int q = 0; q < questoes.length; q++) {
            String cfg = configs.getOrDefault(questoes[q], "sem testes ainda");
            System.out.println("\n" + nomesQuestoes[q] + " (" + cfg + ")");
            System.out.println("-------------------------------------------------------------------------");
            System.out.printf("%-24s | %10s | %10s | %10s | %10s%n",
                    "Modo de Execução", "1 Cliente", "2 Clientes", "3 Clientes", "4 Clientes");
            System.out.println("-------------------------------------------------------------------------");

            for (int m = 0; m < modos.length; m++) {
                String[] cols = new String[qtdsClientes.length];
                for (int c = 0; c < qtdsClientes.length; c++) {
                    String chave = questoes[q] + "|" + modos[m] + "|" + qtdsClientes[c];
                    Long t = tempos.get(chave);
                    if (t != null) {
                        cols[c] = t + " ms";
                        feitos++;
                    } else {
                        cols[c] = "-";
                    }
                }
                System.out.printf("%-24s | %10s | %10s | %10s | %10s%n",
                        nomesModos[m], cols[0], cols[1], cols[2], cols[3]);
            }
        }

        System.out.println("-------------------------------------------------------------------------");
        System.out.println("Progresso da matriz padrão (24 testes): " + feitos + "/" + totalEsperado + " concluídos.");
        System.out.println("=========================================================================");
    }
}
