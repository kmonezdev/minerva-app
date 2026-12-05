import base64
import json
import os
import secrets
import time
from datetime import datetime, timezone
from decimal import Decimal

import boto3
from boto3.dynamodb.conditions import Key

# Inicialización de DynamoDB (usa la región de la Lambda: variable AWS_REGION)
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get('TABLE_NAME', 'minerva-dev-preregistros')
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


# Campos de PreRegistroDto (remitente/destinatario/carga/origen/destino anidados).
CAMPOS = ('origen', 'destino', 'remitente', 'destinatario', 'carga',
          'montoEstimado', 'modalidadPago', 'estado', 'validezHoras')
ALFABETO = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'  # sin 0/O ni 1/I para leerlo en ventanilla


def generar_codigo():
    return 'MVS-' + ''.join(secrets.choice(ALFABETO) for _ in range(6))


def validar(data):
    for campo in ('origen', 'destino', 'remitente', 'destinatario', 'carga'):
        if not isinstance(data.get(campo), dict):
            return f"{campo} es obligatorio (objeto)"
    if data.get('modalidadPago', 'CONTADO') not in ('CONTADO', 'PAGO_DESTINO'):
        return "modalidadPago debe ser CONTADO o PAGO_DESTINO"
    return None


def vigente(item):
    # El TTL de DynamoDB borra con retraso (hasta 48 h): se filtra aquí también.
    return int(item.get('expiraEn', 0)) > int(time.time())


def lambda_handler(event, context):
    try:
        # Extraer método y ruta desde HTTP API (v2 payload)
        http_context = event.get('requestContext', {}).get('http', {})
        http_method = http_context.get('method')

        # Extraer parámetros de ruta ({id} = código MVS-XXXXXX) y de consulta
        path_parameters = event.get('pathParameters') or {}
        codigo = (path_parameters.get('id') or '').upper() or None
        query = event.get('queryStringParameters') or {}

        # 1. LISTAR (GET /preregistros[?remitenteDocumento=])
        if http_method == 'GET' and not codigo:
            paginacion = parametros_paginacion(query)
            if query.get('remitenteDocumento'):
                response = table.query(IndexName='RemitenteFechaIndex', ScanIndexForward=False,
                                       KeyConditionExpression=Key('remitenteDocumento').eq(query['remitenteDocumento']),
                                       **paginacion)
            else:
                response = table.scan(**paginacion)
            response['Items'] = [i for i in response.get('Items', []) if vigente(i)]
            return ok(lista(response))

        # 2. BUSCAR POR ID (GET /preregistros/{codigo})
        elif http_method == 'GET' and codigo:
            item = table.get_item(Key={'codigo': codigo}).get('Item')
            if not item or not vigente(item):
                return error(404, f"Código {codigo} no encontrado o vencido")
            return ok(item)

        # 3. INSERTAR (POST /preregistros)
        elif http_method == 'POST' and not codigo:
            data = leer_body(event)
            mensaje = validar(data)
            if mensaje:
                return error(400, mensaje)
            validez = int(data.get('validezHoras') or 24)
            item = {
                "codigo": generar_codigo(),
                **solo_campos(data, CAMPOS),
                "estado": "PRE_REGISTRADO",
                "validezHoras": validez,
                "remitenteDocumento": str(data['remitente'].get('numeroDocumento') or 'SIN-DOC'),
                "generadoEn": get_timestamp(),
                "expiraEn": int(time.time()) + validez * 3600
            }
            table.put_item(Item=item, ConditionExpression='attribute_not_exists(codigo)')
            return ok(item, 201)

        # 4. ACTUALIZAR (PUT /preregistros/{codigo})
        elif http_method == 'PUT' and codigo:
            existente = table.get_item(Key={'codigo': codigo}).get('Item')
            if not existente or not vigente(existente):
                return error(404, f"Código {codigo} no encontrado o vencido")
            data = leer_body(event)
            mensaje = validar(data)
            if mensaje:
                return error(400, mensaje)
            item = {
                "codigo": codigo,
                **solo_campos(data, CAMPOS),
                "estado": data.get('estado', existente.get('estado')),
                "validezHoras": existente.get('validezHoras'),
                "remitenteDocumento": str(data['remitente'].get('numeroDocumento') or 'SIN-DOC'),
                "generadoEn": existente['generadoEn'],
                "expiraEn": existente['expiraEn'],
                "actualizadoEn": get_timestamp()
            }
            table.put_item(Item=item)
            return ok(item)

        # 5. ELIMINAR (DELETE /preregistros/{codigo})
        elif http_method == 'DELETE' and codigo:
            table.delete_item(Key={'codigo': codigo})
            return build_response(204)

        else:
            return error(400, "Ruta o método no soportado")

    except (ValueError, json.JSONDecodeError) as e:
        return error(400, f"Solicitud inválida: {e}")
    except Exception as e:
        print(f"ERROR {type(e).__name__}: {e}")
        return error(500, "Error interno del servidor")
