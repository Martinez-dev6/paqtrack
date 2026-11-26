# ForenTrack · Sprint 1

Prototipo web para registrar, custodiar y auditar evidencias forenses. Este incremento cubre el Sprint 1: los 10 roles inician sesión y ven solo sus opciones, el Administrador gestiona usuarios, y los roles autorizados registran casos y evidencias.

**Tecnología:** Java 21, Spring Boot 3.5, Spring Security, MongoDB, Thymeleaf y Bootstrap 5.

## Cómo ejecutarlo

### Opción A: todo con Docker

```bash
docker compose up --build
```

Abre http://localhost:8080

### Opción B: MongoDB en Docker y la app con Maven (o desde el IDE)

```bash
docker compose up -d mongo
mvn spring-boot:run
```

Si ya tienes MongoDB instalado en tu equipo (puerto 27017), basta con `mvn spring-boot:run`. Para otra base de datos, usa la variable `MONGODB_URI`.

## Usuarios de prueba

La primera vez que arranca, la app crea un usuario ficticio por rol. Todos usan la contraseña **`Forense#2026`**.

| Rol | Correo |
| --- | --- |
| Administrador | admin@forentrack.test |
| Investigador | investigador1@forentrack.test |
| Fiscal | fiscal1@forentrack.test |
| Técnico de recepción | tecnico1@forentrack.test |
| Custodio | custodio1@forentrack.test |
| Supervisor de laboratorio | supervisor1@forentrack.test |
| Perito | perito1@forentrack.test |
| Analista digital | analista1@forentrack.test |
| Auditor | auditor1@forentrack.test |
| Consultor | consultor1@forentrack.test |

## Qué historia cubre cada parte

| HU | Qué hace | Dónde está |
| --- | --- | --- |
| HU-01 | Iniciar y cerrar sesión; bloqueo tras 5 intentos fallidos (15 min); sesión de 30 min | `seguridad/`, `UsuarioService` |
| HU-02 | Recuperar contraseña con enlace de un solo uso que vence en 30 min; máximo 5 solicitudes por hora | `RecuperacionService`, `RecuperacionController` |
| HU-03 | El Administrador crea usuarios con uno de los 10 roles y desactiva cuentas | `UsuarioService`, `UsuarioController` |
| HU-04 | Menú según el rol y bloqueo en el servidor de las URL no autorizadas | `SeguridadConfig`, `fragmentos.html` |
| HU-05 | Registrar caso con código CASO-AAAA-NNNN en estado ABIERTO | `CasoService`, `CasoController` |
| HU-06 | Buscar casos por código o filtrar por estado | `CasoService.buscar` |
| HU-07 | Registrar evidencia con código {caso}-EV-NNN; rechaza casos cerrados y fechas futuras | `EvidenciaService` |
| HU-08 | Listar evidencias de un caso y ver la ficha; hash SHA-256 «Pendiente» en las digitales | `casos/detalle.html`, `evidencias/ficha.html` |
| Transversal | Auditoría (colección `auditoria`), contraseñas con BCrypt, franja de entorno de pruebas | `AuditoriaService`, `SeguridadConfig` |

## Recorrido para la demo

1. Entra como **admin@forentrack.test**. Verás Usuarios, Casos, Registrar caso y Registrar evidencia.
2. Crea un usuario con rol Perito. En el entorno de pruebas, el enlace para definir su contraseña aparece en pantalla y en la consola.
3. Entra como **perito1@forentrack.test**: solo verás Casos. Si escribes `/casos/nuevo` en la barra de direcciones, sale «Acceso no autorizado».
4. Entra como **fiscal1@forentrack.test** y registra un caso.
5. Entra como **tecnico1@forentrack.test** y registra una evidencia digital en ese caso. Abre su ficha: el hash dice «Pendiente».
6. Equivócate de contraseña 5 veces con una cuenta: queda bloqueada 15 minutos.
7. En "¿Olvidaste tu contraseña?", escribe un correo existente y uno inexistente. El mensaje es el mismo; el enlace solo se genera para el existente y aparece en la consola.

## Notas

- **Correo simulado:** los correos (recuperación y bienvenida) se escriben en la consola del servidor con la etiqueta `[CORREO SIMULADO]`. Para envíos reales se cambia `CorreoService` por `JavaMailSender`.
- **Arquitectura:** el plan define microservicios (usuarios, casos y evidencias). Este Sprint 1 es una sola aplicación con un paquete por dominio. Así, separarla después en servicios es directo.
- **Datos:** todos los datos de prueba son ficticios (Ley 1581 de 2012).
- **Pruebas:** `mvn test` ejecuta las pruebas de la política de contraseñas (AC-009.1).
