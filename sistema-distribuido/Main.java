public class Main {
    public static void main(String[] args) throws Exception {
        // 1. Sobe o Coordenador em uma thread separada
        Thread coordenador = new Thread(() -> {
            try {
                Coordenador.main(new String[]{});
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        coordenador.start();

        // Espera meio segundo para garantir que a porta 5000 já está aberta
        Thread.sleep(500);

        // 2. Sobe 3 Trabalhadores conectando no Coordenador
        int qtdTrabalhadores = 3;
        Thread[] trabalhadores = new Thread[qtdTrabalhadores];

        for (int i = 0; i < qtdTrabalhadores; i++) {
            final String id = String.valueOf(i + 1);
            trabalhadores[i] = new Thread(() -> {
                try {
                    Trabalhador.main(new String[]{"localhost", id});
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            trabalhadores[i].start();
        }

        // 3. Espera todo mundo terminar
        for (Thread t : trabalhadores) {
            t.join();
        }
        coordenador.join();
    }
}