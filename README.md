# 📦 PaqTrack · Trazabilidad de envíos y paquetes

> **Que ningún paquete pierda su rastro.** PaqTrack registra cada paquete en el mostrador, lo ubica en bodega, controla cada traslado y lo entrega con su historial completo. Cada persona solo puede hacer lo que su rol autoriza.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![Spring Data JPA](https://img.shields.io/badge/Spring%20Data-JPA-6DB33F?logo=spring&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-336791?logo=postgresql&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3-005F0F?logo=thymeleaf&logoColor=white)
![Pruebas](https://img.shields.io/badge/pruebas-104%20en%20verde-brightgreen)
![Render](https://img.shields.io/badge/demo-Render-46E3B7?logo=render&logoColor=white)

## 🌐 Demo en vivo

**👉 [paqtrack.onrender.com](https://paqtrack.onrender.com)**

Entra con cualquiera de estos usuarios (contraseña **`Envio#2026`**). Los datos son ficticios.

| Rol | Usuario | Qué puede hacer |
| --- | --- | --- |
| Administrador | `admin@paqtrack.test` | Gestiona usuarios, órdenes y bodegas |
| Asesor de servicio | `asesor1@paqtrack.test` | Crea órdenes y registra paquetes |
| Jefe de operaciones | `jefe1@paqtrack.test` | Cambia el estado de las órdenes |
| Operador de bodega | `bodega1@paqtrack.test` | Recibe, almacena, traslada y despacha |
| Mensajero | `mensajero1@paqtrack.test` | Registra la entrega |
| Auditor | `auditor1@paqtrack.test` | Consulta todo, sin modificar |

> El plan gratuito de Render se duerme tras unos minutos sin visitas: la primera carga puede tardar cerca de un minuto.

## 📸 Capturas

| Página de aterrizaje | Ficha del paquete con su historial |
| --- | --- |
| ![Página de aterrizaje](docs/capturas/aterrizaje.png) | ![Ficha del paquete](docs/capturas/ficha-paquete.jpg) |
| **Órdenes de envío** | **Bodegas** |
| ![Órdenes](docs/capturas/ordenes.jpg) | ![Bodegas](docs/capturas/bodegas.jpg) |

## ✨ Funcionalidades

- **Órdenes de envío** con remitente y destinatario (la ciudad se elige de los 1.123 municipios oficiales que entrega la API pública [API Colombia](https://api-colombia.com)), código `ORD-AAAA-NNNN` y estados `ABIERTA → EN_PROCESO → CERRADA`. Una orden no se cierra mientras tenga paquetes sin entregar.
- **Paquetes** con código `{orden}-PQ-NNN`, tipo (sobre, caja o frágil), peso y valor declarado.
- **Bodegas y puntos de atención** por ciudad: se desactivan pero nunca se borran, y no se cierran con paquetes adentro.
- **Movimientos controlados** por una máquina de estados: recepción, almacenamiento, traslado, despacho y entrega. Cualquier movimiento incoherente se rechaza.
- **Historial inmutable y rastreo** por código: quién movió el paquete, desde dónde, hacia dónde y cuándo.
- **9 roles** con menú propio. La seguridad se valida en el servidor, no solo ocultando botones.
- **Auditoría** de cada acción, aceptada o rechazada. Bloqueo tras 5 intentos fallidos y recuperación de contraseña con enlace de un solo uso.
- **Control de concurrencia:** si dos operadores mueven el mismo paquete a la vez, solo se acepta el primero.

## 🔄 Máquina de estados del paquete

```mermaid
stateDiagram-v2
    [*] --> REGISTRADO: Registro en mostrador
    REGISTRADO --> EN_BODEGA: Recepción (Operador)
    EN_BODEGA --> EN_BODEGA: Almacenamiento (Operador)
    EN_BODEGA --> EN_TRASLADO: Traslado a otra bodega (Operador)
    EN_TRASLADO --> EN_BODEGA: Recepción en destino (Operador)
    EN_BODEGA --> EN_RUTA: Despacho (Operador)
    EN_RUTA --> ENTREGADO: Entrega (Mensajero)
    ENTREGADO --> [*]
```

La tabla vive en una clase de dominio pura, [`ReglasMovimiento`](src/main/java/co/edu/uts/paqtrack/dominio/ReglasMovimiento.java), sin Spring ni base de datos, y se prueba con JUnit fila por fila:

```java
public static final List<Fila> TABLA = List.of(
        new Fila(REGISTRADO, RECEPCION, OPERADOR_BODEGA, EN_BODEGA),
        new Fila(EN_BODEGA, ALMACENAMIENTO, OPERADOR_BODEGA, EN_BODEGA),
        new Fila(EN_BODEGA, TRASLADO, OPERADOR_BODEGA, EN_TRASLADO),
        new Fila(EN_TRASLADO, RECEPCION, OPERADOR_BODEGA, EN_BODEGA),
        new Fila(EN_BODEGA, DESPACHO, OPERADOR_BODEGA, EN_RUTA),
        new Fila(EN_RUTA, ENTREGA, MENSAJERO, ENTREGADO));
```

## 🏗️ Arquitectura

Aplicación web con **Spring MVC y Thymeleaf** (páginas generadas en el servidor, sin API REST propia). Consume una API externa, **API Colombia**, desde el servidor. Los controladores usan directamente los **repositorios de Spring Data JPA**; las reglas de negocio están en clases de dominio puras.

```mermaid
flowchart LR
    U[Navegador] -->|HTTP| SEC[Spring Security<br/>permisos por rol]
    SEC --> C[Controladores<br/>@Controller]
    C --> V[Vistas Thymeleaf]
    C --> D[Reglas de dominio<br/>ReglasMovimiento, ReglasOrden]
    C --> R[Repositorios<br/>JpaRepository]
    R --> DB[(PostgreSQL)]
    C --> X[ApiColombia<br/>RestClient] -->|HTTPS| API[(API Colombia<br/>api-colombia.com)]
```

**Modelo de datos (JPA):** una `Orden` tiene muchos `Paquete` (`@OneToMany`), y un paquete tiene muchos `Movimiento` (`@ManyToOne`). `Movimiento` y `RegistroAuditoria` son entidades `@Immutable`: solo se insertan y rechazan la edición y el borrado.

```mermaid
erDiagram
    ORDENES ||--o{ PAQUETES : contiene
    PAQUETES ||--o{ MOVIMIENTOS : "historial de"
    BODEGAS ||--o{ PAQUETES : "ubica (por código)"
    USUARIOS ||--o{ MOVIMIENTOS : registra
```

| Paquete | Contenido |
| --- | --- |
| `modelo` | Entidades JPA (`@Entity`) y enums de roles y estados |
| `repositorio` | Interfaces `JpaRepository` con consultas derivadas del nombre del método |
| `web` | Controladores `@Controller` con la lógica de cada historia de usuario |
| `dominio` | Reglas de negocio puras: máquina de estados, estados de la orden, política de contraseñas |
| `seguridad` | `SecurityFilterChain` con permisos por rol y manejadores de inicio de sesión y acceso denegado |
| `externo` | Cliente de la API externa **API Colombia** (`RestClient`): municipios y departamentos, guardados en memoria 24 h y con respaldo si la API no responde |
| `config` | Datos iniciales (usuarios de prueba) y datos de demostración |

## 🧪 Pruebas

**104 pruebas automáticas**, con nombres que remiten al criterio de aceptación que verifican (por ejemplo `ac050_1_movimientosIncompatiblesSeRechazan`):

- `ReglasMovimientoTest` y `ReglasOrdenTest`: la máquina de estados y las reglas de la orden, sin base de datos.
- `FlujoPaqueteIntegracionTest`: el flujo completo (orden, paquete, bodega, traslado, entrega y cierre) con los controladores y JPA reales sobre H2 en memoria.
- `ApiColombiaTest`: lectura de API Colombia con un servidor simulado, incluido el caso en que la API falla.
- `SeguridadWebTest`: que cada rol solo pueda hacer lo que le corresponde, aunque escriba la URL a mano.

## 🚀 Cómo ejecutarlo

**Requisitos:** Java 21, Maven y PostgreSQL.

1. Crea la base de datos `paqtrack` en PostgreSQL.
2. Configura la conexión con variables de entorno (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`) o en `src/main/resources/application.properties`.
3. Ejecuta:

```bash
mvn spring-boot:run
```

4. Abre http://localhost:8080. Las tablas las crea Hibernate y los 9 usuarios de prueba se cargan solos.

Pruebas: `mvn test` (no necesitan PostgreSQL). Con Docker: `docker compose up --build`.

**Despliegue:** el archivo [`render.yaml`](render.yaml) crea en Render la base PostgreSQL y el servicio web con un solo Blueprint.

## 📋 Metodología

Proyecto desarrollado con **Scrum** y **Desarrollo Dirigido por Especificaciones (SDD)**: cada historia se especifica primero con requisitos en notación **EARS** y criterios **Given/When/Then**, y luego se implementa y se prueba. La especificación y los documentos de cada sprint están en [`docs/`](docs/).

## 👤 Autor

**José Francisco Martínez Aguilar** · Tecnología en Sistemas Informáticos, Universitaria Tecnológica de Santander (UTS)

GitHub: [@Martinez-dev6](https://github.com/Martinez-dev6)

> Proyecto académico. Todos los datos son ficticios, conforme a la Ley 1581 de 2012 de protección de datos personales.
