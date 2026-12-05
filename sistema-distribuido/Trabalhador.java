import java.io.*;
import java.math.BigInteger;
import java.net.Socket;

public class Trabalhador {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        String id = args.length > 1 ? args[1] : "1";
        int porta = 5000;

        MotorProcessamento motor = new MotorProcessamento();

        try (Socket socket = new Socket(host, porta);
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            System.out.println("[Trabalhador " + id + "] Conectado ao coordenador!");

            while (in.readBoolean()) {
                int tipoTarefa = in.readInt();
                long inicio = in.readLong();
                long fim = in.readLong();

                System.out.println("[Trabalhador " + id + "] Recebeu bloco [" + inicio + ", " + fim + "]");
                BigInteger resultado = motor.executar(
                        (tipoTarefa == 1) ? new SomaQuadrados() : new ContagemPrimos(),
                        inicio, fim
                );

                out.writeUTF(resultado.toString());
                out.flush();
            }

            System.out.println("[Trabalhador " + id + "] Encerrando.");
        } finally {
            motor.encerrar();
        }
    }
}