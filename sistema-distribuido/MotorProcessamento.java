import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class MotorProcessamento {

    public enum Modo {
        CONCORRENTE,
        PARALELO,
        PARALELO_AFINIDADE
    }

    private final Modo modo;
    private final int numCores;
    private final int numThreads;
    private final ExecutorService pool;

    public MotorProcessamento(Modo modo) {
        this.modo = modo;
        this.numCores = Runtime.getRuntime().availableProcessors();
        this.numThreads = Math.max(2, numCores);
        this.pool = Executors.newFixedThreadPool(numThreads);
    }

    public BigInteger executar(Tarefa tarefa, long inicio, long fim) throws Exception {
        List<Future<BigInteger>> futuros = new ArrayList<>();
        long tamanho = (fim - inicio + 1);
        long passo = Math.max(1, tamanho / numThreads);

        for (int t = 0; t < numThreads; t++) {
            final long subInicio = inicio + (t * passo);
            final long subFim = (t == numThreads - 1) ? fim : Math.min(fim, subInicio + passo - 1);
            if (subInicio > fim) break;

            final int coreId = t % numCores;

            futuros.add(pool.submit(() -> {
                if (modo == Modo.CONCORRENTE) {
                    // Todas as threads concorrem pelo núcleo 0 (concorrência pura)
                    AfinidadeCPU.fixarNoNucleo(0);
                } else if (modo == Modo.PARALELO_AFINIDADE) {
                    // Cada thread fica travada no seu próprio núcleo
                    AfinidadeCPU.fixarNoNucleo(coreId);
                }
                // No modo PARALELO (sem afinidade), o SO escolhe os núcleos livremente
                return tarefa.calcular(subInicio, subFim);
            }));
        }

        BigInteger totalBloco = BigInteger.ZERO;
        for (Future<BigInteger> f : futuros) {
            totalBloco = totalBloco.add(f.get());
        }
        return totalBloco;
    }

    public void encerrar() {
        pool.shutdown();
    }
}