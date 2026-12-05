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
TABLE_NAME = os.environ.get('TABLE_NAME', 'minerva-dev-envios')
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


# Campos de EnvioDto. remitente/destinatario (PersonaDto), carga (CargaDto),
# eventos (List<EventoDto>) y rastreo (RastreoDto) se guardan anidados.
CAMPOS = ('codigoPreRegistro', 'pinRetiro', 'origen', 'destino', 'corredor', 'estado',
          'remitente', 'destinatario', 'carga', 'monto', 'modalidadPago', 'fechaSalida',
          'llegadaEstimada', 'progreso', 'ultimoReporte', 'ubicacionActual', 'eventos', 'rastreo')
ESTADOS = ('PRE_REGISTRADO', 'RECEPCIONADO', 'EN_TRANSITO', 'LISTO_RECOJO', 'ENTREGADO')


def generar_guia():
    return f"GRT-001-{secrets.randbelow(10**7):07d}"


def validar(data):
    for campo in ('origen', 'destino', 'remitente', 'destinatario', 'carga'):
        if not isinstance(data.get(campo), dict):
            return f"{campo} es obligatorio (objeto)"
    if data.get('estado', 'RECEPCIONADO') not in ESTADOS:
        return f"estado debe ser uno de {', '.join(ESTADOS)}"
    return None


def con_indices(item):
    """Atributos planos que usan los índices RemitenteFechaIndex y DestinatarioFechaIndex."""
    item['remitenteDocumento'] = str(item['remitente'].get('numeroDocumento') or 'SIN-DOC')
    item['destinatarioDocumento'] = str(item['destinatario'].get('numeroDocumento') or 'SIN-DOC')
    return item


def lambda_handler(event, context):
    try:
        # Extraer método y ruta desde HTTP API (v2 payload)
        http_context = event.get('requestContext', {}).get('http', {})
        http_method = http_context.get('method')

        # Extraer parámetros de ruta ({id} = número de guía) y de consulta
        path_parameters = event.get('pathParameters') or {}
        guia = (path_parameters.get('id') or '').upper() or None
        query = event.get('queryStringParameters') or {}

        # 1. LISTAR (GET /envios[?remitenteDocumento=|?destinatarioDocumento=|?codigoPreRegistro=])
        if http_method == 'GET' and not guia:
            paginacion = parametros_paginacion(query)
            if query.get('remitenteDocumento'):
                response = table.query(IndexName='RemitenteFechaIndex', ScanIndexForward=False,
                                       KeyConditionExpression=Key('remitenteDocumento').eq(query['remitenteDocumento']),
                                       **paginacion)
            elif query.get('destinatarioDocumento'):
                response = table.query(IndexName='DestinatarioFechaIndex', ScanIndexForward=False,
                                       KeyConditionExpression=Key('destinatarioDocumento').eq(query['destinatarioDocumento']),
                                       **paginacion)
            elif query.get('codigoPreRegistro'):
                # El índice solo proyecta las claves: se lee el envío completo después.
                response = table.query(IndexName='PreRegistroIndex',
                                       KeyConditionExpression=Key('codigoPreRegistro').eq(query['codigoPreRegistro'].upper()))
                response['Items'] = [table.get_item(Key={'guia': i['guia']}).get('Item') for i in response.get('Items', [])]
                response['Items'] = [i for i in response['Items'] if i]
            else:
                response = table.scan(**paginacion)
            return ok(lista(response))

        # 2. BUSCAR POR ID (GET /envios/{guia})
        elif http_method == 'GET' and guia:
            item = table.get_item(Key={'guia': guia}).get('Item')
            if not item:
                return error(404, f"No se encontró la guía {guia}")
            return ok(item)

        # 3. INSERTAR (POST /envios)
        elif http_method == 'POST' and not guia:
            data = leer_body(event)
            mensaje = validar(data)
            if mensaje:
                return error(400, mensaje)
            item = con_indices({
                "guia": (data.get('guia') or generar_guia()).upper(),
                **solo_campos(data, CAMPOS),
                "estado": data.get('estado', 'RECEPCIONADO'),
                "pinRetiro": data.get('pinRetiro') or f"{secrets.randbelow(10**4):04d}",
                "eventos": data.get('eventos') or [],
                "fechaRegistro": get_timestamp()
            })
            try:
                table.put_item(Item=item, ConditionExpression='attribute_not_exists(guia)')
            except table.meta.client.exceptions.ConditionalCheckFailedException:
                return error(409, f"Ya existe la guía {item['guia']}")
            return ok(item, 201)

        # 4. ACTUALIZAR (PUT /envios/{guia})
        elif http_method == 'PUT' and guia:
            existente = table.get_item(Key={'guia': guia}).get('Item')
            if not existente:
                return error(404, f"No se encontró la guía {guia}")
            data = leer_body(event)
            mensaje = validar(data)
            if mensaje:
                return error(400, mensaje)
            item = con_indices({
                "guia": guia,
                **solo_campos(data, CAMPOS),
                "estado": data.get('estado', existente.get('estado')),
                "pinRetiro": data.get('pinRetiro') or existente.get('pinRetiro'),
                "fechaRegistro": existente['fechaRegistro'],
                "actualizadoEn": get_timestamp()
            })
            table.put_item(Item=item)
            return ok(item)

        # 5. ELIMINAR (DELETE /envios/{guia})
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
