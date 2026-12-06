"""
Prueba de contrato app <-> Lambdas (paso 2 de 3). Ver app/src/test/.../ContratoApiTest.kt.

Lee app/build/contrato/solicitudes.json (JSON generado por la app), lo envía a las Lambdas con
DynamoDB/S3 simulados y guarda sus respuestas en app/build/contrato/respuestas.json.

Uso (desde la raíz del proyecto):  python3 infra/lambdas/pruebas/contrato.py
"""
import importlib.util
import json
import os
import sys

sys.dont_write_bytecode = True
AQUI = os.path.dirname(os.path.abspath(__file__))
RAIZ = os.path.abspath(os.path.join(AQUI, '..', '..', '..'))
sys.path.insert(0, AQUI)
import fake_boto3 as fb  # noqa: E402

fb.CLAVES.update({f't-{t}': k for t, k in {
    'usuarios': ['id'], 'agencias': ['id'], 'envios': ['guia'], 'preregistros': ['codigo'],
    'recepciones': ['guia'], 'cotizaciones': ['codigo'], 'evidencias': ['codigoPreRegistro', 'id']}.items()})


def cargar(nombre):
    os.environ['TABLE_NAME'] = f't-{nombre}'
    os.environ['BUCKET_NAME'] = 'bucket-evidencias'
    spec = importlib.util.spec_from_file_location(nombre, os.path.join(AQUI, '..', nombre, 'app.py'))
    modulo = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(modulo)
    return modulo


def llamar(modulo, ruta, body=None, path=None, query=None):
    metodo = ruta.split(' ')[0]
    evento = {'requestContext': {'http': {'method': metodo}, 'routeKey': ruta},
              'pathParameters': path, 'queryStringParameters': query,
              'body': json.dumps(body) if body is not None else None}
    respuesta = modulo.lambda_handler(evento, None)
    cuerpo = json.loads(respuesta['body']) if 'body' in respuesta else None
    estado = respuesta['statusCode']
    print(f"  {estado}  {ruta:42} {'' if estado < 400 else cuerpo.get('message')}")
    return cuerpo


sol = json.load(open(os.path.join(RAIZ, 'app', 'build', 'contrato', 'solicitudes.json')))
usuarios, agencias, envios, pre, rec, cot, evid = (cargar(n) for n in (
    'usuarios', 'agencias', 'envios', 'preregistros', 'recepciones', 'cotizaciones', 'evidencias'))

r = {}
r['registro'] = llamar(usuarios, 'POST /usuarios', sol['registro'])
r['login'] = llamar(usuarios, 'POST /auth/login', sol['login'])
llamar(agencias, 'POST /agencias', {'id': 'LIM-FIO', 'nombre': 'Agencia Fiori', 'ciudad': 'Lima', 'departamento': 'Lima', 'direccion': 'x'})
r['agencias'] = llamar(agencias, 'GET /agencias', query={'departamento': 'Lima'})
r['cotizacion'] = llamar(cot, 'POST /cotizaciones', sol['cotizacion'])
r['preregistro'] = llamar(pre, 'POST /preregistros', sol['preregistro'])
codigo = r['preregistro']['data']['codigo']
r['recepcion'] = llamar(rec, 'POST /recepciones', {**sol['recepcion'], 'codigoPreRegistro': codigo})
envio = {**sol['envio'], 'guia': r['recepcion']['data']['guia'], 'codigoPreRegistro': codigo}
r['envio'] = llamar(envios, 'POST /envios', envio)
despacho = {**sol['envioActualizado'], 'guia': envio['guia'], 'codigoPreRegistro': codigo, 'pinRetiro': None}
r['envioDespachado'] = llamar(envios, 'PUT /envios/{id}', despacho, {'id': envio['guia']})
r['misEnvios'] = llamar(envios, 'GET /envios', query={'remitenteDocumento': sol['envio']['remitente']['numeroDocumento']})
r['preregistroActualizado'] = llamar(pre, 'PUT /preregistros/{id}', sol['preregistroActualizado'], {'id': codigo})
r['evidencia'] = llamar(evid, 'POST /preregistros/{id}/evidencias', sol['evidencia'], {'id': codigo})
r['evidencias'] = llamar(evid, 'GET /preregistros/{id}/evidencias', path={'id': codigo})

json.dump(r, open(os.path.join(RAIZ, 'app', 'build', 'contrato', 'respuestas.json'), 'w'), ensure_ascii=False)
fallidas = [k for k, v in r.items() if not (v or {}).get('success')]
print('Respuestas guardadas.' if not fallidas else f'Fallaron: {fallidas}')
sys.exit(1 if fallidas else 0)
