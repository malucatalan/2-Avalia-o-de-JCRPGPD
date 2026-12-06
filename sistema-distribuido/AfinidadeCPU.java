import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;

public class AfinidadeCPU {

    private interface Kernel32 extends Library {
        Kernel32 INSTANCE = Native.load("kernel32", Kernel32.class);
        Pointer GetCurrentThread();
        long SetThreadAffinityMask(Pointer hThread, long dwThreadAffinityMask);
    }

    /**
     * Fixa a thread atual em um núcleo específico da CPU (0, 1, 2, ...).
     */
    public static void fixarNoNucleo(int coreId) {
        try {
            long mascara = 1L << coreId; // Ex: núcleo 0 = 1, núcleo 1 = 2, núcleo 2 = 4...
            Pointer threadAtual = Kernel32.INSTANCE.GetCurrentThread();
            long resultado = Kernel32.INSTANCE.SetThreadAffinityMask(threadAtual, mascara);
            if (resultado == 0) {
                System.err.println("Aviso: não foi possível fixar afinidade no núcleo " + coreId);
            }
        } catch (Throwable e) {
            System.err.println("Aviso: afinidade indisponível neste ambiente (" + e.getMessage() + ")");
        }
    }
}