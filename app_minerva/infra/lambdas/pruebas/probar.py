import sys, os, json, importlib.util, time
sys.dont_write_bytecode = True  # no dejar __pycache__ dentro de las carpetas que se empaquetan
sys.path.insert(0, os.path.dirname(__file__))
import fake_boto3 as fb
# Uso: python3 infra/lambdas/pruebas/probar.py  (no requiere AWS ni boto3)
LAMBDAS = sys.argv[1] if len(sys.argv) > 1 else os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
fb.CLAVES.update({'t-usuarios': ['id'], 't-agencias': ['id'], 't-envios': ['guia'], 't-preregistros': ['codigo'],
                  't-recepciones': ['guia'], 't-cotizaciones': ['codigo'], 't-evidencias': ['codigoPreRegistro', 'id']})
fallos = []; total = 0

def cargar(nombre):
    os.environ['TABLE_NAME'] = f't-{nombre}'; os.environ['BUCKET_NAME'] = 'bucket-evidencias'
    spec = importlib.util.spec_from_file_location(nombre, f'{LAMBDAS}/{nombre}/app.py')
    m = importlib.util.module_from_spec(spec); spec.loader.exec_module(m); return m

def llamar(m, metodo, path_params=None, body=None, query=None, ruta=None):
    ev = {'requestContext': {'http': {'method': metodo}, 'routeKey': ruta or f'{metodo} /x'},
          'pathParameters': path_params, 'queryStringParameters': query,
          'body': json.dumps(body) if body is not None else None}
    r = m.lambda_handler(ev, None)
    return r['statusCode'], (json.loads(r['body']) if 'body' in r else None)

def check(desc, cond, extra=''):
    global total; total += 1
    print(('  OK   ' if cond else '  FALLA ') + desc + ('' if cond else f'  -> {extra}'))
    if not cond: fallos.append(desc)

persona = {'nombres': 'María Elena Valdivia', 'tipoDocumento': 'DNI', 'numeroDocumento': '48291035', 'telefono': '958123456'}
remit = {'nombres': 'Juan Ramos', 'tipoDocumento': 'DNI', 'numeroDocumento': '45892147', 'telefono': '987654321'}
lima = {'id': 'LIM-FIO', 'nombre': 'Agencia Fiori', 'ciudad': 'Lima'}
aqp = {'id': 'AQP-TER', 'nombre': 'Agencia Terminal Terrestre', 'ciudad': 'Arequipa'}
carga = {'tipoBulto': 'CAJA', 'descripcion': 'Repuestos', 'pesoKg': 4.8, 'largoCm': 30, 'anchoCm': 20, 'altoCm': 15}

print('== usuarios'); u = cargar('usuarios')
s, b = llamar(u, 'POST', body={'numeroDocumento': '45892189', 'correo': 'Carlos@Correo.com', 'nombres': 'Carlos Ramos', 'telefono': '987654321', 'clave': 'clave123'})
check('POST crea usuario 201', s == 201, b); uid = b['data']['id']
check('no devuelve hash ni salt', 'claveHash' not in b['data'] and 'claveSalt' not in b['data'])
check('guarda hash, no la clave en texto', 'clave' not in fb.TABLAS['t-usuarios'].items[(uid,)] and fb.TABLAS['t-usuarios'].items[(uid,)]['claveHash'])
check('correo en minúsculas', b['data']['correo'] == 'carlos@correo.com')
check('POST documento duplicado 409', llamar(u, 'POST', body={'numeroDocumento': '45892189', 'correo': 'otro@x.com', 'clave': 'clave123'})[0] == 409)
check('POST clave corta 400', llamar(u, 'POST', body={'numeroDocumento': '1', 'correo': 'a@b.com', 'clave': '123'})[0] == 400)
check('login por documento 200', llamar(u, 'POST', body={'usuario': '45892189', 'clave': 'clave123'}, ruta='POST /auth/login')[0] == 200)
check('login por correo 200', llamar(u, 'POST', body={'usuario': 'carlos@correo.com', 'clave': 'clave123', 'rol': 'CLIENTE'}, ruta='POST /auth/login')[0] == 200)
check('login clave incorrecta 401', llamar(u, 'POST', body={'usuario': '45892189', 'clave': 'malaclave'}, ruta='POST /auth/login')[0] == 401)
check('login rol incorrecto 401', llamar(u, 'POST', body={'usuario': '45892189', 'clave': 'clave123', 'rol': 'ASESOR'}, ruta='POST /auth/login')[0] == 401)
s, b = llamar(u, 'GET', query={'numeroDocumento': '45892189'}); check('GET ?numeroDocumento', s == 200 and len(b['data']['items']) == 1 and 'claveHash' not in b['data']['items'][0], b)
s, b = llamar(u, 'GET'); check('GET lista sin secretos', s == 200 and all('claveHash' not in i for i in b['data']['items']))
s, b = llamar(u, 'PUT', {'id': uid}, {'numeroDocumento': '45892189', 'correo': 'carlos@correo.com', 'nombres': 'Carlos R.'})
check('PUT sin clave conserva login', s == 200 and llamar(u, 'POST', body={'usuario': '45892189', 'clave': 'clave123'}, ruta='POST /auth/login')[0] == 200, b)
check('PUT id inexistente 404', llamar(u, 'PUT', {'id': 'nope'}, {'numeroDocumento': '1', 'correo': 'a@b.com'})[0] == 404)
check('GET id inexistente 404', llamar(u, 'GET', {'id': 'nope'})[0] == 404)
check('DELETE 204', llamar(u, 'DELETE', {'id': uid})[0] == 204 and llamar(u, 'GET', {'id': uid})[0] == 404)
check('JSON inválido 400', u.lambda_handler({'requestContext': {'http': {'method': 'POST'}}, 'body': '{malo'}, None)['statusCode'] == 400)
check('método no soportado 400', llamar(u, 'PATCH', {'id': 'x'})[0] == 400)

print('== agencias'); a = cargar('agencias')
s, b = llamar(a, 'POST', body={'id': 'lim-fio', 'nombre': 'Agencia Fiori', 'ciudad': 'Lima', 'departamento': 'Lima', 'direccion': 'Av. Mendiola', 'horario': 'L-S', 'etiqueta': ''})
check('POST 201 id en mayúsculas', s == 201 and b['data']['id'] == 'LIM-FIO', b)
check('omite campos vacíos', 'etiqueta' not in b['data'])
check('POST duplicado 409', llamar(a, 'POST', body={'id': 'LIM-FIO', 'nombre': 'x', 'ciudad': 'x', 'departamento': 'x', 'direccion': 'x'})[0] == 409)
llamar(a, 'POST', body={'id': 'AQP-TER', 'nombre': 'Terminal', 'ciudad': 'Arequipa', 'departamento': 'Arequipa', 'direccion': 'x'})
s, b = llamar(a, 'GET', query={'departamento': 'Arequipa'}); check('GET ?departamento', [i['id'] for i in b['data']['items']] == ['AQP-TER'], b)
s, b = llamar(a, 'GET', query={'limit': '1'}); check('paginación devuelve nextKey', b['data']['nextKey'] is not None, b)
s, b2 = llamar(a, 'GET', query={'limit': '1', 'nextKey': b['data']['nextKey']}); check('segunda página distinta', b2['data']['items'][0]['id'] != b['data']['items'][0]['id'], b2)
check('POST falta campo 400', llamar(a, 'POST', body={'nombre': 'x'})[0] == 400)
check('PUT inexistente 404', llamar(a, 'PUT', {'id': 'NOPE'}, {'nombre': 'x', 'ciudad': 'x', 'departamento': 'x', 'direccion': 'x'})[0] == 404)
check('PUT existente 200', llamar(a, 'PUT', {'id': 'LIM-FIO'}, {'nombre': 'Fiori', 'ciudad': 'Lima', 'departamento': 'Lima', 'direccion': 'x'})[0] == 200)

print('== envios'); e = cargar('envios')
env = {'origen': lima, 'destino': aqp, 'remitente': remit, 'destinatario': persona, 'carga': carga, 'monto': 38.5, 'progreso': 0.68, 'codigoPreRegistro': 'MVS-7K4P2Q',
       'eventos': [{'titulo': 'Recepcionado', 'estado': 'COMPLETADO'}], 'rastreo': {'velocidadKmh': 64, 'progreso': 0.72}}
s, b = llamar(e, 'POST', body=env); check('POST 201 con decimales anidados', s == 201, b); guia = b['data']['guia']
check('guía formato GRT-001-XXXXXXX', guia.startswith('GRT-001-') and len(guia) == 15, guia)
check('atributos de índice', b['data']['remitenteDocumento'] == '45892147' and b['data']['destinatarioDocumento'] == '48291035')
check('estado por defecto RECEPCIONADO y pin', b['data']['estado'] == 'RECEPCIONADO' and len(b['data']['pinRetiro']) == 4)
check('decimal serializa como número', b['data']['monto'] == 38.5 and b['data']['rastreo']['velocidadKmh'] == 64)
check('GET por guía en minúsculas', llamar(e, 'GET', {'id': guia.lower()})[0] == 200)
s, b = llamar(e, 'GET', query={'remitenteDocumento': '45892147'}); check('GET ?remitenteDocumento', len(b['data']['items']) == 1)
s, b = llamar(e, 'GET', query={'codigoPreRegistro': 'mvs-7k4p2q'}); check('GET ?codigoPreRegistro', len(b['data']['items']) == 1 and b['data']['items'][0]['guia'] == guia, b)
s, b = llamar(e, 'PUT', {'id': guia}, {**env, 'estado': 'EN_TRANSITO'}); check('PUT cambia estado y conserva fecha', s == 200 and b['data']['estado'] == 'EN_TRANSITO' and b['data']['fechaRegistro'], b)
check('PUT estado inválido 400', llamar(e, 'PUT', {'id': guia}, {**env, 'estado': 'PERDIDO'})[0] == 400)
check('POST sin destinatario 400', llamar(e, 'POST', body={'origen': lima})[0] == 400)
check('GET guía inexistente 404', llamar(e, 'GET', {'id': 'GRT-999'})[0] == 404)

print('== preregistros'); p = cargar('preregistros')
pre = {'origen': lima, 'destino': aqp, 'remitente': remit, 'destinatario': persona, 'carga': carga, 'montoEstimado': 42, 'modalidadPago': 'PAGO_DESTINO'}
s, b = llamar(p, 'POST', body=pre); check('POST 201', s == 201, b); cod = b['data']['codigo']
check('código MVS-XXXXXX sin 0/O/1/I', cod.startswith('MVS-') and len(cod) == 10 and not set(cod[4:]) & set('01OI'), cod)
check('expiraEn = +24h', abs(b['data']['expiraEn'] - (int(time.time()) + 86400)) < 5)
check('estado PRE_REGISTRADO', b['data']['estado'] == 'PRE_REGISTRADO')
check('GET por código', llamar(p, 'GET', {'id': cod.lower()})[0] == 200)
fb.TABLAS['t-preregistros'].items[(cod,)]['expiraEn'] = int(time.time()) - 1
check('GET vencido 404 aunque TTL no lo borró', llamar(p, 'GET', {'id': cod})[0] == 404)
check('lista excluye vencidos', llamar(p, 'GET')[1]['data']['items'] == [])
check('modalidad inválida 400', llamar(p, 'POST', body={**pre, 'modalidadPago': 'TARJETA'})[0] == 400)
s, b = llamar(p, 'POST', body=pre); cod2 = b['data']['codigo']
s, b = llamar(p, 'PUT', {'id': cod2}, {**pre, 'estado': 'RECEPCIONADO'}); check('PUT conserva expiración', s == 200 and b['data']['estado'] == 'RECEPCIONADO' and b['data']['expiraEn'], b)

print('== recepciones'); rc = cargar('recepciones')
rec = {'codigoPreRegistro': 'mvs-7k4p2q', 'origen': lima, 'destino': aqp, 'pesoVerificadoKg': 4.8, 'fleteCobrado': 44.5, 'formaPago': 'Efectivo'}
s, b = llamar(rc, 'POST', body=rec); check('POST 201', s == 201, b); g = b['data']['guia']
check('agenciaOrigenId y código normalizados', b['data']['agenciaOrigenId'] == 'LIM-FIO' and b['data']['codigoPreRegistro'] == 'MVS-7K4P2Q')
hoy = b['data']['fechaHora'][:10]
s, b = llamar(rc, 'GET', query={'agenciaOrigenId': 'lim-fio', 'fecha': hoy}); check('GET ?agenciaOrigenId&fecha (resumen)', len(b['data']['items']) == 1, b)
s, b = llamar(rc, 'GET', query={'agenciaOrigenId': 'LIM-FIO', 'fecha': '1999-01-01'}); check('fecha sin datos -> vacío', b['data']['items'] == [])
check('peso 0 -> 400', llamar(rc, 'POST', body={**rec, 'pesoVerificadoKg': 0})[0] == 400)
check('PUT 200', llamar(rc, 'PUT', {'id': g}, {**rec, 'pesoVerificadoKg': 5.1})[0] == 200)

print('== cotizaciones'); c = cargar('cotizaciones')
s, b = llamar(c, 'POST', body={'origen': lima, 'destino': aqp, 'pesoKg': 5.0, 'largoCm': 35, 'anchoCm': 25, 'altoCm': 20, 'total': 1})
d = b['data'] if b else {}
check('POST 201 calcula tarifa', s == 201 and d['pesoFacturableKg'] == 5 and d['fleteBase'] == 42 and d['seguro'] == 6.5 and d['total'] == 48.5, b)
check('ignora total enviado por el cliente', d.get('total') == 48.5)
s, b = llamar(c, 'POST', body={'origen': lima, 'destino': aqp, 'pesoKg': 1, 'largoCm': 50, 'anchoCm': 40, 'altoCm': 30})
check('usa peso volumétrico si es mayor', b['data']['pesoFacturableKg'] == 12 and b['data']['total'] == 90.5, b)
check('mismo origen y destino 400', llamar(c, 'POST', body={'origen': lima, 'destino': lima, 'pesoKg': 1})[0] == 400)
check('peso texto inválido 400', llamar(c, 'POST', body={'origen': lima, 'destino': aqp, 'pesoKg': 'abc'})[0] == 400)
cod = d['codigo']; s, b = llamar(c, 'PUT', {'id': cod}, {'origen': lima, 'destino': aqp, 'pesoKg': 10})
check('PUT recalcula', s == 200 and b['data']['total'] == 78.5, b)

print('== evidencias'); ev = cargar('evidencias')
s, b = llamar(ev, 'POST', {'id': 'mvs-7k4p2q'}, {'nombreArchivo': 'IMG_01.JPG', 'tamanoMb': 1.2, 'descripcion': 'Frente'})
check('POST 201 con uploadUrl', s == 201 and 'uploadUrl' in b['data'] and 'op=put_object' in b['data']['uploadUrl'], b)
eid = b['data']['id']; check('s3Key y contentType', b['data']['s3Key'] == f'evidencias/MVS-7K4P2Q/{eid}.jpg' and b['data']['contentType'] == 'image/jpeg', b)
for n in (2, 3): llamar(ev, 'POST', {'id': 'MVS-7K4P2Q'}, {'nombreArchivo': f'IMG_0{n}.png', 'tamanoMb': 1})
check('4ª foto 400', llamar(ev, 'POST', {'id': 'MVS-7K4P2Q'}, {'nombreArchivo': 'IMG_04.jpg', 'tamanoMb': 1})[0] == 400)
check('video permitido', llamar(ev, 'POST', {'id': 'MVS-7K4P2Q'}, {'nombreArchivo': 'VID.mp4', 'tamanoMb': 6})[0] == 201)
check('2º video 400', llamar(ev, 'POST', {'id': 'MVS-7K4P2Q'}, {'nombreArchivo': 'VID2.mp4', 'tamanoMb': 1})[0] == 400)
check('extensión no permitida 400', llamar(ev, 'POST', {'id': 'OTRO'}, {'nombreArchivo': 'virus.exe'})[0] == 400)
check('límite 25 MB 400', llamar(ev, 'POST', {'id': 'OTRO'}, {'nombreArchivo': 'a.mp4', 'tamanoMb': 26})[0] == 400)
s, b = llamar(ev, 'GET', {'id': 'MVS-7K4P2Q'}); check('GET lista 4', len(b['data']['items']) == 4, b)
s, b = llamar(ev, 'GET', {'id': 'MVS-7K4P2Q', 'evidenciaId': eid}); check('GET uno con downloadUrl', 'op=get_object' in b['data']['downloadUrl'])
s, b = llamar(ev, 'PUT', {'id': 'MVS-7K4P2Q', 'evidenciaId': eid}, {'descripcion': 'Nueva', 's3Key': 'hack'}); check('PUT no deja cambiar s3Key', b['data']['s3Key'].startswith('evidencias/MVS-7K4P2Q/') and b['data']['descripcion'] == 'Nueva', b)
check('DELETE borra item y archivo', llamar(ev, 'DELETE', {'id': 'MVS-7K4P2Q', 'evidenciaId': eid})[0] == 204 and fb.S3_FAKE.borrados[-1].endswith(eid + '.jpg'))
check('sin código en ruta 400', llamar(ev, 'GET', {})[0] == 400)

print(f'\n{total - len(fallos)}/{total} pruebas OK'); sys.exit(1 if fallos else 0)
