import base64
import json
import os
import uuid
from datetime import datetime, timezone
from decimal import Decimal

import boto3
from boto3.dynamodb.conditions import Key
from botocore.config import Config

# Inicialización de DynamoDB (usa la región de la Lambda: variable AWS_REGION)
dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get('TABLE_NAME', 'minerva-dev-evidencias')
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


# Los archivos van al bucket S3; la tabla guarda los metadatos de EvidenciaDto + s3Key.
# La app sube y descarga directamente contra S3 con URLs prefirmadas (sin credenciales AWS).
BUCKET_NAME = os.environ.get('BUCKET_NAME', '')
s3 = boto3.client('s3', config=Config(signature_version='s3v4'))

CAMPOS = ('nombreArchivo', 'tamanoMb', 'descripcion', 'validacion', 'esVideo')
TIPOS = {'jpg': 'image/jpeg', 'jpeg': 'image/jpeg', 'png': 'image/png', 'mp4': 'video/mp4'}
MAX_FOTOS = 3
MAX_VIDEOS = 1
MAX_MB = Decimal('25')
SEGUNDOS_URL = 900  # 15 minutos


def extension(nombre):
    return (nombre or '').rsplit('.', 1)[-1].lower() if '.' in (nombre or '') else ''


def url_subida(s3_key, content_type):
    return s3.generate_presigned_url('put_object', ExpiresIn=SEGUNDOS_URL,
                                     Params={'Bucket': BUCKET_NAME, 'Key': s3_key, 'ContentType': content_type})


def url_descarga(s3_key):
    return s3.generate_presigned_url('get_object', ExpiresIn=SEGUNDOS_URL,
                                     Params={'Bucket': BUCKET_NAME, 'Key': s3_key})


def validar(data, existentes):
    ext = extension(data.get('nombreArchivo'))
    if ext not in TIPOS:
        return "nombreArchivo debe terminar en .jpg, .jpeg, .png o .mp4"
    es_video = ext == 'mp4'
    if es_video and sum(1 for e in existentes if e.get('esVideo')) >= MAX_VIDEOS:
        return f"Solo se permite {MAX_VIDEOS} video por pre-registro"
    if not es_video and sum(1 for e in existentes if not e.get('esVideo')) >= MAX_FOTOS:
        return f"Máximo {MAX_FOTOS} fotografías por pre-registro"
    total = sum(Decimal(str(e.get('tamanoMb', 0))) for e in existentes) + Decimal(str(data.get('tamanoMb') or 0))
    if total > MAX_MB:
        return f"Se supera el límite de {MAX_MB} MB por pre-registro"
    return None


def evidencias_de(codigo):
    return table.query(KeyConditionExpression=Key('codigoPreRegistro').eq(codigo)).get('Items', [])


def lambda_handler(event, context):
    try:
        # Extraer método y ruta desde HTTP API (v2 payload)
        http_context = event.get('requestContext', {}).get('http', {})
        http_method = http_context.get('method')

        # Rutas: /preregistros/{id}/evidencias[/{evidenciaId}]  ({id} = código del pre-registro)
        path_parameters = event.get('pathParameters') or {}
        codigo = (path_parameters.get('id') or '').upper()
        evidencia_id = path_parameters.get('evidenciaId')
        if not codigo:
            return error(400, "Falta el código del pre-registro en la ruta")

        # 1. LISTAR (GET /preregistros/{codigo}/evidencias)
        if http_method == 'GET' and not evidencia_id:
            return ok({"items": evidencias_de(codigo), "nextKey": None})

        # 2. BUSCAR POR ID (GET /preregistros/{codigo}/evidencias/{evidenciaId}) -> incluye URL de descarga
        elif http_method == 'GET' and evidencia_id:
            item = table.get_item(Key={'codigoPreRegistro': codigo, 'id': evidencia_id}).get('Item')
            if not item:
                return error(404, "Evidencia no encontrada")
            return ok({**item, "downloadUrl": url_descarga(item['s3Key'])})

        # 3. INSERTAR (POST /preregistros/{codigo}/evidencias) -> devuelve URL de subida
        elif http_method == 'POST' and not evidencia_id:
            data = leer_body(event)
            mensaje = validar(data, evidencias_de(codigo))
            if mensaje:
                return error(400, mensaje)
            nuevo_id = str(uuid.uuid4())
            ext = extension(data['nombreArchivo'])
            item = {
                "codigoPreRegistro": codigo,
                "id": nuevo_id,
                **solo_campos(data, CAMPOS),
                "esVideo": ext == 'mp4',
                "contentType": TIPOS[ext],
                "s3Key": f"evidencias/{codigo}/{nuevo_id}.{ext}",
                "creadoEn": get_timestamp()
            }
            table.put_item(Item=item)
            # La app debe hacer PUT del archivo a uploadUrl con el header Content-Type indicado.
            return ok({**item, "uploadUrl": url_subida(item['s3Key'], item['contentType'])}, 201)

        # 4. ACTUALIZAR (PUT /preregistros/{codigo}/evidencias/{evidenciaId}) -> solo metadatos
        elif http_method == 'PUT' and evidencia_id:
            existente = table.get_item(Key={'codigoPreRegistro': codigo, 'id': evidencia_id}).get('Item')
            if not existente:
                return error(404, "Evidencia no encontrada")
            data = leer_body(event)
            item = {
                **existente,
                **solo_campos(data, ('descripcion', 'validacion', 'tamanoMb')),
                "actualizadoEn": get_timestamp()
            }
            table.put_item(Item=item)
            return ok(item)

        # 5. ELIMINAR (DELETE /preregistros/{codigo}/evidencias/{evidenciaId}) -> borra metadatos y archivo
        elif http_method == 'DELETE' and evidencia_id:
            existente = table.get_item(Key={'codigoPreRegistro': codigo, 'id': evidencia_id}).get('Item')
            if existente:
                s3.delete_object(Bucket=BUCKET_NAME, Key=existente['s3Key'])
                table.delete_item(Key={'codigoPreRegistro': codigo, 'id': evidencia_id})
            return build_response(204)

        else:
            return error(400, "Ruta o método no soportado")

    except (ValueError, ArithmeticError, json.JSONDecodeError) as e:
        return error(400, f"Solicitud inválida: {e}")
    except Exception as e:
        print(f"ERROR {type(e).__name__}: {e}")
        return error(500, "Error interno del servidor")
