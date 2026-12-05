package grpc;

import grpc.proto.PedidoOla;
import grpc.proto.RespostaOla;
import grpc.proto.SaudadorGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

public class Client {

    public static void main(String[] args) {
        ManagedChannel canal = ManagedChannelBuilder.forAddress("localhost", 50051)
                .usePlaintext()
                .build();

        SaudadorGrpc.SaudadorBlockingStub stub = SaudadorGrpc.newBlockingStub(canal);

        PedidoOla pedido = PedidoOla.newBuilder()
                .setNome("Maria")
                .build();

        RespostaOla resposta = stub.dizerOla(pedido);
        System.out.println(resposta.getMensagem());

        canal.shutdown();
    }
}
