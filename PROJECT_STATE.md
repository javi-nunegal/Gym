# PROJECT_STATE.md - Estado y Memoria Técnica del Proyecto

> **Documento de consulta obligatoria para Agentes de IA y Desarrolladores.**  
> Este archivo resume el estado actual, arquitectura, decisiones de diseño, entidades, repositorios y servicios ya implementados en el proyecto.

---

## 1. Identidad y Ficha Técnica

- **Dominio:** Sistema de Gestión de Gimnasio / Centros Deportivos (*Gym Management API*).
- **Paquete base:** `com.example.gym`
- **Lenguaje:** Java 21 (JDK: `C:\Users\JavierRodriguezRodri\.jdks\ms-21.0.12.1`)
- **Framework:** Spring Boot 4.2.0
- **Persistencia:** Spring Data JPA, Hibernate ORM 7, MySQL Connector/J
- **Auditoría:** Hibernate Envers (`org.hibernate.orm:hibernate-envers`)
- **Motor de Vistas / Templates:** Thymeleaf (`spring-boot-starter-thymeleaf`) para renderizado del servidor (SSR) y fragmentos HTML
- **Mappers:** MapStruct 1.6.3 (`org.mapstruct:mapstruct`) con `lombok-mapstruct-binding`
- **Criptografía de Contraseñas:** `spring-security-crypto` (`BCryptPasswordEncoder` configurado en `PasswordConfig`)
- **Puerto de la Aplicación:** `8081` (configurado en `application.properties`)
- **Base de Datos Local:**
  - Motor: MySQL 8.0 en contenedor Docker (`mysql-devpem`)
  - Host/Puerto: `127.0.0.1:3307`
  - Base de datos: `gimnasio`
  - Credenciales: `root` / `root`
  - Estrategia DDL: `spring.jpa.hibernate.ddl-auto=update`

---

## 2. Decisiones Clave de Arquitectura

1. **Modelo de Dominio Anémico (*Anemic Domain Model*):**
   - Las entidades en `com.example.gym.entity` son **contenedores puros de datos** con `@Getter`, `@Setter` (o `@Data`), `@NoArgsConstructor`, `@AllArgsConstructor`, `@Builder` y mapeo JPA.
   - **No contienen métodos de lógica de negocio**. Toda la lógica de negocio, validaciones cruzadas, comprobaciones de horario y cálculos residen en la capa de servicios (`com.example.gym.service.impl`).
2. **Estrategia de Auditoría (Hibernate Envers):**
   - **Auditadas (`@Audited`):** `PlanSuscripcion` (`plan_suscripciones_aud`), `Usuario` (`usuario_aud`), y contratos que sufren mutación de estado a lo largo del tiempo.
   - **Sin auditar (*Append-Only*):** `Pago` y `Acceso`. Actúan como tablas de eventos/log inmutables para optimizar almacenamiento y velocidad de escritura.
3. **Estrategia de Claves Primarias:**
   - Todas las entidades usan clave primaria autoincremental de tipo `Long id` con `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
   - Los repositorios heredan de `JpaRepository<Entidad, Long>`.
4. **Validaciones en Dos Niveles:**
   - La capa de servicio valida unicidad e invariantes lanzando `BusinessRuleException` para devolver respuestas HTTP amigables (evitando errores 500 no controlados).
   - La base de datos mantiene restricciones `UNIQUE` como salvaguarda definitiva de integridad referencial.
5. **Transaccionalidad:**
   - Servicios anotados con `@Transactional` en métodos de modificación y `@Transactional(readOnly = true)` en métodos de consulta.

---

## 3. Inventario del Código Implementado (Fase MVP)

### 3.1. Entidades (`com.example.gym.entity`)
- **`Usuario`** (tabla `usuario`):
  - `id` (Long), `nombre` (varchar 50), `dni` (varchar 9, unique, obligatorio - identificador para login), `email` (varchar 255, unique, opcional/nullable), `password`, `pais`, `telefono`.
- **`PlanSuscripcion`** (tabla `plan_suscripciones`):
  - `id` (Long), `nombre` (unique, varchar 100), `precio` (decimal 10,2), `ciclo` (enum `CicloPlan`), `accesoSala` (boolean), `accesoClases` (boolean), `horaInicio` (LocalDateTime), `horaFin` (LocalDateTime), `activo` (boolean, default true).
- **`SuscripcionUsuario`** (tabla `suscripcion_usuario`, `@Audited` -> `suscripcion_usuario_aud`):
  - `id` (Long), `usuario` (`@ManyToOne Usuario`), `plan` (`@ManyToOne PlanSuscripcion`), `estado` (enum `EstadoSuscripcion`), `fechaInicio` (LocalDateTime), `fechaFin` (LocalDateTime).
- **`Pago`** (tabla `pagos`):
  - `id` (Long), `usuario` (`@ManyToOne Usuario`), `suscripcion` (`@ManyToOne SuscripcionUsuario`, opcional), `concepto` (String), `cantidad` (decimal 10,2), `fechaPago` (LocalDateTime).
- **`Acceso`** (tabla `accesos`):
  - `id` (Long), `usuario` (`@ManyToOne Usuario`), `checkIn` (LocalDateTime), `checkOut` (LocalDateTime).
- **`Actividad`** (tabla `actividades`):
  - `id` (Long), `nombre` (unique, varchar 100), `descripcion` (varchar 255), `duracion` (Integer en minutos).
- **`Sala`** (tabla `salas`):
  - `id` (Long), `nombre` (unique, varchar 100), `capacidadTotal` (Integer).
- **`Instructor`** (tabla `instructores`):
  - `id` (Long), `nombre` (varchar 100), `telefono` (varchar 30), `especialidades` (varchar 255), `activo` (boolean, default true).
- **`Clase`** (tabla `clases`):
  - `id` (Long), `actividad` (`@ManyToOne Actividad`), `sala` (`@ManyToOne Sala`), `instructor` (`@ManyToOne Instructor`), `fechaInicio` (LocalDateTime), `fechaFin` (LocalDateTime), `capacidad` (Integer).
- **`Reserva`** (tabla `reservas`, `@Audited` -> `reservas_aud`, unique `(id_clase, id_usuario)`):
  - `id` (Long), `clase` (`@ManyToOne Clase`, `RelationTargetAuditMode.NOT_AUDITED`), `usuario` (`@ManyToOne Usuario`), `fechaCreacion` (LocalDateTime), `estado` (enum `EstadoReserva`).

### 3.2. Enums (`com.example.gym.entity.enums`)
- **`CicloPlan`**: `MENSUAL(1)`, `TRIMESTRAL(3)`, `ANUAL(12)`.
- **`EstadoSuscripcion`**: `ACTIVA`, `CADUCADA`, `CANCELADA`.
- **`EstadoReserva`**: `CONFIRMADA`, `ESPERA`, `CANCELADA`.
- **`EstadoInvitacion`**: `PENDIENTE`, `USADA`, `CADUCADA` *(reservado para futuro módulo de pases/invitaciones)*.

### 3.3. DTOs y Excepciones (`com.example.gym.dto` y `exception`)
- **DTOs de Usuario y Autenticación:**
  - `UsuarioRegistroRequestDTO`: Validaciones `@NotBlank` para nombre, password y DNI (`@Pattern` 8 dígitos + letra); `email` opcional con validación de formato `@Email`.
  - `UsuarioActualizarRequestDTO`: `email` opcional con validación `@Email`, teléfono y país.
  - `UsuarioResponseDTO`: Datos de socio sin exponer credenciales.
  - `LoginRequestDTO`: Autenticación por `dni` (`@NotBlank`) y `password` (`@NotBlank`).
- **DTOs de Plan de Suscripción:**
  - `PlanRequestDTO`: Validaciones `@NotBlank`, `@Positive`, `@NotNull` para tarifa y ciclo.
  - `PlanResponseDTO`: Datos de tarifa completos con ID.
- **DTOs de Suscripción:**
  - `ContratarPlanRequestDTO`: `@NotNull` para `usuarioId` y `planId`.
  - `SuscripcionResponseDTO`: Estructura plana para evitar serializar grafos JPA complejos.
- **DTOs de Pago:**
  - `PagoRegistroRequestDTO`: `@NotNull`, `@Positive` para importe y concepto.
  - `PagoResponseDTO`: Historial de cobro detallado.
- **DTOs de Acceso y Aforo:**
  - `AccesoRegistroRequestDTO`: `@NotNull` para `usuarioId`.
  - `AccesoResponseDTO`: Datos de entrada/salida.
  - `AforoResponseDTO`: Conteo de socios en tiempo real.
- **DTOs de Clases y Reservas:**
  - `ActividadResponseDTO`, `SalaResponseDTO`, `InstructorResponseDTO`: Catálogos para programación de clases.
  - `ClaseRequestDTO`: Validaciones `@NotNull` y `@Positive` para `actividadId`, `salaId`, `instructorId`, `fechaInicio` y `capacidad`.
  - `ClaseResponseDTO`: Datos aplanados de la clase con `plazasOcupadas`, `enEspera` y `getPlazasDisponibles()`.
  - `ReservaResponseDTO`: Datos aplanados de la reserva del socio.
- **Manejo Global de Excepciones:**
  - `ResourceNotFoundException`: Mapea a HTTP 404.
  - `BusinessRuleException`: Mapea a HTTP 400.
  - `GlobalExceptionHandler`: `@ControllerAdvice` MVC que redirige a `/login` ante `ServletRequestBindingException` si falta la sesión y renderiza `templates/error.html` con el código HTTP correspondiente ante errores no capturados (400, 404, 409, 500).

### 3.4. Repositorios (`com.example.gym.repository`)
- **`PlanSuscripcionRepository`**: `findByActivoTrue`, `findByCicloAndActivoTrue`, `findByNombreIgnoreCase`, `existsByNombreIgnoreCase`, `findByAccesoClasesTrueAndActivoTrue`.
- **`UsuarioRepository`**: `findByEmail`, `findByDni`, `existsByEmail`, `existsByDni`, `findByNombreContainingIgnoreCase`.
- **`SuscripcionUsuarioRepository`**: `findByUsuarioIdOrderByFechaInicioDesc`, `findByUsuarioIdAndEstado`, `findFirstByUsuarioIdAndEstadoOrderByFechaFinDesc`, `existsByUsuarioIdAndEstado`, `findByEstadoAndFechaFinBefore`.
- **`PagoRepository`**: `findByUsuarioIdOrderByFechaPagoDesc`, `findBySuscripcionIdOrderByFechaPagoDesc`, `findByFechaPagoBetweenOrderByFechaPagoDesc`.
- **`AccesoRepository`**: `findByUsuarioIdOrderByCheckInDesc`, `findFirstByUsuarioIdAndCheckOutIsNullOrderByCheckInDesc`, `countByCheckOutIsNull` (aforo en tiempo real), `findByCheckInBetweenOrderByCheckInDesc`.
- **`ActividadRepository`**, **`SalaRepository`**, **`InstructorRepository`**: Catálogos para programación de sesiones.
- **`ClaseRepository`**: `findByFechaInicioAfterOrderByFechaInicioAsc`, `findAllByOrderByFechaInicioAsc` (con `@EntityGraph`).
- **`ReservaRepository`**: `findByClaseIdAndUsuarioId`, `countByClaseIdAndEstado`, `findFirstByClaseIdAndEstadoOrderByFechaCreacionAsc` (promoción FIFO de lista de espera), `findByUsuarioIdOrderByFechaCreacionDesc`.

### 3.5. Servicios (`com.example.gym.service` e `impl`)
Los servicios encapsulan el dominio y los mappers MapStruct. Reciben DTOs de petición, los transforman a entidades JPA para persistir, y devuelven DTOs de respuesta a la capa web:
- **`PlanSuscripcionService`**: Gestión de tarifas operando con `PlanRequestDTO` y `PlanResponseDTO`, control de franja horaria (`permiteAccesoEnHorario`).
- **`UsuarioService`**: Registro con `UsuarioRegistroRequestDTO`, consultas y actualizaciones con `UsuarioActualizarRequestDTO`, devolviendo siempre `UsuarioResponseDTO`. Verificación de credenciales con `verificarCredenciales`.
- **`SuscripcionUsuarioService`**: Alta con `ContratarPlanRequestDTO`, cancelación, renovación y consulta activa/historial devolviendo `SuscripcionResponseDTO`. Al contratar o renovar un plan registra automáticamente el `Pago` asociado mediante `PagoService` dentro de la misma transacción.
- **`PagoService`**: Registro de cobro a partir de `PagoRegistroRequestDTO` y consultas de facturación devolviendo `PagoResponseDTO`.
- **`AccesoService`**: Control de tornos a partir de `AccesoRegistroRequestDTO` devolviendo `AccesoResponseDTO` y conteo de aforo como `AforoResponseDTO`.
- **`ClaseService`**: Listado de clases próximas/todas con ocupación en vivo, creación validando aforo de sala y duración automática, baja y consulta de catálogos (`actividades`, `salas`, `instructores`).
- **`ReservaService`**: Reserva validando suscripción activa, `accesoClases` y franja horaria; asignación automática de `CONFIRMADA` o `ESPERA`; cancelación con promoción FIFO automática del primero en espera.
- **`SeedDataService`**: Servicio de precarga de datos iniciales leyendo archivos CSV en `classpath:seed/` (`usuarios.csv`, `planes.csv`, `suscripciones.csv`, `actividades.csv`, `salas.csv`, `instructores.csv`) más clases próximas de ejemplo, invocado mediante el bean `CommandLineRunner poblarData` en `DemoApplication.java`.

### 3.6. Mappers MapStruct (`com.example.gym.mapper`)
Interfaces generadas en tiempo de compilación con MapStruct 1.6.3 (`@Mapper(componentModel = "spring")`), inyectadas y utilizadas exclusivamente dentro de la capa de servicio (`service.impl`):
- **`UsuarioMapper`**: Mapeo bidireccional entre `Usuario`, `UsuarioRegistroRequestDTO` y `UsuarioResponseDTO`.
- **`PlanSuscripcionMapper`**: Mapeo bidireccional entre `PlanSuscripcion`, `PlanRequestDTO` y `PlanResponseDTO`.
- **`SuscripcionUsuarioMapper`**: `@Mapping` declarativo para aplanar relaciones `Usuario` y `PlanSuscripcion` a `SuscripcionResponseDTO`.
- **`PagoMapper`**: Mapeo bidireccional entre `Pago`, `PagoRegistroRequestDTO` y `PagoResponseDTO`.
- **`AccesoMapper`**: Mapeo de `Acceso` a `AccesoResponseDTO` (individual y lista).
- **`ClaseMapper`**: Mapeo de `Clase`, `Actividad`, `Sala` e `Instructor` a sus respectivos DTOs de respuesta.
- **`ReservaMapper`**: Mapeo de `Reserva` a `ReservaResponseDTO` aplanando clase y socio.

### 3.7. Controladores MVC (`com.example.gym.controller`)
Controladores web estándar de Spring MVC (`@Controller`) ultra-ligeros. No inyectan ningún mapper ni manipulan entidades JPA; solo orquestan peticiones web, validan formularios y delegan en los servicios intercambiando DTOs:
- **`AuthController`** (`/login`, `/`, `/logout`): Validación de credenciales mediante `usuarioService.verificarCredenciales(...)`, almacenamiento de `UsuarioResponseDTO` en sesión HTTP (`usuarioLogueado`) e invalidación de sesión al salir.
- **`UsuarioController`** (`/usuarios`): Listado general, formulario de alta, guardado con `UsuarioRegistroRequestDTO` y eliminación.
- **`PlanSuscripcionController`** (`/planes`): Catálogo de planes, creación y edición de tarifas con `PlanRequestDTO`, y activación/desactivación.
- **`SuscripcionController`** (`/suscripciones`): Panel de contratación (`ContratarPlanRequestDTO`), cancelación y renovación de tarifas para socios, con inyección directa del socio mediante `@SessionAttribute("usuarioLogueado")` sin comprobaciones manuales de nulos.
- **`PagoController`** (`/pagos`): Pantalla de solo lectura del socio autenticado (`@SessionAttribute("usuarioLogueado")`) con su historial personal de pagos.
- **`AccesoController`** (`/accesos`): Pantalla del socio autenticado (`@SessionAttribute("usuarioLogueado")`) con aforo actual, registro de entrada/salida propia e historial personal de accesos.
- **`ClaseController`** (`/clases`): Portal del socio (próximas clases, reserva/lista de espera y cancelación con `@SessionAttribute("usuarioLogueado")`) y gestión de programación (`/clases/gestion`, `/clases/nuevo`, `/clases/guardar`, `/clases/{id}/eliminar`).

---

## 4. Estado de Verificación y Testing

- **Maven Wrapper:** Ejecutar siempre con `.\mvnw.cmd` (en PowerShell).
- **Entorno JDK:** Recordar fijar `$env:JAVA_HOME = 'C:\Users\JavierRodriguezRodri\.jdks\ms-21.0.12.1'`.
- **Resultado actual del comando `.\mvnw.cmd test`:**
  - **`BUILD SUCCESS`**
  - Hibernate Envers y HikariCP inicializan limpiamente contra MySQL Docker (`127.0.0.1:3307`).

---

## 5. Próximos Pasos Pendientes (Roadmap)

1. **Vistas y Plantillas Thymeleaf (`src/main/resources/templates/`):**
   - ✅ `fragments/head.html` y `fragments/navbar.html` (fragmentos compartidos de `<head>` y barra de navegación MYGYM).
   - ✅ `login.html` (completada con estilo e iconos de `assets/`).
   - ✅ `suscripciones/index.html` (pantalla principal del socio adaptando el diseño con `Black-Navbar.css`, panel de suscripción, horarios/accesos y catálogo de planes).
   - ✅ `accesos/index.html` (pantalla del socio con aforo actual, horarios, registro de entrada/salida propia e historial personal de accesos).
   - ✅ `pagos/index.html` (pantalla de solo lectura del socio con resumen de cuenta e historial de cobros).
   - ✅ `planes/lista.html` y `planes/formulario.html` (catálogo de tarifas, alta/edición de planes y activación/desactivación).
   - ✅ `usuarios/lista.html` y `usuarios/formulario.html` (listado de socios, alta con validaciones y baja).
   - ✅ `clases/index.html`, `clases/lista.html` y `clases/formulario.html` (reservas del socio con lista de espera y programación de sesiones).
   - ✅ `error.html` (página HTML de error renderizada por `GlobalExceptionHandler`).
2. **Módulos Futuros (Fase 2):**
   - ✅ Módulo de Clases y Reservas (`Actividad`, `Sala`, `Instructor`, `Clase`, `Reserva`).
   - Módulo de Invitaciones (`Invitacion`).
   - Seguridad y Autenticación Spring Security.
