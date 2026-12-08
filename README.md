# Kata 3 · Consumo de un servicio web y serialización JSON

Cliente HTTP de Java (`java.net.http.HttpClient`) y transformación de datos con Gson.

## Objetivo de la entrega

Consumir una API REST pública que devuelve JSON, deserializar la respuesta a modelos inmutables de dominio con **Gson**, aplicar una transformación verificable (filtrado + metadatos de totales, válidos y descartados) y escribir el resultado en `output.json` codificado en **UTF-8**.

Además, el programa trata de forma controlada y diferenciada los tres tipos de fallo de un servicio remoto:

1. **Error HTTP**: el código de estado es distinto de 200.
2. **Fallo de conexión o timeout**: el host no responde o se agota el tiempo de espera.
3. **Respuesta JSON malformada**: el cuerpo no es el JSON que se esperaba.

El código sigue una arquitectura hexagonal (puertos y adaptadores): el caso de uso no sabe nada de HTTP ni de ficheros.

## Requisitos, dependencias y versión de JDK

| Elemento | Versión |
|---|---|
| JDK | **Java 21** (`maven.compiler.release = 21`) |
| Build | **Apache Maven** 3.9+ |
| Dependencia | **`com.google.code.gson:gson` 2.11.0** |
| Plugins | `maven-compiler-plugin` 3.13.0, `exec-maven-plugin` 3.5.0 (`mainClass = software.ulpgc.katas.Main`) |

El cliente HTTP es el de la propia JDK (`java.net.http`), así que no hace falta ninguna librería HTTP de terceros.

## Estructura del proyecto y clases principales

```
kata3/
├── pom.xml
├── README.md
└── src/main/java/software/ulpgc/katas/
    ├── Main.java                          # Punto de entrada: orquesta el flujo y traduce los errores
    ├── ServiceConfig.java                 # URL base + timeouts (SERVICE_BASE_URL)
    ├── application/
    │   ├── domain/
    │   │   ├── Post.java                  # record: dato externo recibido de la API
    │   │   ├── PostDigest.java            # record: post transformado de salida
    │   │   └── PostSummary.java           # record: resumen con metadatos (total/valid/discarded)
    │   ├── ports/
    │   │   ├── PostProvider.java          # Puerto de entrada de datos
    │   │   ├── SummaryWriter.java         # Puerto de escritura del resultado
    │   │   └── ServiceCommunicationException.java  # HTTP_ERROR | CONNECTION_FAILURE | MALFORMED_RESPONSE
    │   └── usecases/
    │       └── SummarizePostsUseCase.java # Transformación pura (filtro + metadatos)
    └── infrastructure/
        ├── http/
        │   └── HttpPostProvider.java      # Adaptador HttpClient + Gson
        └── io/
            └── JsonFileSummaryWriter.java # Adaptador Gson pretty-printing → output.json (UTF-8)
```

| Clase | Responsabilidad |
|---|---|
| `ServiceConfig` | `record` con la URL base, `connectTimeout` (5 s) y `requestTimeout` (10 s). La URL se lee de la variable de entorno `SERVICE_BASE_URL`, o se usa la de por defecto si no está definida. Solo acepta URLs `http`/`https` con host. |
| `Post`, `PostDigest`, `PostSummary` | Modelos inmutables (`record`) con factoría estática `of(...)`. `PostSummary` copia la lista de forma defensiva (`List.copyOf`). |
| `PostProvider` / `SummaryWriter` | Puertos: el dominio depende de estas interfaces, no de las implementaciones. |
| `ServiceCommunicationException` | Excepción de dominio con un `Reason` explícito y factorías `httpError`, `timeout`, `connectionFailure` y `malformedResponse`. |
| `SummarizePostsUseCase` | Recibe `List<Post>` ya deserializada. Descarta los posts mal formados (`id`/`userId` ≤ 0, `title` o `body` vacíos) y los que tienen menos de *N* palabras en el título (N = 5). Ordena por `id` y calcula `total`, `valid` y `discarded`. |
| `HttpPostProvider` | Usa `HttpClient` con `connectTimeout` y una petición `GET` con `timeout` propio. Valida `statusCode()` **antes** de leer el cuerpo: si no es 200, el cuerpo se descarta sin leerlo. Deserializa con Gson en modo `Strictness.STRICT`. |
| `JsonFileSummaryWriter` | Escribe con `Files.newBufferedWriter(path, UTF_8)` y `GsonBuilder().setPrettyPrinting()`. |
| `Main` | Compone los adaptadores y muestra un mensaje claro por cada tipo de error. Códigos de salida: `0` OK · `1` error del servicio · `2` configuración inválida · `3` error al escribir la salida. |

## Servicio consultado y contrato

- **URL por defecto:** `https://jsonplaceholder.typicode.com/posts`
- **Método:** `GET`, cabecera `Accept: application/json`
- **Respuesta esperada:** `200 OK` con un **array JSON** de objetos con este contrato:

| Campo | Tipo | Descripción |
|---|---|---|
| `userId` | entero | Autor del post |
| `id` | entero | Identificador del post |
| `title` | string | Título |
| `body` | string | Contenido |

Cualquier otra forma de respuesta (HTML, un objeto en lugar de un array, cuerpo vacío) se considera `MALFORMED_RESPONSE`.

### Compilación y ejecución

```bash
mvn clean compile
mvn exec:java
```

Para apuntar a otra URL (pruebas de error):

```bash
# Linux / macOS / Git Bash
SERVICE_BASE_URL="https://jsonplaceholder.typicode.com/postss" mvn exec:java

# PowerShell
$env:SERVICE_BASE_URL = "https://jsonplaceholder.typicode.com/postss"; mvn exec:java
Remove-Item Env:SERVICE_BASE_URL
```

### Ejemplo real del JSON de entrada (fragmento de la respuesta)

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

El post `id = 2` tiene un título de 3 palabras, así que el caso de uso lo descarta.

### JSON generado en `output.json` (fragmento real)

```json
{
  "criterion": "well-formed posts with at least 5 words in the title",
  "total": 100,
  "valid": 75,
  "discarded": 25,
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
    ...
    {
      "id": 100,
      "userId": 10,
      "title": "at nam consequatur ea labore ea harum",
      "titleWords": 7,
      "bodyWords": 21
    }
  ]
}
```

`output.json` es un artefacto generado: está en `.gitignore` y se crea en la raíz del proyecto en cada ejecución.

## Repeticiones de la kata

La kata se ha repetido tres veces de forma deliberada. Cada repetición corresponde a un commit del historial:

| # | Commit | Variación introducida |
|---|---|---|
| 1 | `feat: implement basic HTTP GET client and Gson deserialization to console` | Limpieza del proyecto anterior (TSV) y migración a la estructura Maven estándar con Java 21 y Gson 2.11.0. Primer `HttpClient` con una petición `GET` mínima, deserialización a `record Post` con `TypeToken<List<Post>>` e impresión por consola. Todavía sin transformación, sin timeouts y sin comprobar el código de estado. |
| 2 | `refactor: separate domain transformation use case and write UTF-8 JSON output` | Se separa la lógica en un caso de uso puro (`SummarizePostsUseCase`) que filtra y calcula metadatos. Se añaden los records de salida (`PostDigest`, `PostSummary`), el puerto `SummaryWriter` y el adaptador `JsonFileSummaryWriter`, que escribe `output.json` en UTF-8 con pretty printing. |
| 3 | `feat: add timeout handling, HTTP status validation, and error differentiation` | Se añaden `connectTimeout` y `timeout` de la petición desde `ServiceConfig`, la validación de `statusCode()` antes de leer el cuerpo, Gson en modo estricto, `ServiceCommunicationException` con tres motivos diferenciados y en `Main` mensajes y códigos de salida controlados. |

## Evidencias de verificación

Todas las pruebas se han ejecutado tras `mvn clean compile`, cambiando solo `SERVICE_BASE_URL`.

### 1. Caso normal

```text
$ mvn exec:java
GET https://jsonplaceholder.typicode.com/posts
OK. Total: 100 | Valid: 75 | Discarded: 25 -> ...\kata3\output.json
```

`output.json` es JSON válido en UTF-8 sin BOM, y `valid + discarded = total` (75 + 25 = 100).

### 2. Error HTTP 404

```text
$ SERVICE_BASE_URL="https://jsonplaceholder.typicode.com/postss" mvn exec:java
GET https://jsonplaceholder.typicode.com/postss
[HTTP_ERROR] Service answered with HTTP 404 (expected 200) (https://jsonplaceholder.typicode.com/postss)
```

### 3. JSON inválido

La URL raíz responde `200` con una página HTML en lugar de JSON:

```text
$ SERVICE_BASE_URL="https://jsonplaceholder.typicode.com/" mvn exec:java
GET https://jsonplaceholder.typicode.com/
[MALFORMED_RESPONSE] Response body is not the expected JSON array of posts: com.google.gson.stream.MalformedJsonException: Use JsonReader.setStrictness(Strictness.LENIENT) to accept malformed JSON at line 1 column 1 path $ (https://jsonplaceholder.typicode.com/)
```

Esta otra URL responde un JSON válido pero con una estructura que no cumple el contrato (un objeto en lugar de un array):

```text
$ SERVICE_BASE_URL="https://jsonplaceholder.typicode.com/posts/1" mvn exec:java
GET https://jsonplaceholder.typicode.com/posts/1
[MALFORMED_RESPONSE] Response body is not the expected JSON array of posts: java.lang.IllegalStateException: Expected BEGIN_ARRAY but was BEGIN_OBJECT at line 1 column 2 path $ (https://jsonplaceholder.typicode.com/posts/1)
```

### 4. Fallo de conexión y timeout

Conexión rechazada (no hay nada escuchando en el puerto):

```text
$ SERVICE_BASE_URL="http://localhost:9/posts" mvn exec:java
GET http://localhost:9/posts
[CONNECTION_FAILURE] Could not connect to the service: ConnectException (http://localhost:9/posts)
```

Timeout agotado (IP no enrutable; se corta al alcanzar el `connectTimeout` de 5 s):

```text
$ SERVICE_BASE_URL="http://10.255.255.1/posts" mvn exec:java
GET http://10.255.255.1/posts
[CONNECTION_FAILURE] Timed out after 5 s waiting for the service (http://10.255.255.1/posts)
```

### Extra: configuración inválida

```text
$ SERVICE_BASE_URL="ftp://example.com" mvn exec:java
[CONFIGURATION] Invalid SERVICE_BASE_URL value 'ftp://example.com': Invalid service URL: ftp://example.com (expected http(s)://host/...)
```

En todos los casos de error el programa termina con un mensaje de una línea y un código de salida distinto de 0, sin volcar ninguna traza de pila.

## Vídeo Explicativo

[Ver vídeo explicativo de la Kata 3](ENLACE_VIDEO_DRIVE)
