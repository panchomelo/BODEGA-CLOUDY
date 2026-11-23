package com.universidad.mscategoria;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import software.amazon.awssdk.services.sqs.SqsClient;

public final class PublicarPedidoSqs {

    private static final ObjectMapper JSON = new ObjectMapper();

    public static void main(String[] args) throws JsonProcessingException {
        long pedidoId = args.length == 0 ? 42 : Long.parseLong(args[0]);
        String cola = System.getenv("PEDIDOS_QUEUE_URL");
        if (cola == null || cola.isBlank()) {
            throw new IllegalStateException("Falta PEDIDOS_QUEUE_URL");
        }
        String pruebaId = UUID.randomUUID().toString();
        try (SqsClient sqs = SqsClient.create()) {
            String mensajeId = enviar(sqs, cola, pedidoId, pruebaId);
            System.out.printf("ENVIADO pruebaId=%s messageId=%s%n", pruebaId, mensajeId);
        }
    }

    public static String enviar(SqsClient sqs, String cola, long pedidoId, String pruebaId)
            throws JsonProcessingException {
        String cuerpo = JSON.writeValueAsString(Map.of(
                "evento", "PEDIDO_CREADO",
                "pedidoId", pedidoId,
                "pruebaId", pruebaId));
        return sqs.sendMessage(request -> request
                .queueUrl(cola)
                .messageBody(cuerpo)).messageId();
    }
}