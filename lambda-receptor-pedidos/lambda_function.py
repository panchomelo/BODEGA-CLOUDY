import json


def lambda_handler(event, context):
    for record in event.get("Records", []):
        body = json.loads(record["body"])
        entry = {
            "accion": "MENSAJE_RECIBIDO",
            "messageId": record.get("messageId"),
            "pruebaId": body.get("pruebaId"),
            "evento": body.get("evento"),
            "pedidoId": body.get("pedidoId"),
            "categoriaId": body.get("categoriaId"),
            "nombre": body.get("nombre"),
        }
        print(json.dumps(entry, flush=True))

    return {"statusCode": 200, "procesados": len(event.get("Records", []))}