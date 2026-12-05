// SomaQuadrados.java (Questão 1)
import java.math.BigInteger;

public class SomaQuadrados implements Tarefa {
    @Override
    public BigInteger calcular(long inicio, long fim) {
        BigInteger soma = BigInteger.ZERO;
        for (long i = inicio; i <= fim; i++) {
            BigInteger bi = BigInteger.valueOf(i);
            soma = soma.add(bi.multiply(bi));
        }
        return soma;
    }
}