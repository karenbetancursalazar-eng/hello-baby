# Diseño y desarrollo de las API del proyecto — GA7-220501096-AA5-EV03

## 1. Objetivo

Documentar el diseño y la codificación de los servicios web REST necesarios para
el proyecto formativo **Hello Baby**, teniendo en cuenta las características del
software: autenticación de usuarios y administración de empleados de las áreas
de peluquería y barbería.

La documentación sigue los lineamientos generales de la evidencia
**GFPI-F-135 V02** y se versiona en el repositorio
`https://github.com/karenbetancursalazar-eng/hello-baby`.

### Alcance de esta entrega

Esta evidencia cubre los servicios necesarios para las funcionalidades ya
implementadas en el proyecto: **autenticación de usuarios** (AA5-EV01) y
**administración de empleados** (módulo JDBC/MVC de AA3-EV01). Los módulos de
clientes, servicios, citas y ganancias hacen parte del diseño general del
producto, pero todavía no tienen entidad, persistencia ni reglas de negocio
codificadas en el backend; por eso no se exponen servicios REST para ellos en
esta entrega.

La decisión es deliberada: la guía pide los servicios necesarios para el
software **a desarrollar en la evidencia**, no un catálogo completo de
funcionalidades futuras. Cuando esos módulos se implementen, seguirán el mismo
patrón documentado aquí (`@RestController` -> `@Service` -> repositorio) y se
agregarán a este mismo documento.

## 2. Arquitectura

```text
Cliente (Postman / front-end)
        |
        v
@RestController  ->  @Service  ->  EmpleadoRepository (JdbcTemplate) -> MySQL
   AuthController ->  AuthService -> usuarios en memoria (evidencia)
```

- **Controlador REST:** recibe JSON, valida la forma de la petición y traduce
  el resultado a códigos HTTP.
- **Servicio:** concentra las reglas de negocio y las validaciones.
- **Repositorio:** implementa la persistencia con consultas parametrizadas.
- **Modelo:** `Empleado` y los DTO de autenticación.

Convenciones:

- Base URL: `http://localhost:8081/hello-baby-springboot`
- `Content-Type: application/json` en todas las peticiones con cuerpo.
- Nombres de campos en español y formato `camelCase`.
- Fechas en ISO-8601 (`yyyy-MM-dd`).
- Errores con cuerpo uniforme: `{"mensaje":"..."}`.

## 3. Servicios de autenticación (`/api/auth`)

### 3.1 Registro de usuario

| Aspecto | Valor |
|---|---|
| Método | `POST` |
| Ruta | `/api/auth/register` |
| Descripción | Crea un usuario con contraseña firmada SHA-256 y sal aleatoria |
| Éxito | `201 Created` + `{"autenticado":true,"mensaje":"Registro satisfactorio.","usuario":"karen"}` |
| Error | `400 Bad Request` si faltan datos, la clave es corta o el usuario ya existe |

Cuerpo:

```json
{
  "usuario": "karen",
  "contrasena": "clave123"
}
```

> El campo `password` se acepta como alias de `contrasena`.

### 3.2 Inicio de sesión

| Aspecto | Valor |
|---|---|
| Método | `POST` |
| Ruta | `/api/auth/login` |
| Descripción | Verifica usuario y contraseña |
| Éxito | `200 OK` + `{"autenticado":true,"mensaje":"Autenticación satisfactoria.","usuario":"karen"}` |
| Error | `401 Unauthorized` si las credenciales son incorrectas; `400` si faltan campos |

Cuerpo:

```json
{
  "usuario": "karen",
  "contrasena": "clave123"
}
```

## 4. Servicios de empleados (`/api/empleados`)

### 4.1 Listar empleados

| Aspecto | Valor |
|---|---|
| Método | `GET` |
| Ruta | `/api/empleados` |
| Parámetro opcional | `tipo=peluqueria` o `tipo=barberia` |
| Descripción | Devuelve todos los empleados o los filtra por área |
| Éxito | `200 OK` + arreglo JSON de empleados |

Ejemplo: `GET /api/empleados?tipo=peluqueria`

Respuesta:

```json
[
  {
    "id": 1,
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
]
```

### 4.2 Consultar un empleado

| Aspecto | Valor |
|---|---|
| Método | `GET` |
| Ruta | `/api/empleados/{id}` |
| Descripción | Devuelve un empleado por su identificador |
| Éxito | `200 OK` + objeto `Empleado` |
| Error | `404 Not Found` si no existe; `400` si el id no es válido |

### 4.3 Registrar un empleado

| Aspecto | Valor |
|---|---|
| Método | `POST` |
| Ruta | `/api/empleados` |
| Descripción | Valida y registra un empleado; el id lo asigna MySQL |
| Éxito | `201 Created` + empleado creado y cabecera `Location` |
| Error | `400 Bad Request` si falla alguna validación |

Cuerpo:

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

Validaciones aplicadas por `EmpleadoService`:

- Nombres, apellidos, cédula, correo, rol y área son obligatorios.
- La cédula debe tener entre 8 y 10 dígitos.
- El correo debe tener formato válido.
- El área debe ser `peluqueria` o `barberia`.

### 4.4 Actualizar un empleado

| Aspecto | Valor |
|---|---|
| Método | `PUT` |
| Ruta | `/api/empleados/{id}` |
| Descripción | Reemplaza los datos de un empleado existente |
| Éxito | `200 OK` + empleado actualizado |
| Error | `404 Not Found` si no existe; `400` si falla la validación |

Cuerpo: el mismo del registro. El `id` se toma de la URL.

### 4.5 Eliminar un empleado

| Aspecto | Valor |
|---|---|
| Método | `DELETE` |
| Ruta | `/api/empleados/{id}` |
| Descripción | Elimina el empleado y sus citas en la misma transacción |
| Éxito | `204 No Content` |
| Error | `404 Not Found` si no existe; `400` si el id no es válido |

## 5. Resumen de endpoints

| Método | Ruta | Éxito |
|---|---|---|
| `POST` | `/api/auth/register` | `201` |
| `POST` | `/api/auth/login` | `200` |
| `GET` | `/api/empleados` | `200` |
| `GET` | `/api/empleados/{id}` | `200` |
| `POST` | `/api/empleados` | `201` |
| `PUT` | `/api/empleados/{id}` | `200` |
| `DELETE` | `/api/empleados/{id}` | `204` |

## 6. Clases involucradas

```text
com.hellobaby.controller.AuthController        -> /api/auth
com.hellobaby.controller.EmpleadoApiController -> /api/empleados (AA5-EV03)
com.hellobaby.service.AuthService              -> firma y autenticación
com.hellobaby.service.EmpleadoService          -> validaciones y transacciones
com.hellobaby.repository.EmpleadoRepository    -> contrato CRUD
com.hellobaby.repository.JdbcEmpleadoRepository -> JdbcTemplate
com.hellobaby.dto.Credenciales                 -> entrada de autenticación
com.hellobaby.dto.RespuestaAutenticacion       -> salida de autenticación
com.hellobaby.model.Empleado                   -> entidad empleado
```

## 7. Pruebas

- `AuthServiceTest` y `AuthControllerTest`: registro, login y códigos HTTP.
- `EmpleadoRepositoryTest`: CRUD y borrado de citas con H2.
- `EmpleadoControllerTest`: vistas y redirecciones MVC.
- `EmpleadoApiControllerTest`: los 5 servicios REST con MockMvc
  (`200`, `201`, `204`, `400` y `404`).

Ejecución:

```powershell
mvn -q test
```

## 8. Versionamiento

El código se encuentra en la rama `main` del repositorio público:

```text
https://github.com/karenbetancursalazar-eng/hello-baby
```

Cada entrega se identifica con un commit propio y el archivo
`enlace_repositorio.txt` incluido en el ZIP referencia el commit correspondiente.

> Los usuarios de autenticación se guardan en memoria solo para la evidencia;
> en producción se recomienda BCrypt y persistencia en MySQL.
