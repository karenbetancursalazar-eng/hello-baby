# Hello Baby — Backend Spring Boot (AA3-EV01, AA5-EV01, AA5-EV02 y AA5-EV03)

Codificación del módulo **Empleados** con **Spring Boot 3.3.5**, Spring MVC,
JdbcTemplate y transacciones declarativas, y del servicio web de
**registro e inicio de sesión** solicitado en AA5-EV01. Se conservan el diseño
original (`empleados.html`, `css/styles.css`, `js/empleados.js`) y la base MySQL
`hello_baby`.

El trabajo se realizó en una carpeta separada para no modificar el WAR de AA2.
La migración sigue el plan por capas de la EV02: vista, controlador, servicio,
repositorio y modelo. Los documentos y scripts citados abajo se incluyen en este ZIP.

## Artefactos usados

- `backend-java/docs/01_estandares_codificacion.md`: paquetes, nombres y Javadoc.
- `backend-java/docs/02_plan_de_trabajo.md`: organización por capas.
- `backend-java/docs/03_historias_de_usuario.md` y `04_casos_de_uso.md`:
  registro, edición y eliminación de empleados.
- `backend-java/docs/05_diagrama_de_clases.md`: entidad, repositorio y servicio.
- `docs/06_diseno_servicio_web.md`: endpoints, formato de respuesta y flujo AA5-EV01.
- `docs/07_diseno_api_proyecto.md`: diseño y documentación de todas las API del proyecto (AA5-EV03).

## Estructura

```text
src/main/java/com/hellobaby/
├── HelloBabyApplication.java              arranque de la aplicación
├── controller/EmpleadoController.java     rutas GET y POST del módulo Empleados
├── controller/AuthController.java         servicios REST /api/auth (AA5-EV01)
├── controller/EmpleadoApiController.java  servicios REST /api/empleados (AA5-EV03)
├── dto/Credenciales.java                  usuario y contraseña recibidos
├── dto/RespuestaAutenticacion.java        respuesta JSON uniforme
├── service/AuthService.java               registro, firma y autenticación
├── service/EmpleadoService.java           validaciones y @Transactional
├── repository/EmpleadoRepository.java     contrato CRUD
├── repository/JdbcEmpleadoRepository.java implementación con JdbcTemplate
└── model/Empleado.java                    entidad
src/main/webapp/
├── WEB-INF/views/empleados.jsp            vista con JSTL
├── css/styles.css                         diseño original
└── js/empleados.js                        comportamiento original
src/test/                                  pruebas con H2 y MockMvc
```

## Servicio web de autenticación (AA5-EV01)

Se implementó con `@RestController` bajo el prefijo `/api/auth`:

| Método | Ruta | Éxito | Error |
|---|---|---|---|
| `POST` | `/api/auth/register` | `201 Created` + `Registro satisfactorio.` | `400 Bad Request` si faltan datos o el usuario ya existe |
| `POST` | `/api/auth/login` | `200 OK` + `Autenticación satisfactoria.` | `401 Unauthorized` + `Error en la autenticación...` |

Cuerpo JSON admitido (también se acepta `password` como alias de `contrasena`):

```json
{
  "usuario": "karen",
  "contrasena": "clave123"
}
```

Ejemplo de uso en PowerShell:

```powershell
$base = 'http://localhost:8081/hello-baby-springboot/api/auth'
$cuerpo = '{"usuario":"karen","contrasena":"clave123"}'

Invoke-RestMethod -Method Post -Uri "$base/register" -ContentType 'application/json' -Body $cuerpo
Invoke-RestMethod -Method Post -Uri "$base/login" -ContentType 'application/json' -Body $cuerpo
```

> Para la evidencia los usuarios se guardan en memoria y las contraseñas se
> firman con SHA-256 y sal aleatoria; no se almacenan en texto plano. En
> producción se recomienda BCrypt y persistencia en MySQL.

## API REST de empleados (AA5-EV03)

Se implementó con `@RestController` bajo el prefijo `/api/empleados`:

| Método | Ruta | Éxito | Error |
|---|---|---|---|
| `GET` | `/api/empleados` | `200 OK` + lista (acepta `?tipo=peluqueria|barberia`) | — |
| `GET` | `/api/empleados/{id}` | `200 OK` + empleado | `404` si no existe, `400` si el id es inválido |
| `POST` | `/api/empleados` | `201 Created` + empleado y cabecera `Location` | `400` si falla la validación |
| `PUT` | `/api/empleados/{id}` | `200 OK` + empleado actualizado | `404` si no existe, `400` si falla la validación |
| `DELETE` | `/api/empleados/{id}` | `204 No Content` | `404` si no existe |

Cuerpo JSON para `POST` y `PUT`:

```json
{
  "nombres": "Karen",
  "apellidos": "Salazar",
  "cedula": "1234567890",
  "correo": "karen@hellobaby.com",
  "whatsapp": "3001234567",
  "rol": "Estilista",
  "tipo": "peluqueria",
  "fechaNacimiento": "2000-01-01",
  "activo": true
}
```

> El detalle completo de cada servicio, sus validaciones y ejemplos está en
> `docs/07_diseno_api_proyecto.md`.

## Ejecutar

```powershell
# Crear la base con los scripts de backend-java/database/ antes de arrancar.
$env:DB_URL='jdbc:mysql://localhost:3306/hello_baby?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:DB_USER='root'
$env:DB_PASSWORD=''
mvn spring-boot:run
```

Pantalla:

```text
http://localhost:8081/hello-baby-springboot/empleados
```

También se puede generar el WAR:

```powershell
mvn -q test
mvn -q package
java -jar target/hello-baby-springboot.war
```

> La contraseña se toma de `DB_PASSWORD`; `db.properties` no se versiona.

## Pruebas

- `EmpleadoRepositoryTest`: CRUD y borrado de citas con H2.
- `EmpleadoControllerTest`: modelo de la JSP y redirecciones con MockMvc.
- `AuthServiceTest`: registro, login correcto, clave incorrecta, duplicados y validación.
- `AuthControllerTest`: códigos `201`, `200`, `401`, `400` y alias `password`.
- `EmpleadoApiControllerTest`: servicios REST `200`, `201`, `204`, `400` y `404` (AA5-EV03).

```powershell
mvn -q test
```

Al ejecutarlas pasan las 24 pruebas sin fallos.
