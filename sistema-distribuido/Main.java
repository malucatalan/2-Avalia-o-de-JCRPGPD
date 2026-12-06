import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) throws Exception {
        while (true) {
            System.out.println("\n==============================================");
            System.out.println("  2ª AVALIAÇÃO JCRPGPD - MENU PRINCIPAL");
            System.out.println("==============================================");
            System.out.println("1 - Questão 1: Soma dos Quadrados (Local)");
            System.out.println("2 - Questão 2: Contagem de Primos (Local)");
            System.out.println("3 - Comparar os 3 Modos (Benchmark Rápido Local)");
            System.out.println("4 - Modo Rede (2+ PCs): Iniciar Coordenador (Servidor)");
            System.out.println("5 - Modo Rede (2+ PCs): Conectar Trabalhador(es) a outro PC");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");

            String opcao = sc.nextLine().trim();

            switch (opcao) {
                case "1":
                    executarLocal(1);
                    break;
                case "2":
                    executarLocal(2);
                    break;
                case "3":
                    compararModos();
                    break;
                case "4":
                    Coordenador.main(new String[]{});
                    break;
                case "5":
                    conectarTrabalhadoresRede();
                    break;
                case "0":
                    System.out.println("Encerrando.");
                    return;
                default:
                    System.out.println("Opção inválida!");
            }
        }
    }

    private static void executarLocal(int tipoTarefa) throws Exception {
        long n = lerLong("Valor de N [10000000]: ", 10_000_000L);
        long tamanhoBloco = lerLong("Tamanho de cada bloco [500000]: ", 500_000L);
        int qtdTrabalhadores = (int) lerLong("Quantidade de trabalhadores [3]: ", 3L);
        MotorProcessamento.Modo modo = escolherModo();

        rodarSimulacao(tipoTarefa, n, tamanhoBloco, qtdTrabalhadores, modo);
    }

    private static void compararModos() throws Exception {
        System.out.println("\nQual questão deseja comparar?");
        System.out.println("1 - Soma dos Quadrados (Q1)");
        System.out.println("2 - Contagem de Primos (Q2)");
        System.out.print("Opção [1]: ");
        int tipoTarefa = sc.nextLine().trim().equals("2") ? 2 : 1;

        long n = lerLong("Valor de N [10000000]: ", 10_000_000L);
        long tamanhoBloco = lerLong("Tamanho de cada bloco [500000]: ", 500_000L);
        int qtdTrabalhadores = (int) lerLong("Quantidade de trabalhadores [3]: ", 3L);

        MotorProcessamento.Modo[] modos = {
            MotorProcessamento.Modo.CONCORRENTE,
            MotorProcessamento.Modo.PARALELO,
            MotorProcessamento.Modo.PARALELO_AFINIDADE
        };
        Coordenador.Resultado[] resultados = new Coordenador.Resultado[modos.length];

        for (int i = 0; i < modos.length; i++) {
            System.out.println("\n--- Executando modo: " + modos[i] + " ---");
            resultados[i] = rodarSimulacao(tipoTarefa, n, tamanhoBloco, qtdTrabalhadores, modos[i]);
        }

        System.out.println("\n==============================================");
        System.out.println("  RESUMO COMPARATIVO (" + (tipoTarefa == 1 ? "Q1 - Soma" : "Q2 - Primos") + ")");
        System.out.println("  N = " + n + " | Bloco = " + tamanhoBloco + " | Clientes = " + qtdTrabalhadores);
        System.out.println("==============================================");
        for (int i = 0; i < modos.length; i++) {
            System.out.printf("%-22s : %6d ms (Resultado: %s)%n",
                    modos[i], resultados[i].tempoMs, resultados[i].valor);
        }
        System.out.println("==============================================");
    }

    private static Coordenador.Resultado rodarSimulacao(
            int tipoTarefa, long n, long tamanhoBloco, int qtdTrabalhadores, MotorProcessamento.Modo modo)
            throws Exception {

        final Coordenador.Resultado[] res = new Coordenador.Resultado[1];
        final Exception[] erroCoord = new Exception[1];

        Thread coordenador = new Thread(() -> {
            try {
                res[0] = Coordenador.executar(tipoTarefa, n, tamanhoBloco);
            } catch (Exception e) {
                erroCoord[0] = e;
            }
        });
        coordenador.start();

        // Aguarda a porta 5000 abrir
        Thread.sleep(400);

        Thread[] trabalhadores = new Thread[qtdTrabalhadores];
        for (int i = 0; i < qtdTrabalhadores; i++) {
            final String id = String.valueOf(i + 1);
            trabalhadores[i] = new Thread(() -> {
                try {
                    Trabalhador.executar("localhost", id, modo);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            trabalhadores[i].start();
        }

        for (Thread t : trabalhadores) {
            t.join();
        }
        coordenador.join();

        if (erroCoord[0] != null) {
            throw erroCoord[0];
        }
        return res[0];
    }

    private static void conectarTrabalhadoresRede() throws Exception {
        System.out.print("IP do Coordenador [localhost]: ");
        String entradaHost = sc.nextLine().trim();
        final String host = entradaHost.isEmpty() ? "localhost" : entradaHost;

        int qtdTrabalhadores = (int) lerLong("Quantidade de trabalhadores neste PC [1]: ", 1L);
        MotorProcessamento.Modo modo = escolherModo();

        Thread[] trabalhadores = new Thread[qtdTrabalhadores];
        for (int i = 0; i < qtdTrabalhadores; i++) {
            final String id = String.valueOf(i + 1);
            trabalhadores[i] = new Thread(() -> {
                try {
                    Trabalhador.executar(host, id, modo);
                } catch (Exception e) {
                    System.err.println("[Trabalhador " + id + "] Erro: " + e.getMessage());
                }
            });
            trabalhadores[i].start();
        }

        for (Thread t : trabalhadores) {
            t.join();
        }
    }

    private static MotorProcessamento.Modo escolherModo() {
        System.out.println("Escolha o modo de processamento:");
        System.out.println("1 - Concorrente");
        System.out.println("2 - Paralelo (sem afinidade)");
        System.out.println("3 - Paralelo (com afinidade de processador)");
        System.out.print("Opção [2]: ");
        return Trabalhador.parseModo(sc.nextLine().trim());
    }

    private static long lerLong(String prompt, long padrao) {
        System.out.print(prompt);
        String linha = sc.nextLine().trim();
        return linha.isEmpty() ? padrao : Long.parseLong(linha);
    }
}
