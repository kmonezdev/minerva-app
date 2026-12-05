"""boto3/botocore mínimos en memoria para probar las Lambdas sin AWS."""
import sys, types, copy, json
from decimal import Decimal

class ConditionalCheckFailedException(Exception): pass

class Cond:
    def __init__(self, partes): self.partes = partes
    def __and__(self, otra): return Cond(self.partes + otra.partes)

class Key:
    def __init__(self, nombre): self.nombre = nombre
    def eq(self, v): return Cond([(self.nombre, 'eq', v)])
    def begins_with(self, v): return Cond([(self.nombre, 'bw', v)])

CLAVES = {}  # tabla -> atributos de clave primaria

def validar_item(item):
    # DynamoDB no acepta float (solo Decimal) ni '' en atributos de clave
    def rec(v):
        if isinstance(v, float): raise TypeError("Float types are not supported. Use Decimal types instead.")
        if isinstance(v, dict): [rec(x) for x in v.values()]
        if isinstance(v, list): [rec(x) for x in v]
    rec(item)

class Table:
    def __init__(self, nombre):
        self.nombre, self.items = nombre, {}
        self.meta = types.SimpleNamespace(client=types.SimpleNamespace(
            exceptions=types.SimpleNamespace(ConditionalCheckFailedException=ConditionalCheckFailedException)))
    def _k(self, key): return tuple(key[a] for a in CLAVES[self.nombre])
    def get_item(self, Key):
        it = self.items.get(self._k(Key)); return {'Item': copy.deepcopy(it)} if it else {}
    def put_item(self, Item, ConditionExpression=None):
        validar_item(Item)
        for a in CLAVES[self.nombre]:
            if Item.get(a) in (None, ''): raise ValueError(f"clave vacía {a}")
        k = self._k(Item); existe = k in self.items
        if ConditionExpression and ConditionExpression.startswith('attribute_not_exists') and existe: raise ConditionalCheckFailedException()
        if ConditionExpression and ConditionExpression.startswith('attribute_exists') and not existe: raise ConditionalCheckFailedException()
        self.items[k] = copy.deepcopy(Item); return {}
    def delete_item(self, Key): self.items.pop(self._k(Key), None); return {}
    def _pagina(self, lista, Limit=None, ExclusiveStartKey=None):
        inicio = 0
        if ExclusiveStartKey:
            claves = [self._k(i) for i in lista]
            inicio = claves.index(self._k(ExclusiveStartKey)) + 1
        fin = len(lista) if not Limit else inicio + Limit
        r = {'Items': copy.deepcopy(lista[inicio:fin])}
        if fin < len(lista): r['LastEvaluatedKey'] = {a: lista[fin - 1][a] for a in CLAVES[self.nombre]}
        return r
    def scan(self, Limit=None, ExclusiveStartKey=None):
        return self._pagina(list(self.items.values()), Limit, ExclusiveStartKey)
    def query(self, KeyConditionExpression, IndexName=None, ScanIndexForward=True, Limit=None, ExclusiveStartKey=None):
        res = list(self.items.values())
        for attr, op, v in KeyConditionExpression.partes:
            res = [i for i in res if attr in i and (i[attr] == v if op == 'eq' else str(i[attr]).startswith(v))]
        rango = [p[0] for p in KeyConditionExpression.partes[1:]]
        orden = rango[0] if rango else next((c for c in ('fechaRegistro', 'generadoEn', 'fechaHora', 'nombre', 'id') if res and c in res[0]), None)
        if orden: res.sort(key=lambda i: str(i.get(orden, '')), reverse=not ScanIndexForward)
        return self._pagina(res, Limit, ExclusiveStartKey)

TABLAS = {}
class Resource:
    def Table(self, n): return TABLAS.setdefault(n, Table(n))

class S3:
    def __init__(self): self.borrados = []
    def generate_presigned_url(self, op, Params, ExpiresIn):
        return f"https://{Params['Bucket']}.s3.amazonaws.com/{Params['Key']}?op={op}&X-Amz-Expires={ExpiresIn}"
    def delete_object(self, Bucket, Key): self.borrados.append(Key)

S3_FAKE = S3()
boto3 = types.ModuleType('boto3')
boto3.resource = lambda servicio, **kw: Resource()
boto3.client = lambda servicio, **kw: S3_FAKE
dyn = types.ModuleType('boto3.dynamodb'); cond = types.ModuleType('boto3.dynamodb.conditions'); cond.Key = Key
botocore = types.ModuleType('botocore'); bconf = types.ModuleType('botocore.config'); bconf.Config = lambda **kw: kw
sys.modules.update({'boto3': boto3, 'boto3.dynamodb': dyn, 'boto3.dynamodb.conditions': cond, 'botocore': botocore, 'botocore.config': bconf})
