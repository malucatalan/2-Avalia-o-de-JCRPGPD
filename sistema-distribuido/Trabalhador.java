import java.io.*;
import java.math.BigInteger;
import java.net.Socket;
import java.util.Scanner;

public class Trabalhador {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== TRABALHADOR ===");
        System.out.print("IP do Coordenador [localhost]: ");
        String host = sc.nextLine().trim();
        if (host.isEmpty()) host = "localhost";

        System.out.print("ID deste Trabalhador [1]: ");
        String id = sc.nextLine().trim();
        if (id.isEmpty()) id = "1";

        System.out.println("Escolha o modo de processamento:");
        System.out.println("1 - Concorrente");
        System.out.println("2 - Paralelo (sem afinidade)");
        System.out.println("3 - Paralelo (com afinidade de processador)");
        System.out.print("Opção [2]: ");
        String opModo = sc.nextLine().trim();

        MotorProcessamento.Modo modo;
        if (opModo.equals("1")) {
            modo = MotorProcessamento.Modo.CONCORRENTE;
        } else if (opModo.equals("3")) {
            modo = MotorProcessamento.Modo.PARALELO_AFINIDADE;
        } else {
            modo = MotorProcessamento.Modo.PARALELO;
        }

        int porta = 5000;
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