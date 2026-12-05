import base64
import json
import os
import secrets
import time
from datetime import datetime, timezone
from decimal import Decimal

import boto3

# Inicialización de DynamoDB (usa la región de la Lambda: variable AWS_REGION)
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get('TABLE_NAME', 'minerva-dev-cotizaciones')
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


# Campos de CotizacionDto + medidas de entrada. Los montos siempre se calculan en el servidor
# (no se aceptan del cliente), con la regla del cotizador de la app: peso facturable = max(peso, L×A×H/5000).
CAMPOS = ('origen', 'destino', 'pesoKg', 'largoCm', 'anchoCm', 'altoCm',
          'pesoFacturableKg', 'fleteBase', 'seguro', 'total', 'tiempoTransito')
TARIFA_MINIMA = Decimal('12.00')
TARIFA_KG = Decimal('6.00')
SEGURO = Decimal('6.50')
DIAS_VIGENCIA = 7
DOS_DECIMALES = Decimal('0.01')


def numero(data, campo):
    valor = data.get(campo)
    return Decimal(str(valor)) if valor not in (None, '') else Decimal('0')


def calcular(data):
    peso = numero(data, 'pesoKg')
    volumetrico = numero(data, 'largoCm') * numero(data, 'anchoCm') * numero(data, 'altoCm') / Decimal('5000')
    facturable = max(peso, volumetrico).quantize(DOS_DECIMALES)
    flete = max(TARIFA_MINIMA, TARIFA_MINIMA + facturable * TARIFA_KG).quantize(DOS_DECIMALES)
    return {
        "pesoFacturableKg": facturable,
        "fleteBase": flete,
        "seguro": SEGURO,
        "total": (flete + SEGURO).quantize(DOS_DECIMALES),
        "tiempoTransito": data.get('tiempoTransito') or "24 - 48 hrs"
    }


def validar(data):
    if not isinstance(data.get('origen'), dict) or not isinstance(data.get('destino'), dict):
        return "origen y destino son obligatorios (objetos)"
    if data['origen'].get('id') and data['origen'].get('id') == data['destino'].get('id'):
        return "El origen y destino deben ser distintos"
    if numero(data, 'pesoKg') <= 0:
        return "pesoKg debe ser mayor a 0"
    return None


def lambda_handler(event, context):
    try:
        # Extraer método y ruta desde HTTP API (v2 payload)
        http_context = event.get('requestContext', {}).get('http', {})
        http_method = http_context.get('method')

        # Extraer parámetros de ruta ({id} = código COT-XXXX) y de consulta
        path_parameters = event.get('pathParameters') or {}
        codigo = (path_parameters.get('id') or '').upper() or None
        query = event.get('queryStringParameters') or {}

        # 1. LISTAR (GET /cotizaciones)
        if http_method == 'GET' and not codigo:
            return ok(lista(table.scan(**parametros_paginacion(query))))

        # 2. BUSCAR POR ID (GET /cotizaciones/{codigo})
        elif http_method == 'GET' and codigo:
            item = table.get_item(Key={'codigo': codigo}).get('Item')
            if not item:
                return error(404, "Cotización no encontrada o vencida")
            return ok(item)

        # 3. INSERTAR (POST /cotizaciones)  -> calcula la tarifa
        elif http_method == 'POST' and not codigo:
            data = leer_body(event)
            mensaje = validar(data)
            if mensaje:
                return error(400, mensaje)
            item = {
                "codigo": f"COT-{secrets.randbelow(10**6):06d}",
                **solo_campos(data, CAMPOS),
                **calcular(data),
                "creadoEn": get_timestamp(),
                "expiraEn": int(time.time()) + DIAS_VIGENCIA * 86400
            }
            table.put_item(Item=item, ConditionExpression='attribute_not_exists(codigo)')
            return ok(item, 201)

        # 4. ACTUALIZAR (PUT /cotizaciones/{codigo})  -> recalcula con las nuevas medidas
        elif http_method == 'PUT' and codigo:
            existente = table.get_item(Key={'codigo': codigo}).get('Item')
            if not existente:
                return error(404, "Cotización no encontrada o vencida")
            data = leer_body(event)
            mensaje = validar(data)
            if mensaje:
                return error(400, mensaje)
            item = {
                "codigo": codigo,
                **solo_campos(data, CAMPOS),
                **calcular(data),
                "creadoEn": existente['creadoEn'],
                "expiraEn": existente['expiraEn'],
                "actualizadoEn": get_timestamp()
            }
            table.put_item(Item=item)
            return ok(item)

        # 5. ELIMINAR (DELETE /cotizaciones/{codigo})
        elif http_method == 'DELETE' and codigo:
            table.delete_item(Key={'codigo': codigo})
            return build_response(204)

        else:
            return error(400, "Ruta o método no soportado")

    except (ValueError, ArithmeticError, json.JSONDecodeError) as e:
        return error(400, f"Solicitud inválida: {e}")
    except Exception as e:
        print(f"ERROR {type(e).__name__}: {e}")
        return error(500, "Error interno del servidor")
