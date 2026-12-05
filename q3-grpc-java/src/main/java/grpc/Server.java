package grpc;

import grpc.proto.PedidoOla;
import grpc.proto.RespostaOla;
import grpc.proto.SaudadorGrpc;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;

import java.io.IOException;

public class Server {

    public static void main(String[] args) throws IOException, InterruptedException {
        io.grpc.Server servidor = ServerBuilder.forPort(50051)
                .addService(new SaudadorImpl())
                .build()
                .start();

        System.out.println("Servidor iniciado na porta 50051...");
        servidor.awaitTermination();
    }

    static class SaudadorImpl extends SaudadorGrpc.SaudadorImplBase {
        @Override
        public void dizerOla(PedidoOla pedido, StreamObserver<RespostaOla> observadorResposta) {
            RespostaOla resposta = RespostaOla.newBuilder()
                    .setMensagem("Olá, " + pedido.getNome() + "!")
                    .build();

            observadorResposta.onNext(resposta);
            observadorResposta.onCompleted();
        }
    }
}
