# Infraestructura AWS – Expreso Marvisur (app_minerva)

Toda la infraestructura del backend se crea con dos plantillas de CloudFormation:

| Plantilla | Stack | Crea |
|---|---|---|
| `dynamodb-tables.yaml` | `minerva-dev-datos` | 7 tablas DynamoDB y el bucket S3 de evidencias |
| `api-lambdas.yaml` | `minerva-dev-api` | 7 funciones Lambda (Python 3.14), sus roles IAM, logs y la API HTTP (API Gateway) con 36 rutas |

El stack de la API **importa** tablas y bucket del stack de datos, por eso se instalan en ese orden.

```
App Android ──HTTPS──▶ API Gateway (HTTP API) ──▶ Lambda por tabla ──▶ DynamoDB
                                                        └─ evidencias ──▶ S3 (URLs prefirmadas)
```

---

## Instalación paso a paso

Todos los comandos se ejecutan desde la **raíz del proyecto** (`app_minerva/`), en una misma terminal
(los pasos 3 y siguientes usan variables definidas en el paso 3).

### Paso 0 – Requisitos

- Una cuenta de AWS y acceso a la consola con un usuario administrador (o el usuario raíz) para el paso 1.
- AWS CLI v2. Comprueba que esté instalado:

```bash
aws --version
```

- Opcional: Python 3, para correr las pruebas locales de las Lambdas (paso 8).

### Paso 1 – Crear el usuario IAM que desplegará

No uses el usuario raíz para desplegar. Crea un usuario dedicado, `minerva-deploy`, desde la consola de AWS:

1. **IAM → Users → Create user** → nombre `minerva-deploy`.
2. **Permissions → Attach policies directly** y marca:
   - `AWSCloudFormationFullAccess`
   - `AmazonDynamoDBFullAccess`
   - `AmazonS3FullAccess`
3. Crea el usuario. Luego, en el usuario: **Add permissions → Create inline policy → JSON**,
   pega el contenido de [`infra/iam/minerva-deploy-api-policy.json`](../iam/minerva-deploy-api-policy.json)
   y guárdala como `minerva-deploy-api`. Permite crear los roles IAM, las Lambdas, la API y los logs,
   **solo** para recursos cuyo nombre empieza por `minerva-`.
4. En **Security credentials → Create access key**, elige **Command Line Interface (CLI)**
   y descarga el `.csv`. La *Secret access key* solo se muestra una vez.

> Sin la política del punto 3, el stack de la API falla con
> `not authorized to perform: iam:CreateRole`.

### Paso 2 – Configurar la CLI con ese usuario

Guarda las claves en un perfil propio (región `us-east-1`, formato `json`):

```bash
aws configure --profile minerva
```

Actívalo en la terminal y desactiva el paginador (evita la pantalla `(END)`):

```bash
export AWS_PROFILE=minerva AWS_PAGER=""
```

Verifica que estás conectado como `minerva-deploy`:

```bash
aws sts get-caller-identity
```

### Paso 3 – Definir las variables de la instalación

```bash
export PROYECTO=minerva ENTORNO=dev
```

```bash
export CUENTA=$(aws sts get-caller-identity --query Account --output text)
```

`ENTORNO` puede ser `dev`, `qa` o `prod`. Si cambias `PROYECTO`, ajusta también el prefijo `minerva-*`
de la política del paso 1.

### Paso 4 – Validar las plantillas

```bash
aws cloudformation validate-template --template-body file://infra/cloudformation/dynamodb-tables.yaml
```

```bash
aws cloudformation validate-template --template-body file://infra/cloudformation/api-lambdas.yaml
```

Cada uno debe responder con un JSON que lista los parámetros. (`--template-body` necesita el prefijo `file://`.)

### Paso 5 – Crear las tablas DynamoDB y el bucket S3

```bash
aws cloudformation deploy --template-file infra/cloudformation/dynamodb-tables.yaml --stack-name $PROYECTO-$ENTORNO-datos --parameter-overrides Proyecto=$PROYECTO Entorno=$ENTORNO
```

Tarda 1–2 minutos y termina con `Successfully created/updated stack`. Revisa lo creado:

```bash
aws cloudformation describe-stacks --stack-name $PROYECTO-$ENTORNO-datos --query "Stacks[0].Outputs" --output table
```

### Paso 6 – Cargar las agencias iniciales

`seed-agencias.json` trae las 9 agencias de la app. El comando ajusta el nombre de la tabla a tu proyecto y entorno:

```bash
aws dynamodb batch-write-item --request-items "$(sed "s/minerva-dev-agencias/$PROYECTO-$ENTORNO-agencias/" infra/cloudformation/seed-agencias.json)"
```

Debe responder `"UnprocessedItems": {}`. Comprueba que son 9:

```bash
aws dynamodb scan --table-name $PROYECTO-$ENTORNO-agencias --select COUNT
```

Se puede repetir sin duplicar datos (sobrescribe las mismas agencias).

### Paso 7 – Crear el bucket de artefactos (una sola vez)

CloudFormation necesita un bucket donde subir el código de las Lambdas:

```bash
aws s3 mb s3://$PROYECTO-artefactos-$CUENTA
```

Si responde `BucketAlreadyOwnedByYou`, ya existe: continúa.

### Paso 8 – (Opcional) Probar las Lambdas en local

Simula DynamoDB y S3 en memoria; no usa AWS:

```bash
python3 infra/lambdas/pruebas/probar.py
```

Debe terminar con `72/72 pruebas OK`.

### Paso 9 – Empaquetar las funciones Lambda

Comprime cada carpeta de `infra/lambdas/`, la sube al bucket del paso 7 y genera
`api-lambdas.packaged.yaml` (no lo subas a git: está en `.gitignore`):

```bash
aws cloudformation package --template-file infra/cloudformation/api-lambdas.yaml --s3-bucket $PROYECTO-artefactos-$CUENTA --output-template-file infra/cloudformation/api-lambdas.packaged.yaml
```

### Paso 10 – Desplegar las Lambdas y la API Gateway

`CAPABILITY_IAM` es obligatorio porque la plantilla crea roles IAM:

```bash
aws cloudformation deploy --template-file infra/cloudformation/api-lambdas.packaged.yaml --stack-name $PROYECTO-$ENTORNO-api --capabilities CAPABILITY_IAM --parameter-overrides Proyecto=$PROYECTO Entorno=$ENTORNO DatosStackName=$PROYECTO-$ENTORNO-datos
```

El nombre del stack debe empezar por `minerva`: los roles se nombran a partir de él y la política
del paso 1 solo permite roles `minerva-*`.

### Paso 11 – Obtener la URL de la API y probarla

```bash
export API_URL=$(aws cloudformation describe-stacks --stack-name $PROYECTO-$ENTORNO-api --query "Stacks[0].Outputs[?OutputKey=='ApiUrl'].OutputValue" --output text)
```

```bash
echo $API_URL
```

```bash
curl "$API_URL/agencias?departamento=Lima"
```

Debe responder `{"success": true, "data": {"items": [ … 3 agencias de Lima … ]}}`.

### Paso 12 – Crear el usuario asesor

Desde la app solo se registran **clientes**. Crea el asesor de ventanilla con la API
(cambia la clave por una propia, mínimo 6 caracteres):

```bash
curl -X POST "$API_URL/usuarios" -H "Content-Type: application/json" -d '{"nombres":"Miguel Paredes","tipoDocumento":"DNI","numeroDocumento":"40921188","correo":"asesor@marvisur.pe","telefono":"999111222","clave":"CAMBIA-ESTA-CLAVE","rol":"ASESOR","agencia":"Terminal Fiori - Lima","ventanilla":"Ventanilla 04","codigoAsesor":"#4092"}'
```

En la app, entra con la pestaña **Asesor de Agencia**, el DNI `40921188` y esa clave.

### Paso 13 – Conectar la app Android

En `app/src/main/java/com/movil/app_minerva/di/NetworkModule.kt`, pon la URL del paso 11
**con la barra final** (Retrofit la exige):

```kotlin
private const val OPERACIONES_BASE_URL = "https://xxxxxxxxxx.execute-api.us-east-1.amazonaws.com/"
```

Vuelve a compilar e instalar la app. Regístrate como cliente desde la app y prueba el flujo:
pre-registro → validación del asesor → seguimiento.

---

## Mantenimiento

### Actualizar

| Cambiaste… | Repite |
|---|---|
| `dynamodb-tables.yaml` | Paso 5 |
| El código de una Lambda (`infra/lambdas/…`) o `api-lambdas.yaml` | Pasos 9 y 10 |
| Las agencias de `seed-agencias.json` | Paso 6 |

CloudFormation aplica solo las diferencias; la URL de la API no cambia al actualizar.

### Instalar otro entorno (por ejemplo, producción)

Repite desde el paso 3 con `ENTORNO=prod`. Se crean stacks, tablas, bucket y API independientes
(`minerva-prod-*`, con otra URL). En `prod` se activan la protección contra borrado, PITR y el versionado de S3.

### Ver los logs de una Lambda

```bash
aws logs tail /aws/lambda/$PROYECTO-$ENTORNO-envios --since 1h
```

### Desinstalar

1. Borra el stack de la API (no tiene datos):

```bash
aws cloudformation delete-stack --stack-name $PROYECTO-$ENTORNO-api
```

```bash
aws cloudformation wait stack-delete-complete --stack-name $PROYECTO-$ENTORNO-api
```

2. Borra el stack de datos:

```bash
aws cloudformation delete-stack --stack-name $PROYECTO-$ENTORNO-datos
```

3. Por `DeletionPolicy: Retain`, **las tablas y el bucket siguen existiendo con sus datos** después del paso 2.
   Si de verdad quieres eliminarlos (es irreversible), hazlo desde las consolas de DynamoDB y S3
   (el bucket debe vaciarse antes). En `prod`, desactiva primero la protección contra borrado de cada tabla.

---

## Solución de problemas

| Error | Causa | Solución |
|---|---|---|
| `Template format error: unsupported structure` | Falta `file://` en `--template-body` | Usa `--template-body file://ruta.yaml` |
| `not authorized to perform: iam:CreateRole` | Falta la política en línea del paso 1 | Agrégala con un usuario administrador |
| `AccessDenied` en otros servicios | Faltan políticas administradas del paso 1 | Revisa las tres políticas `…FullAccess` |
| Stack en `ROLLBACK_COMPLETE` | Falló la primera creación | Lee el motivo (comando abajo), borra el stack y repite el paso |
| `No export named minerva-dev-datos-…` | El stack de datos no existe o tiene otro nombre | Haz el paso 5 antes del 10, con el mismo `PROYECTO`/`ENTORNO` |
| `Table already exists` / `BucketAlreadyExists` | Quedaron recursos de una instalación anterior (`Retain`) | Bórralos a mano o usa otro `PROYECTO` |
| `python3.14` no válido como runtime | El runtime no está disponible en la región | Cambia `Runtime: python3.14` por `python3.13` en `api-lambdas.yaml` y repite 9–10 |
| La app muestra "Sin conexión con el servidor" | URL incorrecta o sin `/` final | Revisa el paso 13 |

Para ver por qué falló un stack:

```bash
aws cloudformation describe-stack-events --stack-name $PROYECTO-$ENTORNO-api --query "StackEvents[?contains(ResourceStatus,'FAILED')].[LogicalResourceId,ResourceStatusReason]" --output text
```

## Costos

Todo se cobra por uso: DynamoDB bajo demanda, Lambda por invocación y API Gateway por solicitud.
Sin tráfico, el costo es prácticamente cero y entra en la capa gratuita de AWS.
Solo el almacenamiento en DynamoDB y S3 genera un costo mínimo constante.

---

## Referencia

### Tablas DynamoDB (`dynamodb-tables.yaml`)

Una tabla por cada entidad persistente de la capa de datos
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
- El resumen de la agencia del asesor → se calcula a partir de `recepciones` y `envios`.
- `ApiResponseDto`, `ListaDto` y los `*RequestDto` → solo viajan por la API.

Atributos planos que escriben las Lambdas para que funcionen los índices:
`remitenteDocumento`, `destinatarioDocumento`, `fechaRegistro` / `generadoEn` / `fechaHora` (ISO-8601),
`agenciaOrigenId` y `expiraEn` (epoch en segundos).

- Facturación bajo demanda (`PAY_PER_REQUEST`) y cifrado en reposo en todas las tablas.
- En `prod` se activan la protección contra borrado y la recuperación a un punto en el tiempo (PITR).
- Todas las tablas usan `DeletionPolicy: Retain`: borrar el stack **no** elimina los datos.

### Bucket S3 de evidencias

`{proyecto}-{entorno}-evidencias-{idCuenta}` guarda las fotos y videos. La tabla `evidencias` guarda los
metadatos y la ruta del archivo en `s3Key`, con el formato `evidencias/{codigoPreRegistro}/{id}.{jpg|png|mp4}`.

- Privado: acceso público bloqueado y sin ACL (`BucketOwnerEnforced`).
- La app sube y descarga con URLs prefirmadas que genera la Lambda (no lleva credenciales de AWS).
- Cifrado SSE-S3 y política que rechaza cualquier acceso sin HTTPS.
- Ciclo de vida: las evidencias pasan a Standard-IA a los `DiasHastaAccesoInfrecuente` días (90 por defecto),
  las subidas incompletas se borran al día y, en `prod`, las versiones anteriores a los 30 días.
- Versionado activo solo en `prod`.
- Sin CORS: la app es nativa y no lo necesita. Si se agrega un portal web, habrá que configurarlo.

### Funciones Lambda y API (`api-lambdas.yaml`)

Una función Lambda (Python 3.14, arm64) por tabla; el código está en `infra/lambdas/<tabla>/app.py`.

| Función | Rutas | Filtros / notas |
|---|---|---|
| `usuarios` | `/usuarios`, `/usuarios/{id}`, `POST /auth/login` | `?numeroDocumento=`, `?correo=`; la contraseña se guarda con hash PBKDF2 |
| `agencias` | `/agencias`, `/agencias/{id}` | `?departamento=` |
| `envios` | `/envios`, `/envios/{guia}` | `?remitenteDocumento=`, `?destinatarioDocumento=`, `?codigoPreRegistro=` |
| `preregistros` | `/preregistros`, `/preregistros/{codigo}` | `?remitenteDocumento=`; vence a las 24 h |
| `recepciones` | `/recepciones`, `/recepciones/{guia}` | `?codigoPreRegistro=`, `?agenciaOrigenId=LIM-FIO&fecha=2026-12-05` |
| `cotizaciones` | `/cotizaciones`, `/cotizaciones/{codigo}` | calcula flete, seguro y total en el servidor |
| `evidencias` | `/preregistros/{codigo}/evidencias[/{id}]` | `POST` devuelve `uploadUrl`; `GET` de uno devuelve `downloadUrl` |

Las respuestas tienen la forma `{"success", "data", "message", "timestamp"}`. Las listas devuelven
`data: {"items": [...], "nextKey": ...}` y aceptan `?limit=` y `?nextKey=` para paginar.

#### Rutas de la API Gateway (36)

Cada operación tiene su propia ruta; un método no listado responde `404` sin invocar la Lambda.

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

### Pruebas

| Prueba | Comando | Qué verifica |
|---|---|---|
| Lambdas | `python3 infra/lambdas/pruebas/probar.py` | CRUD, filtros, validaciones y S3 de las 7 funciones (simulado) |
| Contrato app ↔ API | ver abajo | Que el JSON de la app y el de las Lambdas coinciden |

Prueba de contrato (sin AWS), desde la raíz del proyecto:

```bash
./gradlew :app:testDebugUnitTest --tests "*ContratoApiTest.generarSolicitudes"
```

```bash
python3 infra/lambdas/pruebas/contrato.py
```

```bash
./gradlew :app:testDebugUnitTest --tests "*ContratoApiTest*"
```

### Seguridad

- La API **no tiene autenticación**: cualquiera con la URL puede leer y modificar datos.
  Úsala solo para desarrollo; antes de producción agrega un autorizador JWT (por ejemplo, Cognito).
- Hay un límite de 100 solicitudes/s (ráfaga de 50) en el stage para frenar abusos.
- Ante un error interno la API responde `500` sin detalles; el detalle queda en CloudWatch Logs
  (`/aws/lambda/{proyecto}-{entorno}-<tabla>`, 14 días).
- Nunca subas a git las claves de AWS ni las pongas en la app: la app solo conoce la URL de la API.
