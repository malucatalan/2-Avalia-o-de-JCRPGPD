import java.io.*;
import java.math.BigInteger;
import java.net.*;
import java.util.Enumeration;
import java.util.Scanner;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Coordenador {
    public static final int PORTA = 5000;

    private static final BlockingQueue<long[]> fila = new LinkedBlockingQueue<>();
    private static final AtomicInteger blocosRestantes = new AtomicInteger(0);
    private static BigInteger resultadoFinal = BigInteger.ZERO;
    private static long tempoInicio = 0;

    public static class Resultado {
        public final BigInteger valor;
        public final long tempoMs;
        public final int clientesConectados;

        public Resultado(BigInteger valor, long tempoMs, int clientesConectados) {
            this.valor = valor;
            this.tempoMs = tempoMs;
            this.clientesConectados = clientesConectados;
        }
    }

    public static void main(String[] args) throws Exception {
        int tipoTarefa;
        long n;
        long tamanhoBloco;

        if (args.length >= 3) {
            tipoTarefa = Integer.parseInt(args[0]);
            n = Long.parseLong(args[1]);
            tamanhoBloco = Long.parseLong(args[2]);
        } else {
            Scanner sc = new Scanner(System.in);

            System.out.println("=== COORDENADOR ===");
            System.out.println("Escolha a tarefa:");
            System.out.println("1 - Soma dos Quadrados (Questão 1)");
            System.out.println("2 - Contagem de Primos (Questão 2)");
            System.out.print("Opção [1]: ");
            String op = sc.nextLine().trim();
            tipoTarefa = op.equals("2") ? 2 : 1;

            System.out.print("Valor de N [10000000]: ");
            String nStr = sc.nextLine().trim();
            n = nStr.isEmpty() ? 10_000_000L : Long.parseLong(nStr);

            System.out.print("Tamanho de cada bloco [500000]: ");
            String blocoStr = sc.nextLine().trim();
            tamanhoBloco = blocoStr.isEmpty() ? 500_000L : Long.parseLong(blocoStr);
        }

        executar(tipoTarefa, n, tamanhoBloco);
    }

    public static Resultado executar(int tipoTarefa, long n, long tamanhoBloco) throws Exception {
        // Reseta estado para permitir múltiplas execuções no mesmo processo (via Main)
        fila.clear();
        blocosRestantes.set(0);
        resultadoFinal = BigInteger.ZERO;
        tempoInicio = 0;

        // Divide [1, N] em blocos
        for (long i = 1; i <= n; i += tamanhoBloco) {
            long fim = Math.min(i + tamanhoBloco - 1, n);
            fila.add(new long[]{i, fim});
            blocosRestantes.incrementAndGet();
        }

        int totalBlocos = blocosRestantes.get();
        CountDownLatch fimTrabalho = new CountDownLatch(totalBlocos);
        ExecutorService poolClientes = Executors.newCachedThreadPool();
        final long[] tempoTotalMs = {0};
        final AtomicInteger clientesConectados = new AtomicInteger(0);

        try (ServerSocket servidor = new ServerSocket(PORTA)) {
            System.out.println("\nTarefa: " + (tipoTarefa == 1 ? "Soma dos Quadrados" : "Contagem de Primos"));
            System.out.println("N = " + n + " | Blocos = " + totalBlocos);
            mostrarEnderecosRede();
            System.out.println("Aguardando trabalhadores na porta " + PORTA + "...");

            Thread monitor = new Thread(() -> {
                try {
                    fimTrabalho.await();
                    tempoTotalMs[0] = (System.nanoTime() - tempoInicio) / 1_000_000;
                    System.out.println("\n=== CONCLUÍDO ===");
                    System.out.println("Resultado final: " + resultadoFinal);
                    System.out.println("Tempo total: " + tempoTotalMs[0] + " ms");
                    servidor.close();
                } catch (Exception ignored) {}
            });
            monitor.start();

            while (!servidor.isClosed()) {
                try {
                    Socket socket = servidor.accept();
                    clientesConectados.incrementAndGet();
                    System.out.println("Trabalhador conectado: " + socket.getInetAddress().getHostAddress());
                    iniciarCronometroSeNecessario();
                    poolClientes.submit(() -> atenderTrabalhador(socket, tipoTarefa, fimTrabalho));
                } catch (SocketException e) {
                    break;
                }
            }
            monitor.join();
        }
        poolClientes.shutdown();
        poolClientes.awaitTermination(5, TimeUnit.SECONDS);

        return new Resultado(resultadoFinal, tempoTotalMs[0], clientesConectados.get());
    }

    private static void mostrarEnderecosRede() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback()) continue;
                Enumeration<InetAddress> addrs = ni.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (addr instanceof Inet4Address) {
                        System.out.println("IP deste Coordenador na rede (" + ni.getDisplayName() + "): " + addr.getHostAddress());
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    private static synchronized void iniciarCronometroSeNecessario() {
        if (tempoInicio == 0) {
            tempoInicio = System.nanoTime();
        }
    }

    private static synchronized void acumular(BigInteger parcial) {
        resultadoFinal = resultadoFinal.add(parcial);
    }

    private static void atenderTrabalhador(Socket socket, int tipoTarefa, CountDownLatch fimTrabalho) {
        try (socket;
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            while (blocosRestantes.get() > 0) {
                long[] bloco = fila.poll(100, TimeUnit.MILLISECONDS);
                if (bloco == null) continue;

                try {
                    out.writeBoolean(true);
                    out.writeInt(tipoTarefa);
                    out.writeLong(bloco[0]);
                    out.writeLong(bloco[1]);
                    out.flush();

                    String parcial = in.readUTF();
                    acumular(new BigInteger(parcial));
                    blocosRestantes.decrementAndGet();
                    fimTrabalho.countDown();
                } catch (IOException e) {
                    System.out.println("Trabalhador caiu! Reenfileirando [" + bloco[0] + ", " + bloco[1] + "]");
                    fila.offer(bloco);
                    return;
                }
            }

            out.writeBoolean(false);
            out.flush();
        } catch (Exception ignored) {}
    }
}
