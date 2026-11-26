# PaqTrack

Prototipo web para la trazabilidad de envíos y paquetes de una empresa de mensajería. Incluye el Sprint 1 (acceso por rol, usuarios, órdenes y paquetes), el Sprint 2 (estado de la orden, bodegas, movimientos con máquina de estados e historial) y los ajustes pedidos en la revisión del Sprint 2.

**Tecnología:** Java 21, Spring Boot 3.5, Spring Security, **Spring Data JPA**, **PostgreSQL**, Thymeleaf y Bootstrap 5.

**Arquitectura (ajustes del PO):** páginas web con `@Controller` y Thymeleaf (sin API REST), y repositorios `JpaRepository` usados directamente por los controladores (sin capa `@Service`).

**Documentos:** especificación en [docs/specs/sprint2-spec.md](docs/specs/sprint2-spec.md); entregas en Word y PDF en [docs/entregas/](docs/entregas/); guía para publicar en línea en [docs/entregas/Guia_Despliegue_Render.md](docs/entregas/Guia_Despliegue_Render.md).

## Cómo probarlo en Spring Tools for Eclipse (STS)

1. Verifica que **PostgreSQL** esté en ejecución: Servicios de Windows → `postgresql-x64-18` → En ejecución. La base `paqtrack` ya existe; si no, créala en pgAdmin.
2. Si tu contraseña de PostgreSQL no es `admin`, cámbiala en `src/main/resources/application.properties`, en la línea `spring.datasource.password=${DB_PASSWORD:admin}`.
3. En STS: clic derecho sobre el proyecto → **Maven → Update Project…** → marca *Force Update* → **OK**. Así descarga JPA y el driver de PostgreSQL.
4. Clic derecho sobre el proyecto → **Run As → Spring Boot App**. En la consola aparece `Started PaqTrackApplication` y Hibernate crea las tablas.
5. Abre http://localhost:8080: verás la **página de aterrizaje**. Pulsa **Iniciar sesión**.
6. Pruebas: clic derecho → **Run As → JUnit Test**. Deben pasar las 94. No necesitan PostgreSQL encendido, porque usan una base H2 en memoria.

La primera vez se crean los 9 usuarios de prueba y 2 bodegas de ejemplo (BOD-001 Bodega Central, Bucaramanga; BOD-002 Bodega Norte, Cúcuta).

## Usuarios de prueba

Todos usan la contraseña **`Envio#2026`**. Los datos son ficticios (Ley 1581 de 2012).

| Rol | Correo |
| --- | --- |
| Administrador | admin@paqtrack.test |
| Asesor de servicio | asesor1@paqtrack.test |
| Jefe de operaciones | jefe1@paqtrack.test |
| Recepcionista | recepcion1@paqtrack.test |
| Operador de bodega | bodega1@paqtrack.test |
| Coordinador de rutas | rutas1@paqtrack.test |
| Mensajero | mensajero1@paqtrack.test |
| Auditor | auditor1@paqtrack.test |
| Consultor | consultor1@paqtrack.test |

## Cómo está organizado el código (`src/main/java/co/edu/uts/paqtrack`)

| Paquete | Qué contiene |
| --- | --- |
| `modelo` | Entidades JPA (`@Entity`): Usuario, Orden, Paquete, Bodega, Movimiento, RegistroAuditoria, TokenContrasena, Contador, y los enum de roles y estados. Una orden tiene muchos paquetes (`@OneToMany`) y un paquete tiene muchos movimientos (`@ManyToOne`). |
| `repositorio` | Interfaces que extienden `JpaRepository`. Spring Data genera las consultas a partir del nombre del método, por ejemplo `findByOrden_CodigoOrderByCodigoAsc`. |
| `web` | Controladores `@Controller` con la lógica de cada historia; usan los repositorios directamente. |
| `dominio` | Reglas de negocio puras, sin Spring ni base de datos: `ReglasMovimiento` (máquina de estados), `ReglasOrden` y `PoliticaContrasena`. |
| `seguridad` | `SeguridadConfig` (qué rol entra a cada URL) y los manejadores de inicio de sesión y de acceso denegado. |
| `util` | `Sesion` (usuario y rol actuales), `Fechas`, `Correos` y `CorreoSimulado`. |
| `config` | `DatosIniciales`: usuarios y bodegas de prueba. |

## Qué historia cubre cada parte

| HU | Qué hace | Dónde está |
| --- | --- | --- |
| CR-002 | Página de aterrizaje pública | `InicioController`, `aterrizaje.html` |
| HU-01 a HU-04 | Sesión, bloqueo, recuperación, usuarios y menú por rol | `seguridad/`, `UsuarioController`, `RecuperacionController`, `fragmentos.html` |
| HU-05 y HU-06 | Registrar y buscar órdenes ORD-AAAA-NNNN | `OrdenController` |
| HU-07 y HU-08 | Registrar paquetes {orden}-PQ-NNN y ver su ficha | `PaqueteController` |
| HU-09 | Estado de la orden ABIERTA → EN_PROCESO → CERRADA | `dominio/ReglasOrden`, `OrdenController.cambiarEstado` |
| HU-10 | Bodegas BOD-NNN: registrar, desactivar y reactivar (no se borran) | `BodegaController` |
| HU-11 y HU-12 | Recepción, almacenamiento, traslado, despacho y entrega | `dominio/ReglasMovimiento`, `MovimientoController` |
| HU-13 | Historial que no se edita ni se borra, y rastreo por código | `Movimiento` (`@Immutable`), `paquetes/ficha.html` |

## Publicarlo en línea (Sprint 3)

El proyecto trae `Dockerfile` y `render.yaml` para publicarlo en Render con PostgreSQL. Sigue la [guía paso a paso](docs/entregas/Guia_Despliegue_Render.md).

## Notas

- **Correo simulado:** los correos se escriben en la consola con la etiqueta `[CORREO SIMULADO]`.
- **Fechas:** se guardan en UTC y se muestran en hora de Bogotá.
- **Concurrencia:** al registrar un movimiento se bloquea la fila del paquete y se compara su versión (`@Version`); si dos usuarios lo mueven a la vez, solo se acepta el primero.
