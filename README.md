# Kata 3 · Consumo de un servicio web y serialización JSON

Cliente HTTP de Java (`java.net.http.HttpClient`) y transformación de datos con Gson.

## Objetivo de la entrega

Consumir un servicio web que devuelve JSON, deserializar la respuesta a objetos Java con **Gson**, aplicar una transformación verificable (filtrado + resumen con totales, válidos y descartados) y serializar el resultado con Gson en el fichero `output.json`, codificado en **UTF-8**.

El cliente controla el método (`GET`), los tiempos de espera, el código de estado y la lectura del cuerpo. Además, comunica de forma diferenciada los tres tipos de fallo:

1. **Error HTTP**: el código de estado es distinto de 200.
2. **Fallo de conexión o timeout**: no se puede conectar o se agota el tiempo de espera.
3. **Respuesta JSON inválida**: el cuerpo no es el JSON esperado.

## Requisitos, dependencias y versión de JDK

| Elemento | Versión |
|---|---|
| JDK | **Java 21** (`maven.compiler.release = 21`) |
| Build | **Apache Maven** 3.9 o superior |
| Dependencia | **`com.google.code.gson:gson` 2.11.0** |
| Plugins | `maven-compiler-plugin` 3.13.0 · `exec-maven-plugin` 3.5.0 (`mainClass = software.ulpgc.katas.Main`) |

El cliente HTTP es el de la propia JDK (`java.net.http`), así que no hace falta ninguna librería HTTP de terceros. Para el servidor local de pruebas se usa `jwebserver`, que viene con la JDK desde la versión 18.

## Cómo compilar y ejecutar

```bash
mvn clean compile
mvn exec:java
```

El programa consulta la URL por defecto y genera `output.json` en la raíz del proyecto. Por consola muestra un resumen:

```text
GET https://jsonplaceholder.typicode.com/posts
OK. Total: 100 | Valid: 75 | Discarded: 25 -> .../kata3/output.json
```

Para consultar otra URL, define la variable de entorno `SERVICE_BASE_URL`:

```bash
# Linux / macOS / Git Bash
SERVICE_BASE_URL="http://localhost:8000/posts.json" mvn exec:java

# PowerShell
$env:SERVICE_BASE_URL = "http://localhost:8000/posts.json"; mvn exec:java
Remove-Item Env:SERVICE_BASE_URL
```

Desde IntelliJ IDEA basta con ejecutar `Main`. Para cambiar la URL: *Run > Edit Configurations > Environment variables* → `SERVICE_BASE_URL=...`.

**Códigos de salida:** `0` correcto · `1` error del servicio (HTTP, conexión/timeout o JSON inválido) · `2` configuración inválida · `3` error al escribir `output.json`.

## Estructura de la entrega y clases principales

```
kata3/
├── pom.xml
├── README.md
├── samples/                               # Datos controlados para la verificación local
│   ├── posts.json                         # Respuesta de ejemplo conocida (8 posts)
│   ├── expected-output.json               # Resultado esperado para posts.json
│   └── invalid.json                       # Respuesta JSON truncada
└── src/main/java/software/ulpgc/katas/
    ├── Main.java
    ├── ServiceConfig.java
    ├── application/
    │   ├── domain/
    │   │   ├── Post.java
    │   │   ├── PostDigest.java
    │   │   └── PostSummary.java
    │   ├── ports/
    │   │   ├── PostProvider.java
    │   │   ├── SummaryWriter.java
    │   │   └── ServiceCommunicationException.java
    │   └── usecases/
    │       └── SummarizePostsUseCase.java
    └── infrastructure/
        ├── http/
        │   └── HttpPostProvider.java
        └── io/
            └── JsonFileSummaryWriter.java
```

El diseño sigue una arquitectura hexagonal (puertos y adaptadores): la comunicación HTTP, la transformación y la escritura del resultado están en componentes separados. La transformación solo recibe objetos Java.

| Clase | Responsabilidad |
|---|---|
| `ServiceConfig` | `record` con la URL base, `connectTimeout` (5 s) y `requestTimeout` (10 s). La URL se lee de `SERVICE_BASE_URL` o, si no está definida, se usa la de por defecto. Rechaza las URLs que no son `http`/`https`. |
| `Post` | `record` con los campos externos que consume el cliente (`userId`, `id`, `title`, `body`). |
| `PostDigest`, `PostSummary` | `record` con los campos que ofrece la salida. `PostSummary` copia la lista de forma defensiva. Todos los records tienen factoría `of(...)`. |
| `PostProvider`, `SummaryWriter` | Puertos: el caso de uso depende de estas interfaces, no de HTTP ni de ficheros. |
| `ServiceCommunicationException` | Excepción de dominio con un `Reason` explícito: `HTTP_ERROR`, `CONNECTION_FAILURE` o `MALFORMED_RESPONSE`. |
| `SummarizePostsUseCase` | Transformación pura y verificable: filtra, ordena y calcula `total`, `valid` y `discarded`. |
| `HttpPostProvider` | Único componente que usa `HttpClient`. Hace la petición `GET` con timeouts, comprueba `statusCode()` antes de leer el cuerpo (si no es 200, el cuerpo se descarta sin leerlo) y deserializa con Gson en modo `Strictness.STRICT`. |
| `JsonFileSummaryWriter` | Serializa con `GsonBuilder().setPrettyPrinting()` y escribe con `Files.newBufferedWriter(path, UTF_8)`. |
| `Main` | Compone los adaptadores, fija el destino (`output.json`) y muestra un mensaje controlado para cada tipo de error. La URL y el destino quedan fuera de la transformación. |

## Servicio consultado y contrato

- **URL por defecto:** `https://jsonplaceholder.typicode.com/posts`
- **Método:** `GET`, cabecera `Accept: application/json`
- **Respuesta esperada:** `200 OK` con un **array JSON** de objetos:

| Campo | Tipo | Descripción |
|---|---|---|
| `userId` | entero | Autor del post |
| `id` | entero | Identificador del post |
| `title` | string | Título |
| `body` | string | Contenido |

Cualquier otra respuesta (HTML, JSON truncado, un objeto en lugar de un array, cuerpo vacío) se trata como `MALFORMED_RESPONSE`.

### Transformación aplicada

Un post se considera **válido** si cumple las dos condiciones:

1. Está bien formado: `id > 0`, `userId > 0`, y `title` y `body` no están vacíos.
2. Su título tiene **al menos 5 palabras**.

Los posts válidos se ordenan por `id`. De cada uno se guardan `id`, `userId`, `title`, `titleWords` y `bodyWords`. El resumen incluye el criterio aplicado y los totales, que cumplen `valid + discarded = total`.

### Ejemplo de entrada y salida

Entrada (`samples/posts.json`, versión abreviada; los posts 1 a 6 son reales de la API y los dos últimos son casos de borde):

| id | userId | title | Palabras | Resultado |
|---|---|---|---|---|
| 1 | 1 | sunt aut facere repellat provident occaecati excepturi optio reprehenderit | 9 | ✅ válido |
| 2 | 1 | qui est esse | 3 | ❌ título corto |
| 3 | 1 | ea molestias quasi exercitationem repellat qui ipsa sit aut | 9 | ✅ válido |
| 4 | 1 | eum et est occaecati | 4 | ❌ título corto |
| 5 | 1 | nesciunt quas odio | 3 | ❌ título corto |
| 6 | 1 | dolorem eum magni eos aperiam quia | 6 | ✅ válido |
| 101 | 1 | *(solo espacios)* | 0 | ❌ mal formado |
| 102 | 0 | title long enough but invalid author id | 7 | ❌ mal formado (`userId` 0) |

```json
[
  {
    "userId": 1,
    "id": 1,
    "title": "sunt aut facere repellat provident occaecati excepturi optio reprehenderit",
    "body": "quia et suscipit\nsuscipit recusandae consequuntur expedita et cum\nreprehenderit molestiae ut ut quas totam\nnostrum rerum est autem sunt rem eveniet architecto"
  },
  {
    "userId": 1,
    "id": 2,
    "title": "qui est esse",
    "body": "est rerum tempore vitae\nsequi sint nihil reprehenderit dolor beatae ea dolores neque\n..."
  }
]
```

Salida generada (`samples/expected-output.json`):

```json
{
  "criterion": "well-formed posts with at least 5 words in the title",
  "total": 8,
  "valid": 3,
  "discarded": 5,
  "posts": [
    {
      "id": 1,
      "userId": 1,
      "title": "sunt aut facere repellat provident occaecati excepturi optio reprehenderit",
      "titleWords": 9,
      "bodyWords": 20
    },
    {
      "id": 3,
      "userId": 1,
      "title": "ea molestias quasi exercitationem repellat qui ipsa sit aut",
      "titleWords": 9,
      "bodyWords": 23
    },
    {
      "id": 6,
      "userId": 1,
      "title": "dolorem eum magni eos aperiam quia",
      "titleWords": 6,
      "bodyWords": 23
    }
  ]
}
```

Con el servicio real (100 posts), el resultado es `total: 100`, `valid: 75` y `discarded: 25`.

## Cómo repetir las comprobaciones (servidor local)

Las pruebas con datos controlados usan `jwebserver`, el servidor de ficheros estáticos de la JDK, para servir la carpeta `samples/`.

**1. Arrancar el servidor** (en una terminal aparte; se detiene con `Ctrl+C`):

```bash
cd samples
jwebserver -p 8000
```

**2. Ejecutar el cliente contra el servidor local** (desde la raíz del proyecto):

| Prueba | `SERVICE_BASE_URL` | Resultado esperado |
|---|---|---|
| Respuesta conocida | `http://localhost:8000/posts.json` | `OK. Total: 8 \| Valid: 3 \| Discarded: 5` y un `output.json` idéntico a `samples/expected-output.json` |
| Error HTTP | `http://localhost:8000/missing.json` | `[HTTP_ERROR] Service answered with HTTP 404` |
| JSON inválido | `http://localhost:8000/invalid.json` | `[MALFORMED_RESPONSE] ...` |
| Fallo de conexión | `http://localhost:9/posts` | `[CONNECTION_FAILURE] Could not connect ...` |
| Timeout | `http://10.255.255.1/posts` | `[CONNECTION_FAILURE] Timed out after 5 s ...` |

**3. Comparar el JSON obtenido con el esperado:**

```bash
# Linux / macOS / Git Bash
diff output.json samples/expected-output.json && echo "OK: igual al esperado"

# PowerShell
if ((Get-Content output.json -Raw) -eq (Get-Content samples/expected-output.json -Raw)) { "OK: igual al esperado" }
```

## Repeticiones de la kata

La kata se rehízo tres veces sobre el mismo servicio y el mismo flujo: consulta, transformación y salida JSON con Gson. En cada repetición se introdujo una variación pequeña. Cada repetición es un commit de `master`:

| # | Commit | Variación introducida |
|---|---|---|
| 1 | `feat: implement basic HTTP GET client and Gson deserialization to console` | Estructura Maven con Java 21 y Gson 2.11.0. `HttpClient` con una petición `GET`, deserialización a `record Post` con `TypeToken<List<Post>>` y salida por consola. |
| 2 | `refactor: separate domain transformation use case and write UTF-8 JSON output` | La transformación se separa en un caso de uso puro (filtro por número de palabras del título y metadatos). Se añaden los records de salida, el puerto `SummaryWriter` y la escritura de `output.json` en UTF-8 con pretty printing. |
| 3 | `feat: add timeout handling, HTTP status validation, and error differentiation` | Timeouts de conexión y de petición, comprobación de `statusCode()` antes de leer el cuerpo, Gson estricto y tres errores diferenciados con su mensaje y código de salida. |

Los tres commits más antiguos del historial (`complete iteration 1/2/3…`) son de una versión anterior que leía un fichero TSV local. Se sustituyó por esta implementación para cumplir el enunciado, que pide consumir un servicio web.

## Evidencias de verificación

Todas las pruebas se ejecutaron tras `mvn clean compile`, cambiando solo `SERVICE_BASE_URL`.

### Caso normal (servicio real)

```text
$ mvn exec:java
GET https://jsonplaceholder.typicode.com/posts
OK. Total: 100 | Valid: 75 | Discarded: 25 -> .../kata3/output.json
```

### Respuesta conocida (servidor local)

```text
$ SERVICE_BASE_URL="http://localhost:8000/posts.json" mvn exec:java
GET http://localhost:8000/posts.json
OK. Total: 8 | Valid: 3 | Discarded: 5 -> .../kata3/output.json

$ diff output.json samples/expected-output.json && echo "OK: igual al esperado"
OK: igual al esperado
```

### Error HTTP 404

```text
$ SERVICE_BASE_URL="http://localhost:8000/missing.json" mvn exec:java
GET http://localhost:8000/missing.json
[HTTP_ERROR] Service answered with HTTP 404 (expected 200) (http://localhost:8000/missing.json)
```

También con el servicio real: `SERVICE_BASE_URL="https://jsonplaceholder.typicode.com/postss"` → `[HTTP_ERROR] Service answered with HTTP 404`.

### JSON inválido

```text
$ SERVICE_BASE_URL="http://localhost:8000/invalid.json" mvn exec:java
GET http://localhost:8000/invalid.json
[MALFORMED_RESPONSE] Response body is not the expected JSON array of posts: com.google.gson.stream.MalformedJsonException: Unescaped control characters (\u0000-\u001F) are not allowed in strict mode at line 5 column 15 path $[0].title (http://localhost:8000/invalid.json)
```

También con el servicio real: `https://jsonplaceholder.typicode.com/` (HTML) → `[MALFORMED_RESPONSE]`, y `https://jsonplaceholder.typicode.com/posts/1` (objeto en lugar de array) → `[MALFORMED_RESPONSE] ... Expected BEGIN_ARRAY but was BEGIN_OBJECT`.

### Fallo de conexión

```text
$ SERVICE_BASE_URL="http://localhost:9/posts" mvn exec:java
GET http://localhost:9/posts
[CONNECTION_FAILURE] Could not connect to the service: ConnectException (http://localhost:9/posts)
```

### Timeout

```text
$ SERVICE_BASE_URL="http://10.255.255.1/posts" mvn exec:java
GET http://10.255.255.1/posts
[CONNECTION_FAILURE] Timed out after 5 s waiting for the service (http://10.255.255.1/posts)
```

### Configuración inválida

```text
$ SERVICE_BASE_URL="ftp://example.com" mvn exec:java
[CONFIGURATION] Invalid SERVICE_BASE_URL value 'ftp://example.com': Invalid service URL: ftp://example.com (expected http(s)://host/...)
```

En todos los casos de error el programa termina con un mensaje de una línea y un código de salida distinto de 0, sin trazas de pila.

## Vídeo Explicativo

[Ver vídeo explicativo de la Kata 3](https://drive.google.com/file/d/1Qdhk4i7ODf6mXdTELlw8q8G1PgtRqWX5/view?usp=sharing)
