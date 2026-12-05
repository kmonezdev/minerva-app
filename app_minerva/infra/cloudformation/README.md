# Infraestructura – DynamoDB y S3 (Expreso Marvisur / app_minerva)

`dynamodb-tables.yaml` crea una tabla DynamoDB por cada entidad persistente de la capa de datos
(`app/src/main/java/com/movil/app_minerva/data/remote/dto`).

| Tabla (`{proyecto}-{entorno}-…`) | Clave | Índices | DTO |
|---|---|---|---|
| `usuarios` | `id` | `DocumentoIndex` (numeroDocumento), `CorreoIndex` (correo) | `UsuarioDto` |
| `agencias` | `id` | `DepartamentoIndex` (departamento + nombre) | `AgenciaDto` |
| `envios` | `guia` | `RemitenteFechaIndex`, `DestinatarioFechaIndex`, `PreRegistroIndex` + Stream | `EnvioDto` |
| `preregistros` | `codigo` | `RemitenteFechaIndex`, TTL `expiraEn` (24 h) | `PreRegistroDto` |
| `recepciones` | `guia` | `PreRegistroIndex`, `AgenciaFechaIndex` | `RecepcionDto` |
| `cotizaciones` | `codigo` | TTL `expiraEn` | `CotizacionDto` |
| `evidencias` | `codigoPreRegistro` + `id` | — | `EvidenciaDto` |

Sin tabla propia:
- `PersonaDto`, `CargaDto`, `EventoDto`, `RastreoDto`, `PuntoControlDto` → atributos anidados (Map/List) del envío o pre-registro.
- `ResumenAgenciaDto` → se calcula consultando `recepciones` por `AgenciaFechaIndex`.
- `ApiResponseDto` y los `*RequestDto` → solo viajan por la API.

Atributos planos que la API debe escribir para que funcionen los índices:
`remitenteDocumento`, `destinatarioDocumento`, `fechaRegistro` / `generadoEn` / `fechaHora` (ISO-8601),
`agenciaOrigenId` y `expiraEn` (epoch en segundos).

## Desplegar

```bash
aws cloudformation deploy --template-file infra/cloudformation/dynamodb-tables.yaml --stack-name minerva-dev-datos --parameter-overrides Proyecto=minerva Entorno=dev
```

## Cargar las agencias iniciales

`seed-agencias.json` apunta a la tabla `minerva-dev-agencias`; cambia el nombre si usas otro proyecto o entorno.

```bash
aws dynamodb batch-write-item --request-items file://infra/cloudformation/seed-agencias.json
```

## Notas

- Facturación bajo demanda (`PAY_PER_REQUEST`) y cifrado en reposo en todas las tablas.
- En `prod` se activan la protección contra borrado y la recuperación a un punto en el tiempo (PITR).
- Todas las tablas usan `DeletionPolicy: Retain`: borrar el stack **no** elimina los datos.

## API y funciones Lambda (`api-lambdas.yaml`)

Una función Lambda (Python 3.14, arm64) por tabla, publicadas en una API HTTP (API Gateway v2).
El código está en `infra/lambdas/<tabla>/app.py`. Este stack importa tablas y bucket del stack de datos,
así que **despliégalo después** de `dynamodb-tables.yaml`.

| Función | Rutas | Filtros / notas |
|---|---|---|
| `usuarios` | `/usuarios`, `/usuarios/{id}`, `POST /auth/login` | `?numeroDocumento=`, `?correo=`; la contraseña se guarda con hash PBKDF2 |
| `agencias` | `/agencias`, `/agencias/{id}` | `?departamento=` |
| `envios` | `/envios`, `/envios/{guia}` | `?remitenteDocumento=`, `?destinatarioDocumento=`, `?codigoPreRegistro=` |
| `preregistros` | `/preregistros`, `/preregistros/{codigo}` | `?remitenteDocumento=`; vence a las 24 h |
| `recepciones` | `/recepciones`, `/recepciones/{guia}` | `?codigoPreRegistro=`, `?agenciaOrigenId=LIM-FIO&fecha=2026-12-05` |
| `cotizaciones` | `/cotizaciones`, `/cotizaciones/{codigo}` | calcula flete, seguro y total en el servidor |
| `evidencias` | `/preregistros/{codigo}/evidencias[/{id}]` | `POST` devuelve `uploadUrl`; `GET` de uno devuelve `downloadUrl` |

Las listas devuelven `{"items": [...], "nextKey": ...}` y aceptan `?limit=` y `?nextKey=` para paginar.

### Rutas de la API Gateway (36)

Cada operación tiene su propia ruta en la API HTTP; un método no listado responde `404` sin invocar la Lambda.

| Recurso | Listar | Crear | Buscar | Actualizar | Eliminar |
|---|---|---|---|---|---|
| Usuarios | `GET /usuarios` | `POST /usuarios` | `GET /usuarios/{id}` | `PUT /usuarios/{id}` | `DELETE /usuarios/{id}` |
| Agencias | `GET /agencias` | `POST /agencias` | `GET /agencias/{id}` | `PUT /agencias/{id}` | `DELETE /agencias/{id}` |
| Envíos | `GET /envios` | `POST /envios` | `GET /envios/{guia}` | `PUT /envios/{guia}` | `DELETE /envios/{guia}` |
| Pre-registros | `GET /preregistros` | `POST /preregistros` | `GET /preregistros/{codigo}` | `PUT /preregistros/{codigo}` | `DELETE /preregistros/{codigo}` |
| Recepciones | `GET /recepciones` | `POST /recepciones` | `GET /recepciones/{guia}` | `PUT /recepciones/{guia}` | `DELETE /recepciones/{guia}` |
| Cotizaciones | `GET /cotizaciones` | `POST /cotizaciones` | `GET /cotizaciones/{codigo}` | `PUT /cotizaciones/{codigo}` | `DELETE /cotizaciones/{codigo}` |
| Evidencias | `GET /preregistros/{codigo}/evidencias` | `POST /preregistros/{codigo}/evidencias` | `GET …/evidencias/{evidenciaId}` | `PUT …/evidencias/{evidenciaId}` | `DELETE …/evidencias/{evidenciaId}` |

Más `POST /auth/login` (función `usuarios`). En la plantilla, el parámetro de ruta se llama `{id}` en todas
(API Gateway no permite nombres distintos en la misma posición, p. ej. `/preregistros/{id}` y `/preregistros/{codigo}/…`).

### Desplegar la API

0. Permisos: además de CloudFormation, DynamoDB y S3, el usuario que despliega necesita crear roles IAM,
   funciones Lambda, la API y grupos de logs. Agrégale como política en línea el contenido de
   `infra/iam/minerva-deploy-api-policy.json` (limitada a recursos `minerva-*`). Debe hacerlo un usuario
   administrador: `minerva-deploy` no puede darse permisos a sí mismo.

1. Crea (una sola vez) un bucket donde CloudFormation subirá el código de las funciones:

```bash
aws s3 mb s3://minerva-artefactos-$(aws sts get-caller-identity --query Account --output text)
```

2. Empaqueta (sube el código y genera `api-lambdas.packaged.yaml`), desde `infra/cloudformation`:

```bash
aws cloudformation package --template-file api-lambdas.yaml --s3-bucket minerva-artefactos-$(aws sts get-caller-identity --query Account --output text) --output-template-file api-lambdas.packaged.yaml
```

3. Despliega la plantilla empaquetada (`CAPABILITY_IAM` porque crea roles):

```bash
aws cloudformation deploy --template-file api-lambdas.packaged.yaml --stack-name minerva-dev-api --capabilities CAPABILITY_IAM --parameter-overrides Proyecto=minerva Entorno=dev DatosStackName=minerva-dev-datos
```

4. Obtén la URL de la API:

```bash
aws cloudformation describe-stacks --stack-name minerva-dev-api --query "Stacks[0].Outputs[?OutputKey=='ApiUrl'].OutputValue" --output text
```

5. Prueba:

```bash
curl "$(aws cloudformation describe-stacks --stack-name minerva-dev-api --query "Stacks[0].Outputs[?OutputKey=='ApiUrl'].OutputValue" --output text)/agencias?departamento=Lima"
```

Cada vez que cambies el código de una función, repite los pasos 2 y 3.

### Probar las funciones sin AWS

`infra/lambdas/pruebas/` simula DynamoDB y S3 en memoria (no necesita boto3 ni credenciales):

```bash
python3 infra/lambdas/pruebas/probar.py
```

### Importante

- La API **no tiene autenticación**: cualquiera con la URL puede leer y modificar datos.
  Úsala solo para desarrollo; antes de producción agrega un autorizador JWT (por ejemplo, Cognito).
- Hay un límite de 100 solicitudes/s (ráfaga de 50) en el stage para frenar abusos.
- Ante un error interno la API responde `500` sin detalles; el detalle queda en CloudWatch Logs
  (`/aws/lambda/minerva-dev-<tabla>`, 14 días).

## Bucket S3 de evidencias

La plantilla también crea `{proyecto}-{entorno}-evidencias-{idCuenta}` para las fotos y videos.
La tabla `evidencias` guarda los metadatos y la ruta del archivo en el atributo `s3Key`,
con el formato `evidencias/{codigoPreRegistro}/{id}.{jpg|png|mp4}`.

- Privado: acceso público bloqueado y sin ACL (`BucketOwnerEnforced`).
- La app sube y descarga con URLs prefirmadas que genera el backend (no lleva credenciales de AWS).
- Cifrado SSE-S3 y política que rechaza cualquier acceso sin HTTPS.
- Ciclo de vida: las evidencias pasan a Standard-IA a los `DiasHastaAccesoInfrecuente` días (90 por defecto),
  las subidas incompletas se borran al día y, en `prod`, las versiones anteriores a los 30 días.
- Versionado activo solo en `prod`.
- Sin CORS: la app es nativa y no lo necesita. Si se agrega un portal web, habrá que configurarlo.
