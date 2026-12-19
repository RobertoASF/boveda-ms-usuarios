# boveda-ms-usuarios

Microservicio de usuarios de Bóveda Mítica: registro, inicio de sesión con JWT, recuperación de clave, perfil y administración de cuentas y roles. Puerto 8081, esquema Oracle `BOVEDA_USUARIOS`.

Lo generé con `boveda-arquetipo` 1.0.0:

```bash
mvn archetype:generate -DarchetypeGroupId=cl.boveda -DarchetypeArtifactId=boveda-microservicio-archetype \
  -DarchetypeVersion=1.0.0 -DgroupId=cl.boveda -DartifactId=boveda-ms-usuarios -Dversion=1.0.0 \
  -Dpackage=cl.boveda.usuarios -DnombreServicio=usuarios -Dpuerto=8081 -Desquema=BOVEDA_USUARIOS \
  -DinteractiveMode=false
```

## Roles

| Rol | Permisos en este microservicio |
| --- | --- |
| `CLIENTE` | Ver y editar su perfil y cambiar su clave |
| `MODERADOR` | Lo mismo que CLIENTE (modera el foro en ms-moderacion) |
| `ADMIN` | Además, listar, crear, editar, desactivar y eliminar usuarios y asignar roles |

## Endpoints

Todas las respuestas usan el formato `{exito, mensaje, datos, fecha}`.

| Método | Ruta | Acceso | Descripción |
| --- | --- | --- | --- |
| POST | `/api/auth/registro` | Público | Crea una cuenta con rol CLIENTE |
| POST | `/api/auth/login` | Público | Valida usuario o correo y clave, y devuelve el JWT |
| POST | `/api/auth/recuperar` | Público | Genera un código de 6 dígitos válido por 15 minutos |
| POST | `/api/auth/restablecer` | Público | Cambia la clave con el código de recuperación |
| GET | `/api/usuarios/me` | Autenticado | Perfil del usuario del token |
| PUT | `/api/usuarios/me` | Autenticado | Actualiza correo, nombre, apellido, teléfono y dirección |
| PUT | `/api/usuarios/me/clave` | Autenticado | Cambia la clave pidiendo la actual |
| GET | `/api/usuarios` | ADMIN | Lista todos los usuarios |
| GET | `/api/usuarios/{id}` | ADMIN | Detalle de un usuario |
| POST | `/api/usuarios` | ADMIN | Crea un usuario con cualquier rol |
| PUT | `/api/usuarios/{id}` | ADMIN | Edita datos, rol y estado activo |
| DELETE | `/api/usuarios/{id}` | ADMIN | Elimina un usuario |
| GET | `/api/roles` | ADMIN | Lista los roles |

Swagger UI: `http://localhost:8081/swagger-ui.html`.

## Token

El JWT se firma con HS256 usando `JWT_SECRETO`, el mismo secreto que validan los demás microservicios. Claims:

| Claim | Contenido |
| --- | --- |
| `sub` | Id del usuario |
| `nombre` | Nombre de usuario |
| `rol` | CLIENTE, MODERADOR o ADMIN |
| `exp` | Vencimiento (8 horas por defecto, configurable con `JWT_HORAS`) |

## Reglas de negocio

- La clave exige de 8 a 64 caracteres, una mayúscula, una minúscula, un número, un carácter especial y ningún espacio. El servicio informa todas las reglas incumplidas de una vez.
- El nombre de usuario y el correo se guardan en minúsculas y no se pueden repetir.
- Las claves se guardan con BCrypt.
- Una cuenta desactivada no puede iniciar sesión.
- Al pedir un código nuevo se invalidan los anteriores, y cada código sirve una sola vez.
- El proyecto no envía correos, así que `/api/auth/recuperar` devuelve el código en la respuesta para la demostración.
- Un administrador no puede eliminarse, desactivarse ni quitarse el rol ADMIN a sí mismo.

## Base de datos

Ejecutar conectado como `BOVEDA_USUARIOS`:

1. `db/01_esquema.sql`: tablas `roles`, `usuarios` y `codigos_recuperacion`.
2. `db/02_datos.sql`: los 3 roles y 3 cuentas de demostración.

| Usuario | Clave | Rol |
| --- | --- | --- |
| `admin` | `Admin#2026` | ADMIN |
| `moderador` | `Moderador#2026` | MODERADOR |
| `cliente` | `Cliente#2026` | CLIENTE |

## Variables de entorno

| Variable | Uso |
| --- | --- |
| `PUERTO` | Puerto HTTP (8081) |
| `DB_URL` | URL JDBC con `TNS_ADMIN` apuntando al Wallet |
| `DB_USUARIO` | Usuario del esquema (`BOVEDA_USUARIOS`) |
| `DB_CLAVE` | Clave del esquema |
| `JWT_SECRETO` | Secreto HS256 compartido con los demás microservicios |
| `JWT_HORAS` | Vigencia del token en horas |

## Ejecución

```bash
mvn spring-boot:run
```

Con Docker:

```bash
docker build -t boveda-ms-usuarios .
docker run -p 8081:8081 -v C:/Wallet_dbfullstack3:/wallet:ro \
  -e DB_URL="jdbc:oracle:thin:@dbfullstack3_tp?TNS_ADMIN=/wallet" \
  -e DB_CLAVE=... -e JWT_SECRETO=... boveda-ms-usuarios
```

## Pruebas y cobertura

```bash
mvn verify
```

Las pruebas usan H2 en modo Oracle y no necesitan la base real. Cubren el validador de claves, los servicios con Mockito, los controladores con MockMvc y la seguridad por rol, la emisión del JWT y las consultas del repositorio. JaCoCo falla el build bajo 80% de líneas; el reporte queda en `target/site/jacoco/index.html`.

```bash
mvn verify sonar:sonar -Dsonar.token=TU_TOKEN
```
