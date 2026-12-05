import base64
import json
import os
import secrets
from datetime import datetime, timezone
from decimal import Decimal

import boto3
from boto3.dynamodb.conditions import Key

# Inicialización de DynamoDB (usa la región de la Lambda: variable AWS_REGION)
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get('TABLE_NAME', 'minerva-dev-recepciones')
table = dynamodb.Table(TABLE_NAME)


# Helper para serializar tipos de datos de DynamoDB (Decimal, etc.)
class DecimalEncoder(json.JSONEncoder):
    def default(self, obj):
        if isinstance(obj, Decimal):
            return int(obj) if obj % 1 == 0 else float(obj)
        return super(DecimalEncoder, self).default(obj)


def get_timestamp():
    return datetime.now(timezone.utc).strftime('%Y-%m-%dT%H:%M:%S.%f')[:-3] + 'Z'


def build_response(status_code, body=None):
    response = {
        'statusCode': status_code,
        'headers': {
            'Content-Type': 'application/json'
        }
    }
    if body is not None:
        response['body'] = json.dumps(body, cls=DecimalEncoder)
    return response


def ok(data, status_code=200):
    return build_response(status_code, {
        "success": True,
        "data": data,
        "timestamp": get_timestamp()
    })


def error(status_code, message):
    return build_response(status_code, {
        "success": False,
        "message": message,
        "timestamp": get_timestamp()
    })


def leer_body(event):
    raw_body = event.get('body') or '{}'
    if event.get('isBase64Encoded'):
        raw_body = base64.b64decode(raw_body).decode('utf-8')
    data = json.loads(raw_body, parse_float=Decimal)
    if not isinstance(data, dict):
        raise ValueError("El cuerpo debe ser un objeto JSON")
    return data


def solo_campos(data, campos):
    """Copia solo los campos permitidos y omite nulos/vacíos (DynamoDB no acepta '' en claves de índices)."""
    return {c: data[c] for c in campos if data.get(c) not in (None, '')}


def parametros_paginacion(query):
    """?limit=20&nextKey=<valor devuelto en la página anterior>"""
    kwargs = {}
    if query.get('limit'):
        kwargs['Limit'] = max(1, min(int(query['limit']), 100))
    if query.get('nextKey'):
        kwargs['ExclusiveStartKey'] = json.loads(base64.urlsafe_b64decode(query['nextKey']).decode('utf-8'))
    return kwargs


def lista(response, transformar=lambda item: item):
    last_key = response.get('LastEvaluatedKey')
    next_key = None
    if last_key:
        next_key = base64.urlsafe_b64encode(json.dumps(last_key, cls=DecimalEncoder).encode('utf-8')).decode('utf-8')
    return {
        "items": [transformar(i) for i in response.get('Items', [])],
        "nextKey": next_key
    }


# Campos de RecepcionDto. agenciaOrigenId (= origen.id) y fechaHora alimentan
# AgenciaFechaIndex, con el que se arma ResumenAgenciaDto.
CAMPOS = ('codigoPreRegistro', 'origen', 'destino', 'pesoVerificadoKg', 'bascula',
          'fleteCobrado', 'formaPago', 'asesor', 'tiempoTransito')


def generar_guia():
    return f"GRT-001-{secrets.randbelow(10**7):07d}"


def validar(data):
    if not data.get('codigoPreRegistro'):
        return "codigoPreRegistro es obligatorio"
    if not isinstance(data.get('origen'), dict) or not data['origen'].get('id'):
        return "origen.id es obligatorio"
    if not isinstance(data.get('destino'), dict):
        return "destino es obligatorio (objeto)"
    if data.get('pesoVerificadoKg') is None or Decimal(str(data['pesoVerificadoKg'])) <= 0:
        return "pesoVerificadoKg debe ser mayor a 0"
    return None


def lambda_handler(event, context):
    try:
        # Extraer método y ruta desde HTTP API (v2 payload)
        http_context = event.get('requestContext', {}).get('http', {})
        http_method = http_context.get('method')

        # Extraer parámetros de ruta ({id} = guía emitida) y de consulta
        path_parameters = event.get('pathParameters') or {}
        guia = (path_parameters.get('id') or '').upper() or None
        query = event.get('queryStringParameters') or {}

        # 1. LISTAR (GET /recepciones[?codigoPreRegistro=|?agenciaOrigenId=LIM-FIO&fecha=2026-12-05])
        if http_method == 'GET' and not guia:
            paginacion = parametros_paginacion(query)
            if query.get('codigoPreRegistro'):
                response = table.query(IndexName='PreRegistroIndex',
                                       KeyConditionExpression=Key('codigoPreRegistro').eq(query['codigoPreRegistro'].upper()))
            elif query.get('agenciaOrigenId'):
                condicion = Key('agenciaOrigenId').eq(query['agenciaOrigenId'].upper())
                if query.get('fecha'):
                    condicion = condicion & Key('fechaHora').begins_with(query['fecha'])
                response = table.query(IndexName='AgenciaFechaIndex', ScanIndexForward=False,
                                       KeyConditionExpression=condicion, **paginacion)
            else:
                response = table.scan(**paginacion)
            return ok(lista(response))

        # 2. BUSCAR POR ID (GET /recepciones/{guia})
        elif http_method == 'GET' and guia:
            item = table.get_item(Key={'guia': guia}).get('Item')
            if not item:
                return error(404, "Recepción no encontrada")
            return ok(item)

        # 3. INSERTAR (POST /recepciones)
        elif http_method == 'POST' and not guia:
            data = leer_body(event)
            mensaje = validar(data)
            if mensaje:
                return error(400, mensaje)
            item = {
                "guia": (data.get('guia') or generar_guia()).upper(),
                **solo_campos(data, CAMPOS),
                "codigoPreRegistro": data['codigoPreRegistro'].upper(),
                "agenciaOrigenId": data['origen']['id'].upper(),
                "fechaHora": get_timestamp()
            }
            try:
                table.put_item(Item=item, ConditionExpression='attribute_not_exists(guia)')
            except table.meta.client.exceptions.ConditionalCheckFailedException:
                return error(409, f"Ya existe la guía {item['guia']}")
            return ok(item, 201)

        # 4. ACTUALIZAR (PUT /recepciones/{guia})
        elif http_method == 'PUT' and guia:
            existente = table.get_item(Key={'guia': guia}).get('Item')
            if not existente:
                return error(404, "Recepción no encontrada")
            data = leer_body(event)
            mensaje = validar(data)
            if mensaje:
                return error(400, mensaje)
            item = {
                "guia": guia,
                **solo_campos(data, CAMPOS),
                "codigoPreRegistro": data['codigoPreRegistro'].upper(),
                "agenciaOrigenId": data['origen']['id'].upper(),
                "fechaHora": existente['fechaHora'],
                "actualizadoEn": get_timestamp()
            }
            table.put_item(Item=item)
            return ok(item)

        # 5. ELIMINAR (DELETE /recepciones/{guia})
        elif http_method == 'DELETE' and guia:
            table.delete_item(Key={'guia': guia})
            return build_response(204)

        else:
            return error(400, "Ruta o método no soportado")

    except (ValueError, json.JSONDecodeError) as e:
        return error(400, f"Solicitud inválida: {e}")
    except Exception as e:
        print(f"ERROR {type(e).__name__}: {e}")
        return error(500, "Error interno del servidor")
