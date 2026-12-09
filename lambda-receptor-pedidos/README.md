# Lambda Receptor de Pedidos / Eventos (SQS)

## Propósito
Función serverless en Python que consume mensajes provenientes de una cola Amazon SQS (disparados por eventos de dominio como `CATEGORIA_CREADA` o `PEDIDO_CREADO`), extrae los identificadores de trazabilidad (`messageId`, `pruebaId`) y registra el procesamiento en CloudWatch Logs.

## Configuración en AWS Lambda
- **Runtime:** Python 3.x (`lambda_function.lambda_handler`)
- **Disparador (Trigger):** Amazon SQS (cola estándar configurada como *Event source* de la Lambda, habilitada)
- **Batch size:** 1 (o hasta 10 según prueba)
- **Permisos IAM del rol de ejecución:**
  - Lectura/borrado de cola SQS (`sqs:ReceiveMessage`, `sqs:DeleteMessage`, `sqs:GetQueueAttributes`)
  - Escritura de logs (`logs:CreateLogGroup`, `logs:CreateLogStream`, `logs:PutLogEvents`)

## Ejecución de prueba (`event.json`)
En la consola de AWS Lambda (pestaña *Test*), usa el contenido de `event.json` y ejecuta la prueba.

### Resultado esperado
- Retorno de la función:
  `{"statusCode": 200, "procesados": 1}`
- Log generado en CloudWatch Logs:
  `{"accion": "MENSAJE_RECIBIDO", "messageId": "11111111-2222-3333-4444-555555555555", "pruebaId": "prueba-001", "evento": "CATEGORIA_CREADA", "pedidoId": null, "categoriaId": 1, "nombre": "Abarrotes"}`