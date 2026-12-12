# Sonido Vivo · API REST

API REST de la tienda online de instrumentos y equipos musicales Sonido Vivo, desarrollada con Spring Boot para DSY1104 Desarrollo Fullstack II, Duoc UC, 2026.

El backend implementa registro, autenticación con JWT, revalidación de sesión, administración de usuarios, perfil propio, consulta del catálogo, administración de productos y categorías, control de stock, creación y consulta de pedidos con su comprobante, gestión del estado de los pedidos y reportes de ventas.

Repositorio del frontend: [audio-vivo-react](https://github.com/martin-perezr/audio-vivo-react).

## Integrantes

- Santiago Matheo
- Vicente Aninao
- Martín Pérez

## Tecnologías

| Uso | Herramienta |
| --- | --- |
| Lenguaje | Java 21 |
| Framework | Spring Boot 4 |
| Seguridad | Spring Security, JWT y Argon2 |
| Acceso a datos | JdbcTemplate |
| Base de datos | MySQL en Amazon RDS |
| Migraciones | Flyway |
| Documentación | springdoc-openapi y Swagger UI |
| Compilación | Maven Wrapper |
| Servidor | Amazon EC2 con Ubuntu |

## Documentación de la API

Reemplazar `<IP-PUBLICA-EC2>` por la dirección pública actual de la instancia.

| Recurso | Dirección |
| --- | --- |
| Swagger UI | `http://<IP-PUBLICA-EC2>:8080/swagger-ui.html` |
| OpenAPI JSON | `http://<IP-PUBLICA-EC2>:8080/v3/api-docs` |

Para probar rutas protegidas desde Swagger:

1. Ejecutar `POST /api/v1/auth/login`.
2. Copiar el valor de `token` de la respuesta.
3. Presionar **Authorize** y pegar solamente el token.
4. Ejecutar el endpoint correspondiente al rol de la cuenta.

Las peticiones protegidas utilizan el encabezado:

```http
Authorization: Bearer <token>
```

## Endpoints

Todas las rutas de esta tabla tienen el prefijo `/api/v1`.

| Método | Ruta | Acceso | Descripción |
| --- | --- | --- | --- |
| POST | `/auth/register` | Público | Registra un cliente. |
| POST | `/auth/login` | Público | Devuelve un JWT y los datos del usuario. |
| GET | `/auth/sesion` | Autenticado | Comprueba que la cuenta siga activa y conserve el rol del token. |
| GET | `/perfil` | Autenticado | Devuelve los datos de la cuenta propia. |
| PUT | `/perfil` | Autenticado | Modifica el nombre y el correo propios. |
| GET | `/usuarios` | ADMIN | Lista usuarios. |
| GET | `/usuarios/{id}` | ADMIN | Consulta un usuario por su ID. |
| POST | `/usuarios` | ADMIN | Crea un usuario con el rol indicado. |
| PUT | `/usuarios/{id}` | ADMIN | Modifica nombre y correo. |
| PUT | `/usuarios/{id}/activar` | ADMIN | Reactiva una cuenta. |
| DELETE | `/usuarios/{id}` | ADMIN | Desactiva una cuenta. |
| PUT | `/usuarios/{id}/rol` | ADMIN | Cambia el rol de una cuenta. |
| GET | `/catalogo/categorias` | Público | Lista las categorías activas. |
| GET | `/catalogo/productos` | Público | Lista los productos activos de categorías activas. |
| GET | `/admin/categorias` | ADMIN | Lista todas las categorías, incluidas las desactivadas. |
| POST | `/admin/categorias` | ADMIN | Crea una categoría. |
| PUT | `/admin/categorias/{id}` | ADMIN | Modifica una categoría. |
| DELETE | `/admin/categorias/{id}` | ADMIN | Desactiva una categoría (la oculta junto con sus productos). |
| PUT | `/admin/categorias/{id}/activar` | ADMIN | Reactiva una categoría. |
| GET | `/admin/productos` | ADMIN | Lista todos los productos, incluidos los desactivados. |
| GET | `/admin/productos/criticos` | ADMIN | Lista los productos activos con stock crítico. |
| POST | `/admin/productos` | ADMIN | Crea un producto. |
| PUT | `/admin/productos/{id}` | ADMIN | Modifica un producto. |
| DELETE | `/admin/productos/{id}` | ADMIN | Desactiva un producto (lo retira del catálogo sin borrarlo). |
| PUT | `/admin/productos/{id}/activar` | ADMIN | Reactiva un producto. |
| POST | `/pedidos` | CLIENTE | Crea un pedido y descuenta stock. |
| GET | `/pedidos/mis` | CLIENTE | Lista el resumen de los pedidos del usuario autenticado (historial). |
| GET | `/pedidos/{id}` | CLIENTE | Devuelve el detalle de un pedido propio (comprobante). |
| GET | `/admin/pedidos` | ADMIN, VENDEDOR | Lista todos los pedidos o, con `?usuarioId=`, los de un cliente. |
| GET | `/admin/pedidos/{id}` | ADMIN, VENDEDOR | Devuelve el detalle de cualquier pedido. |
| PUT | `/admin/pedidos/{id}/estado` | ADMIN, VENDEDOR | Cambia el estado de un pedido. |
| GET | `/gestion/productos` | ADMIN, VENDEDOR | Lista todos los productos con su stock. |
| PUT | `/gestion/productos/{id}/stock` | ADMIN, VENDEDOR | Actualiza el stock de un producto. |
| GET | `/admin/reportes/ventas` | ADMIN | Devuelve las ventas de un período, por estado y por día. |

El pedido se asocia al usuario identificado por el JWT.
El servidor obtiene los precios desde la base de datos y calcula el total.
Un cliente solo puede consultar sus propios pedidos: si pide uno ajeno o inexistente, recibe `404`.

### Registro

```json
{
  "nombre": "Ana Rojas",
  "correo": "ana@correo.cl",
  "password": "una-clave-de-12-o-mas"
}
```

La contraseña debe tener entre 12 y 128 caracteres.
El registro público crea cuentas de cliente.

### Login

```json
{
  "correo": "ana@correo.cl",
  "password": "una-clave-de-12-o-mas",
  "aplicacion": "SONIDO_VIVO"
}
```

`aplicacion` es opcional y acepta `SONIDO_VIVO` o `MOVIL`.
Su valor por defecto es `SONIDO_VIVO`.

La respuesta incluye `id`, `nombre`, `rol`, `token` y `expiraEnSegundos`.

### Perfil y roles

Cuerpo de `PUT /perfil`:

```json
{
  "nombre": "Ana Rojas",
  "correo": "ana@correo.cl"
}
```

El perfil no permite cambiar el rol. Un correo que ya usa otra cuenta responde `409`.

Cuerpo de `PUT /usuarios/{id}/rol`:

```json
{
  "rol": "VENDEDOR"
}
```

`rol` acepta `CLIENTE`, `VENDEDOR` o `ADMIN`.
Un administrador no puede cambiar su propio rol: responde `409`.

### Creación de pedidos

Ejemplo con retiro en tienda:

```json
{
  "nombre": "Ana",
  "apellidos": "Rojas",
  "correo": "ana@correo.cl",
  "entrega": "RETIRO",
  "direccion": null,
  "comuna": null,
  "items": [
    {
      "id": 1,
      "cantidad": 1
    }
  ]
}
```

El producto debe existir y tener stock suficiente.
Para `DESPACHO`, se deben indicar dirección y comuna.

La respuesta correcta es `201` e incluye el ID del pedido creado.

### Productos

Cuerpo de `POST /admin/productos` y `PUT /admin/productos/{id}`:

```json
{
  "codigo": "GA001",
  "categoriaId": 1,
  "nombre": "Guitarra acústica",
  "marca": "Yamaha",
  "modelo": "F310",
  "precio": 159990,
  "precioAnterior": 189990,
  "stock": 10,
  "descripcion": "Guitarra acústica de cuerdas de acero.",
  "imagen": "guitarra-f310.jpg"
}
```

`codigo`, `categoriaId`, `nombre`, `marca` y `precio` son obligatorios; `precio` debe ser mayor que 0 y `stock` no puede ser negativo.
`precioAnterior` es opcional y debe ser mayor que `precio`; con él, el producto queda en oferta.
Un código repetido responde `409` y una categoría inexistente responde `400`.

### Stock (vendedor)

El VENDEDOR no administra el catálogo, pero puede corregir el stock.
Cuerpo de `PUT /gestion/productos/{id}/stock`:

```json
{
  "stock": 12
}
```

`stock` es obligatorio y va de `0` a `100000`; fuera de ese rango responde `400`.
Un producto inexistente responde `404`. Solo cambia el stock: precio, datos y estado del producto siguen siendo del ADMIN.

### Stock crítico

`GET /admin/productos/criticos` devuelve los productos activos con 3 unidades o menos, incluidos los agotados.
El límite se puede cambiar con `?umbral=5`. Un umbral negativo responde `400`.

### Categorías

Cuerpo de `POST /admin/categorias` y `PUT /admin/categorias/{id}`:

```json
{
  "nombre": "Guitarras Acústicas",
  "descripcion": "Folk, Dreadnought, Clásica, Electroacústica, Niños",
  "imagen": "/img/guitarraAcustica.jpg"
}
```

`nombre` es obligatorio. El servidor genera el `slug` a partir del nombre, sin tildes (`guitarras-acusticas`); al renombrar una categoría su slug cambia.
Un nombre repetido responde `409`.

Una categoría desactivada desaparece del catálogo público junto con sus productos, y esos productos no se pueden comprar.

### Historial y comprobante

`GET /pedidos/mis` devuelve un resumen por pedido, del más reciente al más antiguo:

```json
[
  {
    "id": 12,
    "fecha": "2026-12-07T18:30:00",
    "estado": "despachado",
    "entrega": "despacho",
    "total": 319980,
    "cantidadItems": 2,
    "codigoSeguimiento": "CHX-123456"
  }
]
```

`codigoSeguimiento` es `null` mientras el pedido no se despacha y en los pedidos de retiro.

`GET /pedidos/{id}` devuelve el comprobante completo: datos de contacto, entrega, estado, total, seguimiento (`codigoSeguimiento`, `fechaDespacho` y `fechaEntrega`) e ítems con el precio unitario al momento de la compra.

### Estado de los pedidos

Cuerpo de `PUT /admin/pedidos/{id}/estado`:

```json
{
  "estado": "despachado",
  "codigoSeguimiento": "CHX-123456"
}
```

`codigoSeguimiento` es obligatorio al pasar a `despachado` (hasta 40 letras, números o guiones; se guarda en mayúsculas) y se ignora en los demás estados.
El servidor registra la fecha de despacho y la de entrega.

El estado acepta `preparacion`, `despachado` o `entregado`, en mayúsculas o minúsculas, y solo puede avanzar:

| Entrega | Transiciones permitidas |
| --- | --- |
| `DESPACHO` | `preparacion` → `despachado` → `entregado` |
| `RETIRO` | `preparacion` → `entregado` |

Una transición no permitida, como retroceder o despachar un pedido de retiro, responde `409`.
Un estado desconocido, o despachar sin código de seguimiento, responde `400`.

### Reportes de ventas

`GET /admin/reportes/ventas?desde=2026-12-01&hasta=2026-12-31` devuelve el total vendido, la cantidad de pedidos y el detalle por estado y por día:

```json
{
  "desde": "2026-12-01",
  "hasta": "2026-12-31",
  "totalVendido": 389970,
  "cantidadPedidos": 3,
  "porEstado": [
    { "estado": "preparacion", "pedidos": 1, "total": 129990 },
    { "estado": "entregado", "pedidos": 2, "total": 259980 }
  ],
  "porDia": [
    { "dia": "2026-12-15", "pedidos": 3, "total": 389970 }
  ]
}
```

Las fechas son opcionales y van en formato `AAAA-MM-DD`. Sin fechas usa los últimos 30 días.
Una fecha mal escrita, o `desde` posterior a `hasta`, responde `400`.

### Códigos de respuesta

| Código | Significado |
| --- | --- |
| 200 | Consulta o autenticación correcta. |
| 201 | Recurso creado. |
| 204 | Modificación, activación o desactivación correcta. |
| 400 | Datos inválidos. |
| 401 | Credenciales, token o sesión inválidos. |
| 403 | Acceso denegado para el rol de la cuenta. |
| 404 | Recurso no encontrado. |
| 409 | Conflicto, como correo, código o nombre de categoría duplicado, stock insuficiente o cambio de estado no permitido. |

## Configuración local del backend

Se necesitan Java 21 y una base de datos MySQL.
El repositorio incluye Maven Wrapper.

Crear `application-local.properties` en la raíz del backend, junto a `pom.xml`.

Este archivo está incluido en `.gitignore` y contiene la configuración privada del entorno:

```properties
spring.datasource.url=jdbc:mysql://<ENDPOINT-RDS>:3306/sonido_vivo_DB
spring.datasource.username=<USUARIO-MYSQL>
spring.datasource.password=<CLAVE-MYSQL>

app.jwt.secret=<SECRETO-GENERADO>
app.jwt.expiracion-minutos=60

app.cors.origen=http://<IP-PUBLICA-EC2>:5173

server.address=0.0.0.0
server.port=8080
```

Generar el secreto JWT con:

```bash
openssl rand -hex 32
```

`src/main/resources/application.properties` debe conservar únicamente valores de ejemplo o configuración sin secretos.

Las credenciales que hayan quedado expuestas en el historial deben cambiarse.
Agregar un archivo a `.gitignore` no elimina información de commits anteriores.

## Ejecución del backend

Desde la raíz del backend:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Flyway aplica automáticamente las migraciones pendientes al iniciar.

## Ejecución del frontend

En la raíz del repositorio `audio-vivo-react`, crear `.env.local`:

```properties
VITE_API_URL=http://<IP-PUBLICA-EC2>:8080
```

Instalar dependencias y ejecutar:

```bash
npm install
npm run dev -- --host 0.0.0.0 --port 5173 --strictPort
```

El frontend queda disponible en:

```text
http://<IP-PUBLICA-EC2>:5173
```

El origen configurado en `app.cors.origen` debe coincidir con la dirección usada para abrir el frontend, incluyendo el puerto y sin una barra final.

## Conectividad en AWS

| Recurso | Configuración |
| --- | --- |
| EC2 | Ejecuta backend y frontend. |
| SSH | TCP 22, permitido desde la IP del desarrollador. |
| Backend | TCP 8080, permitido desde los clientes que utilizarán la API. |
| Frontend | TCP 5173, permitido desde los dispositivos de prueba. |
| RDS | MySQL privado, accesible desde la EC2. |
| Security Group del RDS | Entrada TCP 3306 cuyo origen es un Security Group asociado a la EC2. |

La EC2 y el RDS utilizados en este despliegue pertenecen a la misma VPC.

Si cambia la IP pública de la EC2, actualizar `app.cors.origen`, `VITE_API_URL` y las direcciones utilizadas para acceder al proyecto.

## Migraciones de base de datos

Las migraciones están en `src/main/resources/db/migration`.

| Migración | Propósito |
| --- | --- |
| V1 | Crea el esquema inicial. |
| V2 | Agrega cuentas de prueba para la aplicación móvil. |
| V3 | Carga el catálogo inicial. |
| V4 | Agrega el estado `activo` a las categorías. |
| V5 | Agrega el código de seguimiento y las fechas de despacho y entrega a los pedidos. |
| V6 | Agrega el precio anterior a los productos y marca cinco ofertas iniciales. |

Los cambios posteriores al esquema deben incorporarse mediante nuevas migraciones, conservando las que ya fueron aplicadas.

## Diagrama entidad-relación

El diagrama muestra las entidades principales y algunos de sus atributos.

```mermaid
erDiagram
    direction TB

    usuario ||--o{ usuario_aplicacion : tiene
    usuario ||--o{ pedido : realiza
    usuario |o--o{ mensaje_contacto : envia
    categoria ||--o{ producto : agrupa
    pedido ||--|{ detalle_pedido : contiene
    producto ||--o{ detalle_pedido : aparece_en

    usuario {
        bigint id PK
        varchar nombre
        varchar correo UK
        varchar password_hash
        boolean activo
    }

    usuario_aplicacion {
        bigint usuario_id PK, FK
        enum aplicacion PK
        enum rol
    }

    categoria {
        bigint id PK
        varchar nombre UK
        varchar slug UK
        boolean activo
    }

    producto {
        bigint id PK
        varchar codigo UK
        bigint categoria_id FK
        varchar nombre
        int precio
        int precio_anterior
        int stock
        boolean activo
    }

    pedido {
        bigint id PK
        bigint usuario_id FK
        datetime fecha
        varchar nombre_contacto
        varchar correo_contacto
        enum entrega
        varchar direccion
        varchar comuna
        enum estado
        varchar codigo_seguimiento
        datetime fecha_despacho
        datetime fecha_entrega
        int total
    }

    detalle_pedido {
        bigint id PK
        bigint pedido_id FK
        bigint producto_id FK
        int cantidad
        int precio_unitario
    }

    mensaje_contacto {
        bigint id PK
        bigint usuario_id FK
        varchar nombre
        varchar correo
        text mensaje
        datetime fecha
    }
```

Cada usuario puede tener un rol por aplicación.
Un pedido pertenece al usuario autenticado y contiene uno o más detalles.
Un mensaje de contacto puede estar asociado a un usuario o enviarse sin una cuenta.

La tabla técnica `flyway_schema_history` registra las migraciones aplicadas y se omite del diagrama.

## Diagrama de secuencia del inicio de sesión

```mermaid
sequenceDiagram
    autonumber
    actor Persona
    participant Front as Frontend React
    participant API as Backend Spring Boot
    participant BD as MySQL en RDS

    Persona->>Front: Ingresa correo y contraseña
    Front->>API: POST /api/v1/auth/login
    API->>BD: Consulta usuario y rol de la aplicación
    BD-->>API: Datos de autenticación
    API->>API: Valida credenciales y estado

    alt Autenticación correcta
        API->>API: Genera JWT firmado
        API-->>Front: 200 con token y datos del usuario
        Front->>Front: Guarda sesión en sessionStorage
        Front-->>Persona: Muestra la página correspondiente
    else Autenticación rechazada
        API-->>Front: 401
        Front-->>Persona: Muestra el error de acceso
    end
```

Al recargar una ruta protegida, el frontend consulta `GET /api/v1/auth/sesion` para revalidar la sesión contra la base de datos.

## Organización del backend

- `auth`: registro, login, JWT, seguridad, CORS y revalidación de sesión.
- `usuarios`: consulta, creación, modificación, activación, desactivación y cambio de rol de usuarios, y perfil propio.
- `catalogo`: consulta pública de categorías y productos activos.
- `categorias`: administración de categorías (crear, modificar, desactivar y reactivar).
- `productos`: administración de productos (crear, modificar, desactivar y reactivar), stock crítico y actualización de stock para el vendedor.
- `pedidos`: creación de pedidos, cálculo del total, descuento de stock, historial y comprobante del cliente, y consulta y cambio de estado para administración y ventas.
- `reportes`: ventas por período, agrupadas por estado y por día.
- `OpenApiConfig.java`: configuración de OpenAPI y autenticación Bearer en Swagger.
- `src/main/resources/db/migration`: migraciones de Flyway.

Los módulos separan controladores, servicios y repositorios.
Los repositorios ejecutan SQL con parámetros mediante JdbcTemplate.
