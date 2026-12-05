import java.io.*;
import java.math.BigInteger;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Coordenador {
    private static final int PORTA = 5000;
    private static final int TIPO_TAREFA = 1; // 1 = Soma Quadrados | 2 = Primos
    private static final long N = 100L;
    private static final long TAMANHO_BLOCO = 20L;

    private static final BlockingQueue<long[]> fila = new LinkedBlockingQueue<>();
    private static final AtomicInteger blocosRestantes = new AtomicInteger(0);
    private static BigInteger resultadoFinal = BigInteger.ZERO;
    private static long tempoInicio = 0;

    public static void main(String[] args) throws Exception {
        // 1. Divide [1, N] em blocos e coloca na fila
        for (long i = 1; i <= N; i += TAMANHO_BLOCO) {
            long fim = Math.min(i + TAMANHO_BLOCO - 1, N);
            fila.add(new long[]{i, fim});
            blocosRestantes.incrementAndGet();
        }

        int totalBlocos = blocosRestantes.get();
        CountDownLatch fimTrabalho = new CountDownLatch(totalBlocos);
        ExecutorService poolClientes = Executors.newCachedThreadPool();

        try (ServerSocket servidor = new ServerSocket(PORTA)) {
            System.out.println("Coordenador aguardando trabalhadores na porta " + PORTA + "...");

            // Thread separada para encerrar o ServerSocket quando todos os blocos terminarem
            new Thread(() -> {
                try {
                    fimTrabalho.await();
                    long tempoMs = (System.nanoTime() - tempoInicio) / 1_000_000;
                    System.out.println("\n=== CONCLUÍDO ===");
                    System.out.println("Resultado final: " + resultadoFinal);
                    System.out.println("Tempo total: " + tempoMs + " ms");
                    servidor.close();
                } catch (Exception ignored) {}
            }).start();

            // 2. Aceita conexões de trabalhadores
            while (!servidor.isClosed()) {
                try {
                    Socket socket = servidor.accept();
                    iniciarCronometroSeNecessario();
                    poolClientes.submit(() -> atenderTrabalhador(socket, fimTrabalho));
                } catch (SocketException e) {
                    break; // Servidor fechado após conclusão
                }
            }
        }
        poolClientes.shutdown();
    }

    private static synchronized void iniciarCronometroSeNecessario() {
        if (tempoInicio == 0) {
            tempoInicio = System.nanoTime();
        }
    }

    private static synchronized void acumular(BigInteger parcial) {
        resultadoFinal = resultadoFinal.add(parcial);
    }

    private static void atenderTrabalhador(Socket socket, CountDownLatch fimTrabalho) {
        try (socket;
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            while (blocosRestantes.get() > 0) {
                long[] bloco = fila.poll(100, TimeUnit.MILLISECONDS);
                if (bloco == null) continue; // Aguarda blocos que estão em outros clientes

                try {
                    // Envia tarefa
                    out.writeBoolean(true);
                    out.writeInt(TIPO_TAREFA);
                    out.writeLong(bloco[0]);
                    out.writeLong(bloco[1]);
                    out.flush();

                    // Recebe resultado parcial
                    String parcial = in.readUTF();
                    acumular(new BigInteger(parcial));
                    blocosRestantes.decrementAndGet();
                    fimTrabalho.countDown();
                } catch (IOException e) {
                    // Resiliência: trabalhador caiu, devolve o bloco para a fila
                    System.out.println("Trabalhador caiu! Reenfileirando [" + bloco[0] + ", " + bloco[1] + "]");
                    fila.offer(bloco);
                    return;
                }
            }

            // Avisa que acabou o trabalho
            out.writeBoolean(false);
            out.flush();
        } catch (Exception ignored) {}
    }
}