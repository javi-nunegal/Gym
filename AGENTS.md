# AGENTS.md - Guía de Desarrollo para Agentes de IA

Este documento contiene directrices, convenciones, arquitectura y comandos esenciales para que cualquier agente de Inteligencia Artificial (o desarrollador) trabaje de manera eficiente y consistente en este repositorio.

> 📌 **Estado Actual del Proyecto:** Para consultar las entidades, repositorios, servicios y decisiones de diseño ya implementadas, revisar obligatoriamente el archivo [PROJECT_STATE.md](file:///C:/wamp64/CODIGO/demo/PROJECT_STATE.md).

---

## 1. Visión General del Proyecto

- **Nombre del proyecto:** `demo` (Gestión de Gimnasio / *MYGYM*)
- **Paquete base:** `com.example.gym`
- **Tipo de proyecto:** Aplicación web monolítica Spring Boot MVC con renderizado en servidor (**Thymeleaf SSR** + Bootstrap)
- **Lenguaje:** Java 21 (JDK en `C:\Users\JavierRodriguezRodri\.jdks\ms-21.0.12.1`)
- **Framework:** Spring Boot 4.2.0
- **Gestor de dependencias:** Apache Maven (usar wrapper `mvnw.cmd` en Windows / `mvnw` en Unix)
- **Persistencia / Base de Datos:** Spring Data JPA / Hibernate ORM 7, Hibernate Envers, MySQL Connector/J
- **Mappers y Seguridad:** MapStruct 1.6.3 (`lombok-mapstruct-binding`), `spring-security-crypto` (`BCryptPasswordEncoder`)
- **Base de Datos en Docker:** Contenedor `mysql-devpem` en `127.0.0.1:3307`, base de datos `gimnasio`, usuario `root`, password `root`
- **Puerto de la aplicación:** `8081` (configurado en `application.properties`)

---

## 2. Comandos Principales (Windows / PowerShell)

> **Nota:** Al ejecutar comandos en Windows / PowerShell, utilizar siempre `.\mvnw.cmd` y asegurarse de tener configurado el JDK 21:
> ```powershell
> $env:JAVA_HOME = 'C:\Users\JavierRodriguezRodri\.jdks\ms-21.0.12.1'
> ```

### Compilación y Construcción
```powershell
# Limpiar y compilar el proyecto
.\mvnw.cmd clean compile

# Empaquetar la aplicación (genera el .jar en target/)
.\mvnw.cmd clean package

# Empaquetar omitiendo pruebas unitarias (solo si es necesario temporalmente)
.\mvnw.cmd clean package -DskipTests
```

### Ejecución de la Aplicación
```powershell
# Iniciar la aplicación Spring Boot
.\mvnw.cmd spring-boot:run
```

### Pruebas (Testing)
```powershell
# Ejecutar todas las pruebas unitarias y de integración
.\mvnw.cmd test

# Ejecutar una clase de test específica
.\mvnw.cmd test -Dtest=DemoApplicationTests

# Ejecutar un método de prueba específico
.\mvnw.cmd test -Dtest=DemoApplicationTests#contextLoads
```

---

## 3. Estructura de Directorios y Arquitectura

El proyecto sigue una arquitectura en capas clásica y limpia dentro del paquete base `com.example.gym`:

```text
src/
├── main/
│   ├── java/com/example/gym/
│   │   ├── config/         # Configuraciones globales (ej. PasswordConfig)
│   │   ├── controller/     # Controladores Spring MVC (@Controller, vistas Thymeleaf)
│   │   ├── dto/            # Data Transfer Objects (*RequestDTO / *ResponseDTO con Lombok)
│   │   ├── entity/         # Entidades JPA (@Entity) y subpaquete enums/
│   │   ├── exception/      # Manejo global (@ControllerAdvice) y excepciones custom
│   │   ├── mapper/         # Mappers MapStruct (@Mapper(componentModel = "spring"))
│   │   ├── repository/     # Repositorios Spring Data JPA (interfaces JpaRepository)
│   │   ├── service/        # Contratos de servicios y SeedDataService
│   │   │   └── impl/       # Implementaciones de servicios (@Service, lógica de negocio)
│   │   └── DemoApplication.java # Clase principal y CommandLineRunner de precarga CSV
│   └── resources/
│       ├── application.properties # Configuración de Datasource, JPA, Thymeleaf y puerto
│       ├── seed/                  # Archivos CSV iniciales (usuarios, planes, catálogo clases)
│       ├── static/assets/         # Bootstrap local y hojas CSS estáticas
│       └── templates/             # Plantillas Thymeleaf SSR (incluye fragments/ y error.html)
└── test/
    └── java/com/example/gym/      # Pruebas unitarias y de integración (@SpringBootTest)
```

---

## 4. Convenciones de Código y Buenas Prácticas

### 4.1 Uso de Java 21, DTOs y Mappers
- **DTOs con Lombok:** Usar clases anotadas con `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor` y `@Builder` para mantener la coherencia en todo el proyecto.
- **Mappers con MapStruct:** Definir interfaces anotadas con `@Mapper(componentModel = "spring")` en `com.example.gym.mapper`, usadas exclusivamente desde `service.impl`. Evitar métodos de mapeo ceremoniales que ignoren todos los campos o no aporten transformación real.
- **Pattern Matching & Switch Expressions:** Aprovechar Java 21 para simplificar lógica condicional.
- **Text Blocks:** Usar bloques de texto (`"""..."""`) para consultas JPQL/SQL extensas o cadenas multilínea.

### 4.2 Spring Data JPA, Entidades y Auditoría
- **Modelo de Dominio Anémico:** Las entidades en `com.example.gym.entity` son contenedores de datos sin lógica de negocio; toda la lógica y validaciones residen en `service.impl`.
- **Lombok en Entidades:**
  - Usar `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Builder`.
  - **Evitar `@Data`** o `@EqualsAndHashCode` en nuevas entidades JPA para prevenir problemas de rendimiento y recursión infinita en relaciones bidireccionales.
- **Relaciones y Consultas:**
  - Configurar `FetchType.LAZY` por defecto en relaciones `@ManyToOne`, `@OneToMany` y `@ManyToMany`.
  - Usar `@EntityGraph` en repositorios cuando una vista necesite cargar asociaciones en una sola consulta.
- **Auditoría (Hibernate Envers):**
  - Anotar con `@Audited` las entidades cuyo estado evoluciona (`Usuario`, `PlanSuscripcion`, `SuscripcionUsuario`, `Reserva`), usando `RelationTargetAuditMode.NOT_AUDITED` cuando apunten a catálogos no auditados.
  - Mantener sin auditar las tablas *append-only* (`Pago`, `Acceso`) y catálogos estáticos.
- **Transaccionalidad:**
  - Anotar los métodos de servicio con `@Transactional` en escrituras y `@Transactional(readOnly = true)` en consultas.

### 4.3 Controladores MVC (Thymeleaf), Sesión y Validación
- Usar controladores `@Controller` ultra-ligeros: no inyectan mappers ni manipulan entidades JPA; solo orquestan peticiones web y delegan en servicios usando DTOs.
- Usar rutas en minúsculas y plurales (ej. `/suscripciones`, `/accesos`, `/pagos`, `/clases`, `/planes`, `/usuarios`).
- **Sesión del socio:** En vistas autenticadas del socio, inyectar el usuario con `@SessionAttribute("usuarioLogueado") UsuarioResponseDTO` sin comprobaciones manuales de nulos; la redirección a `/login` se delega en `GlobalExceptionHandler`.
- **Validación de formularios:** Usar `@Valid` + `@ModelAttribute` + `BindingResult` para re-renderizar la vista con errores inline cuando falten o sean inválidos los campos.
- **Patrón PRG (*Post-Redirect-Get*):** En acciones `POST` exitosas (o fallos de regla de negocio capturados), redirigir (`redirect:/...`) y pasar mensajes `exito` / `error` mediante `RedirectAttributes`.
- **Vistas Thymeleaf:** Reutilizar los fragmentos compartidos `fragments/head :: head(...)` y `fragments/navbar :: navbar(...)` y evitar JavaScript innecesario.

### 4.4 Manejo Global de Excepciones
- Centralizar los errores en `GlobalExceptionHandler` anotado con `@ControllerAdvice`:
  - `ServletRequestBindingException` (falta atributo de sesión) → `"redirect:/login"`.
  - `ResourceNotFoundException` / `NoResourceFoundException` (404), `BusinessRuleException` (400), `DataIntegrityViolationException` (409) y `Exception` (500) → fijan el código HTTP en `HttpServletResponse` y renderizan `templates/error.html`.
- En formularios donde se requiera feedback amigable sin salir de la pantalla, capturar localmente `BusinessRuleException` o `DataIntegrityViolationException` para mostrar alertas en la propia vista.

### 4.5 Configuración de Base de Datos (`application.properties`)
Configuración estándar del entorno local (MySQL 8 en Docker):
```properties
spring.application.name=demo
spring.datasource.url=jdbc:mysql://127.0.0.1:3307/gimnasio?zeroDateTimeBehavior=convertToNull
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
spring.thymeleaf.cache=false
server.port=8081
```

---

## 5. Reglas de Trabajo para Agentes IA

1. **Verificación de Compilación:** Siempre que agregues dependencias, nuevas clases o modifiques código existente, ejecuta `.\mvnw.cmd test` o `.\mvnw.cmd compile` para garantizar que no hay errores de sintaxis o roturas.
2. **Integridad del Código:** No elimines comentarios explicativos ni sobrescribas archivos completos a menos que sea estrictamente necesario. Modifica solo las partes relevantes.
3. **Evitar Sobreingeniería (YAGNI):** No añadir métodos, DTOs, endpoints o capas especulativas sin un consumidor real en la funcionalidad solicitada.
4. **Memoria Técnica Actualizada:** Cuando se incorporen o modifiquen módulos, entidades o vistas relevantes, actualizar [PROJECT_STATE.md](file:///C:/wamp64/CODIGO/demo/PROJECT_STATE.md).
5. **Compatibilidad de Shell:** En este entorno se utiliza Windows PowerShell. Evita comandos exclusivos de bash/Linux (como `export`, `grep`, `ls -la`) y usa sus equivalentes de PowerShell (`$env:...`, `Select-String`, `Get-ChildItem`).
6. **Respuestas Claras y Concisas:** Proporciona explicaciones breves y directas sobre los cambios realizados y los comandos probados.
