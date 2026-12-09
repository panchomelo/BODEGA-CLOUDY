package com.universidad.mscategoria.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

@Component
public class EventoCategoriaPublicador {

    private static final Logger log = LoggerFactory.getLogger(EventoCategoriaPublicador.class);
    private static final ObjectMapper JSON = new ObjectMapper();

    private final String colaUrl;
    private final SqsClient sqsClient;

    public EventoCategoriaPublicador(@Value("${PEDIDOS_QUEUE_URL:}") String colaUrl) {
        this.colaUrl = colaUrl;
        this.sqsClient = SqsClient.create();
    }

    public void publicarCategoriaCreada(Long categoriaId, String nombre) {
        if (colaUrl == null || colaUrl.isBlank()) {
            log.warn("PEDIDOS_QUEUE_URL no configurada; se omite envío a SQS para categoría ID={}", categoriaId);
            return;
        }

        String pruebaId = UUID.randomUUID().toString();
        Map<String, Object> payload = Map.of(
                "evento", "CATEGORIA_CREADA",
                "categoriaId", categoriaId,
                "nombre", nombre,
                "pruebaId", pruebaId
        );

        try {
            String body = JSON.writeValueAsString(payload);
            SendMessageResponse response = sqsClient.sendMessage(SendMessageRequest.builder()
                    .queueUrl(colaUrl)
                    .messageBody(body)
                    .build());
            log.info("Evento SQS enviado: categoriaId={}, pruebaId={}, messageId={}",
                    categoriaId, pruebaId, response.messageId());
        } catch (Exception ex) {
            log.error("Error enviando evento a SQS para categoriaId={}: {}", categoriaId, ex.getMessage());
        }
    }
}