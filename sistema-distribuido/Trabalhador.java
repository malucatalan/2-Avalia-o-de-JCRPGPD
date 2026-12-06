import java.io.*;
import java.math.BigInteger;
import java.net.Socket;
import java.util.Scanner;

public class Trabalhador {
    public static void main(String[] args) throws Exception {
        String host;
        String id;
        MotorProcessamento.Modo modo;

        if (args.length >= 3) {
            host = args[0];
            id = args[1];
            modo = parseModo(args[2]);
        } else {
            Scanner sc = new Scanner(System.in);

            System.out.println("=== TRABALHADOR ===");
            System.out.print("IP do Coordenador [localhost]: ");
            host = sc.nextLine().trim();
            if (host.isEmpty()) host = "localhost";

            System.out.print("ID deste Trabalhador [1]: ");
            id = sc.nextLine().trim();
            if (id.isEmpty()) id = "1";

            System.out.println("Escolha o modo de processamento:");
            System.out.println("1 - Concorrente");
            System.out.println("2 - Paralelo (sem afinidade)");
            System.out.println("3 - Paralelo (com afinidade de processador)");
            System.out.print("Opção [2]: ");
            String opModo = sc.nextLine().trim();
            modo = parseModo(opModo);
        }

        executar(host, id, modo);
    }

    public static MotorProcessamento.Modo parseModo(String opModo) {
        if ("1".equals(opModo) || "CONCORRENTE".equalsIgnoreCase(opModo)) {
            return MotorProcessamento.Modo.CONCORRENTE;
        } else if ("3".equals(opModo) || "PARALELO_AFINIDADE".equalsIgnoreCase(opModo)) {
            return MotorProcessamento.Modo.PARALELO_AFINIDADE;
        }
        return MotorProcessamento.Modo.PARALELO;
    }

    public static void executar(String host, String id, MotorProcessamento.Modo modo) throws Exception {
        int porta = Coordenador.PORTA;
        MotorProcessamento motor = new MotorProcessamento(modo);

        try (Socket socket = new Socket(host, porta);
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            System.out.println("\n[Trabalhador " + id + "] Conectado em " + host + " | Modo: " + modo);

            while (in.readBoolean()) {
                int tipoTarefa = in.readInt();
                long inicio = in.readLong();
                long fim = in.readLong();

                System.out.println("[Trabalhador " + id + "] Processando bloco [" + inicio + ", " + fim + "]...");
                Tarefa tarefa = (tipoTarefa == 1) ? new SomaQuadrados() : new ContagemPrimos();
                BigInteger resultado = motor.executar(tarefa, inicio, fim);

                out.writeUTF(resultado.toString());
                out.flush();
            }

            System.out.println("[Trabalhador " + id + "] Encerrando.");
        } finally {
            motor.encerrar();
        }
    }
}
