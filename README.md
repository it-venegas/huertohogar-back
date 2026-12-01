# Huerto Hogar - Backend

API REST con Spring Boot 4.1.2, Java 17 o superior, Spring Security + JWT,
Spring Data JPA (H2 o MySQL) y Swagger (springdoc-openapi 3.2.0).

## Ejecutar en Visual Studio Code
1. Instala un JDK 17 o 21 y las extensiones "Extension Pack for Java" y
   "Spring Boot Extension Pack".
2. File > Open Folder y elige esta carpeta (`backend`).
3. Espera a que Maven descargue las dependencias (necesita internet).
4. Abre `HuertoHogarApplication.java` y presiona **Run**.

- Swagger: http://localhost:8080/swagger-ui/index.html
- API: http://localhost:8080/api/v1/productos
- Consola H2: http://localhost:8080/h2-console (URL `jdbc:h2:file:./data/huertohogar`, usuario `sa`, sin clave)

## Cuentas de prueba
| Rol | Correo | Clave |
|---|---|---|
| ADMINISTRADOR | admin@duoc.cl | admin123 |
| VENDEDOR | vendedor@duoc.cl | venta123 |
| CLIENTE | cliente@gmail.com | cliente1 |

## Usar MySQL
Con MySQL encendido, define las variables de entorno `SPRING_PROFILES_ACTIVE=mysql`
y `DB_PASSWORD=tu_clave` (en VS Code, en la propiedad `env` de `.vscode/launch.json`).

## Estructura (`src/main/java/cl/huertohogar/backend`)
| Carpeta | Contenido |
|---|---|
| `controller` | Recibe las peticiones HTTP |
| `services` | Reglas de negocio |
| `repository` | Consultas a la base de datos |
| `models/entities` | Clases que representan las tablas |
| `models/dto` | Datos de entrada y salida |
| `security` | `SecurityConfig` (permisos, CORS y Swagger), `JwtConfig` y `JwtService` |
| `config` | Datos iniciales |
| `excepcion` | Manejo de errores |

## Pruebas
Panel **Testing** de VS Code, o `mvn test` si tienes Maven instalado.

## Endpoints
| Metodo | Ruta | Quien puede | Respuestas |
|---|---|---|---|
| POST | /api/v1/auth/registro | Publico | 201, 400, 409 |
| POST | /api/v1/auth/login | Publico | 200, 400, 401 |
| POST | /api/v1/auth/refresh | Cookie | 200, 401 |
| POST | /api/v1/auth/logout | Cookie | 204 |
| GET | /api/v1/categorias | Publico | 200 |
| GET | /api/v1/productos | Publico | 200 |
| GET | /api/v1/productos/{id} | Publico | 200, 404 |
| POST | /api/v1/productos | Administrador | 201, 400, 401, 403, 409 |
| PUT | /api/v1/productos/{id} | Administrador | 200, 400, 401, 403, 404, 409 |
| DELETE | /api/v1/productos/{id} | Administrador | 204, 401, 403, 404, 409 |
| POST | /api/v1/boletas | Cliente, Administrador | 201, 400, 401, 403, 409 |
| GET | /api/v1/boletas | Administrador, Vendedor | 200, 401, 403 |
| GET | /api/v1/boletas/{id} | Administrador, Vendedor | 200, 401, 403, 404 |
| GET | /api/v1/usuarios | Administrador | 200, 401, 403 |
| GET | /api/v1/usuarios/{id} | Administrador | 200, 401, 403, 404 |
| POST | /api/v1/usuarios | Administrador | 201, 400, 401, 403, 409 |
| PUT | /api/v1/usuarios/{id} | Administrador | 200, 400, 401, 403, 404, 409 |
| DELETE | /api/v1/usuarios/{id} | Administrador | 204, 401, 403, 404, 409 |

## Compilación
`mvn clean package` genera `target/backend-0.1.0.jar` (requiere Maven; el proyecto no incluye `mvnw`).

El perfil `prod` usa MySQL y requiere las variables `DB_USER`, `DB_PASSWORD` y `JWT_SECRET` (32 caracteres o más). En ese perfil las cuentas de prueba están desactivadas.
