import java.math.BigInteger;

public class MotorProcessamento {
    public BigInteger executar(Tarefa tarefa, long inicio, long fim) {
        return tarefa.calcular(inicio, fim);
    }

    public void encerrar() {
        // Sem pool de threads ainda
    }
}