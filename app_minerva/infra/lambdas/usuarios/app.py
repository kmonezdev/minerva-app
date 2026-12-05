import base64
import hashlib
import hmac
import json
import os
import uuid
from datetime import datetime, timezone
from decimal import Decimal

import boto3
from boto3.dynamodb.conditions import Key

# Inicialización de DynamoDB (usa la región de la Lambda: variable AWS_REGION)
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get('TABLE_NAME', 'minerva-dev-usuarios')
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


# Campos que el cliente puede enviar (UsuarioDto). La contraseña llega como "clave"
# y se guarda solo como hash PBKDF2 (claveHash + claveSalt); nunca se devuelve.
CAMPOS = ('nombres', 'tipoDocumento', 'numeroDocumento', 'correo', 'telefono',
          'rol', 'agencia', 'ventanilla', 'codigoAsesor', 'verificado')
ROLES = ('CLIENTE', 'ASESOR')
ITERACIONES = 210_000


def hash_clave(clave, salt=None):
    salt = salt or os.urandom(16).hex()
    digest = hashlib.pbkdf2_hmac('sha256', clave.encode('utf-8'), bytes.fromhex(salt), ITERACIONES).hex()
    return digest, salt


def sin_secretos(item):
    return {k: v for k, v in item.items() if k not in ('claveHash', 'claveSalt')}


def buscar_por_indice(indice, atributo, valor):
    response = table.query(IndexName=indice, KeyConditionExpression=Key(atributo).eq(valor), Limit=1)
    items = response.get('Items', [])
    return items[0] if items else None


def validar(data, creando):
    if creando and len(data.get('clave') or '') < 6:
        return "La contraseña debe tener mínimo 6 caracteres"
    if 'clave' in data and data.get('clave') is not None and len(data['clave']) < 6:
        return "La contraseña debe tener mínimo 6 caracteres"
    if not data.get('numeroDocumento'):
        return "numeroDocumento es obligatorio"
    if not data.get('correo') or '@' not in data['correo']:
        return "correo inválido"
    if data.get('rol', 'CLIENTE') not in ROLES:
        return "rol debe ser CLIENTE o ASESOR"
    return None


def login(event):
    data = leer_body(event)
    usuario = (data.get('usuario') or '').strip()
    clave = data.get('clave') or ''
    if not usuario or not clave:
        return error(400, "usuario y clave son obligatorios")

    if '@' in usuario:
        item = buscar_por_indice('CorreoIndex', 'correo', usuario.lower())
    else:
        item = buscar_por_indice('DocumentoIndex', 'numeroDocumento', usuario)

    if item and item.get('claveHash'):
        digest, _ = hash_clave(clave, item['claveSalt'])
        rol_ok = not data.get('rol') or data['rol'] == item.get('rol')
        if hmac.compare_digest(digest, item['claveHash']) and rol_ok:
            return ok(sin_secretos(item))
    return error(401, "Usuario o contraseña incorrectos")


def lambda_handler(event, context):
    try:
        # Extraer método y ruta desde HTTP API (v2 payload)
        http_context = event.get('requestContext', {}).get('http', {})
        http_method = http_context.get('method')
        route_key = event.get('requestContext', {}).get('routeKey', '')

        # Extraer parámetros de ruta ({id}) y de consulta
        path_parameters = event.get('pathParameters') or {}
        usuario_id = path_parameters.get('id')
        query = event.get('queryStringParameters') or {}

        # 0. LOGIN (POST /auth/login)
        if route_key == 'POST /auth/login':
            return login(event)

        # 1. LISTAR (GET /usuarios[?numeroDocumento=|?correo=])
        if http_method == 'GET' and not usuario_id:
            if query.get('numeroDocumento'):
                response = table.query(IndexName='DocumentoIndex',
                                       KeyConditionExpression=Key('numeroDocumento').eq(query['numeroDocumento']))
            elif query.get('correo'):
                response = table.query(IndexName='CorreoIndex',
                                       KeyConditionExpression=Key('correo').eq(query['correo'].lower()))
            else:
                response = table.scan(**parametros_paginacion(query))
            return ok(lista(response, sin_secretos))

        # 2. BUSCAR POR ID (GET /usuarios/{id})
        elif http_method == 'GET' and usuario_id:
            item = table.get_item(Key={'id': usuario_id}).get('Item')
            if not item:
                return error(404, "Usuario no encontrado")
            return ok(sin_secretos(item))

        # 3. INSERTAR (POST /usuarios)  -> registro de cliente o alta de asesor
        elif http_method == 'POST' and not usuario_id:
            data = leer_body(event)
            mensaje = validar(data, creando=True)
            if mensaje:
                return error(400, mensaje)
            data['correo'] = data['correo'].lower()
            if buscar_por_indice('DocumentoIndex', 'numeroDocumento', data['numeroDocumento']):
                return error(409, "Ya existe una cuenta con ese documento")
            if buscar_por_indice('CorreoIndex', 'correo', data['correo']):
                return error(409, "Ya existe una cuenta con ese correo")

            digest, salt = hash_clave(data['clave'])
            item = {
                "id": str(uuid.uuid4()),
                **solo_campos(data, CAMPOS),
                "rol": data.get('rol', 'CLIENTE'),
                "tipoDocumento": data.get('tipoDocumento', 'DNI'),
                "verificado": bool(data.get('verificado', False)),
                "claveHash": digest,
                "claveSalt": salt,
                "creadoEn": get_timestamp()
            }
            table.put_item(Item=item)
            return ok(sin_secretos(item), 201)

        # 4. ACTUALIZAR (PUT /usuarios/{id})
        elif http_method == 'PUT' and usuario_id:
            existente = table.get_item(Key={'id': usuario_id}).get('Item')
            if not existente:
                return error(404, "Usuario no encontrado")
            data = leer_body(event)
            mensaje = validar(data, creando=False)
            if mensaje:
                return error(400, mensaje)
            data['correo'] = data['correo'].lower()

            if data.get('clave'):
                digest, salt = hash_clave(data['clave'])
            else:
                digest, salt = existente['claveHash'], existente['claveSalt']
            item = {
                "id": usuario_id,
                **solo_campos(data, CAMPOS),
                "rol": data.get('rol', existente.get('rol', 'CLIENTE')),
                "claveHash": digest,
                "claveSalt": salt,
                "creadoEn": existente.get('creadoEn', get_timestamp()),
                "actualizadoEn": get_timestamp()
            }
            table.put_item(Item=item)
            return ok(sin_secretos(item))

        # 5. ELIMINAR (DELETE /usuarios/{id})
        elif http_method == 'DELETE' and usuario_id:
            table.delete_item(Key={'id': usuario_id})
            return build_response(204)

        else:
            return error(400, "Ruta o método no soportado")

    except (ValueError, json.JSONDecodeError) as e:
        return error(400, f"Solicitud inválida: {e}")
    except Exception as e:
        print(f"ERROR {type(e).__name__}: {e}")
        return error(500, "Error interno del servidor")
