# CoWorkHub

API REST para gestionar las reservas de una red de coworking, con un cliente web básico.

El sistema reemplaza una hoja de cálculo: impide reservas duplicadas (incluso con solicitudes simultáneas), controla las horas que cada miembro consume según su plan, calcula costos y cargos por cancelación con reglas fijas y limita a cada usuario a las acciones que le corresponden.

## Integrantes

Proyecto individual.

- Pedro Antonio Díaz

## Tecnologías utilizadas

| Área | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 4.1 (Web MVC, Data JPA, Validation, Actuator) |
| Seguridad | Spring Security, JWT firmado con HS256, contraseñas con BCrypt |
| Persistencia | Hibernate / JPA sobre MySQL 8.4 |
| Documentación | springdoc-openapi (Swagger UI y OpenAPI) |
| Frontend | HTML, CSS y JavaScript sin frameworks |
| Pruebas | JUnit 5 y colección de Postman |
| Herramientas | Maven, Docker |

## Arquitectura

La aplicación está organizada en capas. Cada capa tiene una responsabilidad y depende de la que está debajo.

```
Cliente (navegador, Postman, Swagger UI)
        |  HTTP + JSON
presentation   Controladores, DTO de entrada y salida, manejo de errores
        |
business       Servicios (interfaz e implementación), reglas de negocio, excepciones
        |
persistence    Entidades JPA, repositorios, enumeraciones
        |
      MySQL
```

Los paquetes `config` y `security` son transversales.

```
src/main/java/com/campuslands/coworkhub
├── config              Beans (Clock, PasswordEncoder), validación de configuración, OpenAPI
├── security            Reglas de acceso, emisión de JWT, verificación del dueño de un recurso
├── presentation
│   ├── controller      Endpoints REST
│   ├── dto             Records de entrada (request) y de salida (response)
│   └── exception       Manejador global de errores
├── business
│   ├── service         Interfaces
│   │   └── impl        Implementaciones transaccionales
│   ├── rule            Validaciones de reserva, cálculo de costos y cancelación
│   ├── mapper          Conversión de entidades a DTO
│   └── exception       Excepciones propias
└── persistence
    ├── entity          9 entidades
    ├── enums           Estados, tipos y roles
    └── repository      Repositorios de Spring Data

src/main/resources
├── application.properties
├── import.sql          Datos de prueba
└── static              Cliente web

docs/openapi.json       Contrato de la API
docs/evidencias         Capturas y resultados de pruebas
postman/                Colección con los escenarios de aceptación
```

Prácticas aplicadas:

- Las entidades nunca se exponen por la API; se usan DTO como `record`.
- Inyección de dependencias por constructor.
- Operaciones de escritura transaccionales.
- Listados con `@EntityGraph` para evitar el problema N+1.
- Autenticación sin estado (stateless).
- Un único formato de respuesta para todos los errores.

## Modelo de datos

| Entidad | Tabla | Relaciones |
|---|---|---|
| Location | locations | Una sede tiene muchas salas |
| Room | rooms | Pertenece a una sede; muchas a muchas con Equipment (`room_equipment`) |
| Equipment | equipment | Usado por salas |
| MembershipPlan | membership_plans | Un plan tiene muchos miembros |
| Member | members | Tiene un plan y, opcionalmente, una cuenta (uno a uno) |
| UserAccount | user_accounts | Cuenta de inicio de sesión de miembros y empleados |
| Booking | bookings | Pertenece a una sala y a un miembro |
| BookingItem | booking_items | Detalle de la reserva (cascade y orphanRemoval desde Booking) |
| AdditionalService | additional_services | Referenciado por los detalles |

## Requisitos previos

| Herramienta | Versión | Para qué |
|---|---|---|
| JDK | 21 o superior | Compilar y ejecutar |
| Docker Desktop | Reciente | Base de datos MySQL (opción recomendada) |
| MySQL | 8 | Alternativa a Docker |
| Git | Reciente | Obtener el código |
| Navegador | Actual | Cliente web y Swagger UI |
| Postman | Reciente | Opcional, para los escenarios de aceptación |

No es necesario instalar Maven: el proyecto incluye el wrapper `mvnw`.

## Instalación

1. Clonar o descargar el repositorio.
2. Abrir una terminal en la carpeta del proyecto (donde está `pom.xml`).
3. Descargar las dependencias y compilar:

```powershell
.\mvnw clean compile
```

En Linux o macOS se usa `./mvnw` en lugar de `.\mvnw`.

## Preparación de MySQL

### Opción A: Docker

Crear el contenedor (solo la primera vez):

```powershell
docker run -d --name coworkhub-mysql -e MYSQL_DATABASE=coworkhub -e MYSQL_USER=coworkhub -e MYSQL_PASSWORD=coworkhub -e MYSQL_ROOT_PASSWORD=root -p 3309:3306 -v coworkhub-datos:/var/lib/mysql mysql:8.4
```

Las siguientes veces basta con iniciarlo:

```powershell
docker start coworkhub-mysql
```

La primera vez conviene esperar a que `docker logs coworkhub-mysql` muestre `ready for connections`.

### Opción B: MySQL instalado

```sql
CREATE DATABASE coworkhub;
CREATE USER 'coworkhub'@'localhost' IDENTIFIED BY 'coworkhub';
GRANT ALL PRIVILEGES ON coworkhub.* TO 'coworkhub'@'localhost';
```

Un MySQL instalado usa normalmente el puerto 3306, así que se debe definir `DB_PORT=3306`.

No hay que crear tablas ni cargar datos a mano: al arrancar, Hibernate crea las tablas y ejecuta `src/main/resources/import.sql`.

## Configuración mediante variables de entorno

Todas son opcionales. Si no se definen, se usa el valor por defecto.

| Variable | Valor por defecto | Descripción |
|---|---|---|
| `DB_HOST` | `localhost` | Servidor de MySQL |
| `DB_PORT` | `3309` | Puerto de MySQL |
| `DB_NAME` | `coworkhub` | Nombre de la base de datos |
| `DB_USER` | `coworkhub` | Usuario de la base de datos |
| `DB_PASSWORD` | `coworkhub` | Contraseña de la base de datos |
| `JWT_SECRET` | Clave de desarrollo | Clave para firmar los tokens, mínimo 32 caracteres |
| `SERVER_PORT` | `8080` | Puerto de la aplicación |

Ejemplo en PowerShell, antes de arrancar:

```powershell
$env:DB_PORT = "3306"
```

```powershell
$env:JWT_SECRET = "una-clave-propia-de-al-menos-32-caracteres"
```

## Ejecución

### Backend

```powershell
.\mvnw spring-boot:run
```

La aplicación está lista cuando la consola muestra `Started ProyectoCoworkhubApplication`. Para detenerla: `Ctrl+C`.

### Frontend

No requiere instalación ni un servidor aparte. Los archivos de `src/main/resources/static` los sirve el mismo backend: con la aplicación en marcha, abrir http://localhost:8080.

### Direcciones locales

| Recurso | URL |
|---|---|
| Cliente web | http://localhost:8080 |
| Swagger UI | http://localhost:8080/doc/swagger-ui.html |
| OpenAPI | http://localhost:8080/v3/api-docs |
| Estado del servicio | http://localhost:8080/actuator/health |

### Usuarios de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| admin | admin123 | ADMIN |
| recepcion | recep123 | RECEPTIONIST |
| ana | ana123 | MEMBER |
| luis | luis123 | MEMBER |

Para usar Swagger UI: ejecutar `POST /auth/login`, copiar el token y pegarlo en el botón **Authorize**.

## Descripción de roles

| Rol | Permisos |
|---|---|
| ADMIN | Todo. Es el único que crea, modifica o elimina catálogos |
| RECEPTIONIST | Gestiona miembros y todas las reservas |
| MEMBER | Consulta catálogos y disponibilidad; gestiona solo sus reservas y ve solo su consumo |

## Endpoints

| Método y ruta | Descripción |
|---|---|
| `POST /auth/login` | Devuelve el JWT (vence en 60 minutos) |
| `GET /auth/perfil` | Usuario, rol y `miembroId` |
| `/api/sedes`, `/api/salas`, `/api/equipamientos`, `/api/servicios-adicionales`, `/api/planes` | CRUD de catálogos |
| `/api/miembros` | Registro, consulta, filtros, actualización, suspensión y eliminación |
| `GET /api/miembros/{id}/consumo?mes=yyyy-MM` | Horas incluidas, usadas, restantes y excedentes |
| `GET /api/disponibilidad` | Salas libres por sede, fecha y horario |
| `/api/reservas` | Creación, consulta, servicios, confirmación, cancelación y finalización |

El detalle completo está en Swagger UI y en `docs/openapi.json`.

Ejemplo de creación de una reserva:

```json
{
  "salaId": 2,
  "miembroId": 3,
  "inicio": "2030-06-03T09:00:00",
  "fin": "2030-06-03T10:00:00",
  "asistentes": 4,
  "servicios": [{ "servicioId": 1, "cantidad": 2 }]
}
```

## Reglas de negocio

| Código | Regla | Dónde se implementa |
|---|---|---|
| RN-01 | Sin cruces de horario, incluso con solicitudes simultáneas | `BookingServiceImpl`, bloqueo pesimista en `RoomRepository` |
| RN-02 | Duración de 30 minutos a 8 horas, en múltiplos de 30, el mismo día | `BookingRules` |
| RN-03 | Dentro del horario de la sede y con 1 hora de anticipación | `BookingRules` |
| RN-04 | Sala activa y capacidad suficiente | `BookingRules` |
| RN-05 | Solo reservan miembros activos | `BookingRules` |
| RN-06 | Límite de reservas activas según el plan | `BookingServiceImpl` |
| RN-07 | Horas incluidas sin costo, excedentes con descuento, precio de servicios congelado | `CostCalculator` |
| RN-08 | Cancelación sin cargo (24 h o más), 50 % (entre 24 y 2 h), no permitida (menos de 2 h) | `CancellationPolicy` |
| RN-09 | Transiciones de estado permitidas | `BookingServiceImpl` |
| RN-10 | Servicios modificables solo en reservas pendientes | `BookingServiceImpl` |
| RN-11 | Datos únicos | Servicios y restricciones de la base de datos |
| RN-12 | No se elimina nada en uso | Servicios |
| RN-13 | Acceso según rol y dueño del recurso | `@PreAuthorize` y `AccessControl` |

### Concurrencia

Al crear una reserva se bloquean las filas del miembro y de la sala (`SELECT ... FOR UPDATE`) antes de validar. Una segunda solicitud sobre la misma sala espera a que la primera termine y entonces detecta el cruce.

## Errores

Todos los errores responden con el mismo cuerpo:

```json
{ "error": "La sala ya esta reservada en ese horario", "codigo": "RN-01", "timestamp": "2030-06-03T13:00:00Z" }
```

| Código HTTP | Cuándo |
|---|---|
| 400 | Datos faltantes o con formato inválido |
| 401 | Sin token, token alterado o vencido, o credenciales incorrectas |
| 403 | Sin permiso |
| 404 | El recurso no existe |
| 409 | Regla de negocio violada o dato duplicado |

## Decisiones y supuestos

- Las entidades y tablas están en inglés. Las rutas, parámetros y campos JSON están en español, siguiendo el contrato del enunciado (`miembroId`, `codigo`).
- En la relación uno a uno, `Member` es el lado dueño (columna `user_account_id`).
- `Booking` tiene el campo adicional `cancelledAt` para saber si una cancelación devolvió las horas. Una cancelación tardía no las devuelve.
- Las horas incluidas se asignan en el orden en que se crean las reservas. Cancelar una reserva no recalcula el costo de las demás.
- Un servicio no puede repetirse dentro de una misma reserva.
- La zona horaria del negocio es `America/Bogota`.

## Pruebas

Pruebas unitarias y de arranque (requieren la base de datos activa):

```powershell
.\mvnw test
```

Escenarios de aceptación: importe `postman/coworkhub.postman_collection.json` en Postman y ejecute la colección completa. Reinicie la aplicación antes de cada ejecución, porque algunas reservas de prueba se calculan respecto a la hora de arranque.

## Evidencias de funcionamiento

### Pruebas

- [Resultado de las pruebas automáticas](docs/evidencias/pruebas-unitarias.txt): 7 pruebas, sin fallos.
- [Escenarios de aceptación](docs/evidencias/escenarios.txt): las solicitudes de la colección de Postman ejecutadas con un script de Node, 30 comprobaciones sin fallos.

### Inicio de sesión

![Inicio de sesión](docs/evidencias/01-inicio-sesion.jpg)

### Disponibilidad de salas

![Disponibilidad de salas](docs/evidencias/02-disponibilidad.jpg)

### Reservas de un miembro

![Reservas de un miembro](docs/evidencias/03-reservas-miembro.jpg)

### Consumo mensual

![Consumo mensual](docs/evidencias/04-consumo.jpg)

### Gestión de miembros

![Gestión de miembros](docs/evidencias/05-miembros.jpg)

### Swagger UI

![Swagger UI](docs/evidencias/06-swagger.jpg)

## Notas de seguridad

La configuración incluida es solo para desarrollo:

- La clave de firma JWT y las credenciales de la base de datos de `application.properties` son de ejemplo. En un entorno real se definen con variables de entorno (`JWT_SECRET`).
- `spring.jpa.hibernate.ddl-auto=create` borra los datos en cada arranque. En producción se usarían migraciones (Flyway o Liquibase).

## Solución de problemas

En Windows, si la carpeta del usuario contiene tildes o la letra ñ, Java puede fallar con `Unable to establish loopback connection`. La clase principal lo corrige usando la carpeta temporal del sistema.


## Payment

Se agregó el registro de pagos de las reservas. Un miembro puede pagar una reserva propia con `POST /api/reservas/{id}/pago`, indicando solo el medio de pago (`CASH`, `CARD` o `TRANSFER`). El valor lo toma el sistema del costo total de la reserva y la fecha se asigna automáticamente. Solo se pagan reservas completadas (`EX-01`) y cada una una sola vez (`EX-02`), algo que la base de datos también impide. Además, `GET /api/miembros/{id}/pagos` lista los pagos de un miembro y `GET /api/miembros/{id}/pagos/resumen` muestra cuántos hizo y cuánto pagó en total. Cada miembro ve únicamente los suyos, mientras que el administrador y la recepción pueden ver los de cualquiera. Los pagos se guardan en la tabla `payments` e `import.sql` incluye algunos de ejemplo.