import base64
import json
import os
import uuid
from datetime import datetime, timezone
from decimal import Decimal

import boto3
from boto3.dynamodb.conditions import Key

# Inicialización de DynamoDB (usa la región de la Lambda: variable AWS_REGION)
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get('TABLE_NAME', 'minerva-dev-agencias')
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


# Campos de AgenciaDto. El id es un código legible (ej. "LIM-FIO"); si no se envía, se genera.
CAMPOS = ('nombre', 'ciudad', 'departamento', 'direccion', 'horario', 'etiqueta', 'region')


def validar(data):
    for campo in ('nombre', 'ciudad', 'departamento', 'direccion'):
        if not data.get(campo):
            return f"{campo} es obligatorio"
    return None


def lambda_handler(event, context):
    try:
        # Extraer método y ruta desde HTTP API (v2 payload)
        http_context = event.get('requestContext', {}).get('http', {})
        http_method = http_context.get('method')

        # Extraer parámetros de ruta ({id}) y de consulta
        path_parameters = event.get('pathParameters') or {}
        agencia_id = path_parameters.get('id')
        query = event.get('queryStringParameters') or {}

        # 1. LISTAR (GET /agencias[?departamento=Lima])
        if http_method == 'GET' and not agencia_id:
            if query.get('departamento'):
                response = table.query(IndexName='DepartamentoIndex',
                                       KeyConditionExpression=Key('departamento').eq(query['departamento']))
            else:
                response = table.scan(**parametros_paginacion(query))
            return ok(lista(response))

        # 2. BUSCAR POR ID (GET /agencias/{id})
        elif http_method == 'GET' and agencia_id:
            item = table.get_item(Key={'id': agencia_id}).get('Item')
            if not item:
                return error(404, "Agencia no encontrada")
            return ok(item)

        # 3. INSERTAR (POST /agencias)
        elif http_method == 'POST' and not agencia_id:
            data = leer_body(event)
            mensaje = validar(data)
            if mensaje:
                return error(400, mensaje)
            item = {
                "id": (data.get('id') or str(uuid.uuid4())).upper(),
                **solo_campos(data, CAMPOS)
            }
            try:
                table.put_item(Item=item, ConditionExpression='attribute_not_exists(id)')
            except table.meta.client.exceptions.ConditionalCheckFailedException:
                return error(409, f"Ya existe la agencia {item['id']}")
            return ok(item, 201)

        # 4. ACTUALIZAR (PUT /agencias/{id})
        elif http_method == 'PUT' and agencia_id:
            data = leer_body(event)
            mensaje = validar(data)
            if mensaje:
                return error(400, mensaje)
            item = {"id": agencia_id, **solo_campos(data, CAMPOS)}
            try:
                table.put_item(Item=item, ConditionExpression='attribute_exists(id)')
            except table.meta.client.exceptions.ConditionalCheckFailedException:
                return error(404, "Agencia no encontrada")
            return ok(item)

        # 5. ELIMINAR (DELETE /agencias/{id})
        elif http_method == 'DELETE' and agencia_id:
            table.delete_item(Key={'id': agencia_id})
            return build_response(204)

        else:
            return error(400, "Ruta o método no soportado")

    except (ValueError, json.JSONDecodeError) as e:
        return error(400, f"Solicitud inválida: {e}")
    except Exception as e:
        print(f"ERROR {type(e).__name__}: {e}")
        return error(500, "Error interno del servidor")
