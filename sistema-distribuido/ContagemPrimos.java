// ContagemPrimos.java (Questão 2)
import java.math.BigInteger;

public class ContagemPrimos implements Tarefa {
    @Override
    public BigInteger calcular(long inicio, long fim) {
        long cont = 0;
        for (long i = inicio; i <= fim; i++) {
            if (ehPrimo(i)) cont++;
        }
        return BigInteger.valueOf(cont);
    }

    private boolean ehPrimo(long n) {
        if (n < 2) return false;
        if (n == 2 || n == 3) return true;
        if (n % 2 == 0 || n % 3 == 0) return false;
        for (long i = 5; i * i <= n; i += 6) {
            if (n % i == 0 || n % (i + 2) == 0) return false;
        }
        return true;
    }
}