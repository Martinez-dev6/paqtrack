::: {custom-style="Cover"}
**PaqTrack: Entrega del Parcial · Proyecto Publicado en Línea**

José Francisco Martínez Aguilar

Universitaria Tecnológica de Santander

Desarrollo de Aplicaciones Empresariales

Docente: Julián Barney Jaimes Rincón

3 de diciembre de 2026
:::

```{=openxml}
<w:p><w:r><w:br w:type="page"/></w:r></w:p>
```

# Resumen de la Entrega

PaqTrack es un prototipo web para la trazabilidad de envíos y paquetes de una empresa de mensajería. Su objetivo de producto es: «Que ningún paquete pierda su trazabilidad: todo paquete queda registrado, ubicado, movido solo por quien su rol autoriza y entregado con su historial completo.»

La entrega incluye la aplicación publicada en internet, el código fuente público en GitHub y los documentos SDD de cada sprint.

| Entregable | Dónde está |
| --- | --- |
| Aplicación en línea (demo) | https://paqtrack.onrender.com |
| Código fuente (repositorio público) | https://github.com/Martinez-dev6/paqtrack |
| Documento SDD del Sprint 1 | `docs/entregas/Sprint1_Historias_SDD.pdf` |
| Documento SDD del Sprint 2 y ajustes de la revisión | `docs/entregas/Sprint2_Historias_SDD.pdf` |
| Especificación vigente (v1.2) | `docs/specs/sprint2-spec.md` |
| Guía de despliegue | `docs/entregas/Guia_Despliegue_Render.pdf` |

## Usuarios de Prueba

Todos usan la contraseña **Envio#2026**. Los datos son ficticios, conforme a la Ley 1581 de 2012.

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

La versión en línea trae tres órdenes de demostración en estados distintos (ABIERTA, EN_PROCESO y CERRADA), con paquetes en bodega, en traslado y entregados, cada uno con su historial.

# Cumplimiento de lo Solicitado en la Revisión

En la revisión del Sprint 2 el docente pidió cuatro ajustes técnicos, una página de aterrizaje y el consumo de una API externa. Todos quedaron aplicados y registrados en la especificación v1.2 (ADR-01 a ADR-05, CR-002 y CR-003).

| Solicitud del docente | Cómo quedó | Dónde verlo en el código |
| --- | --- | --- |
| No usar `@RestController` ni API REST | Toda la interfaz son páginas Thymeleaf servidas por controladores `@Controller`; no hay ningún `@RestController`, `@ResponseBody` ni respuesta JSON. | `src/main/java/co/edu/uts/paqtrack/web/` |
| Base de datos MySQL o PostgreSQL | PostgreSQL 18 en el equipo local y PostgreSQL de Render en línea. Hibernate crea las 8 tablas. | `application.properties`, `render.yaml` |
| Usar repositorios JPA | Entidades con `@Entity` y repositorios que extienden `JpaRepository`. Relaciones: una orden tiene muchos paquetes (`@OneToMany`) y un paquete tiene muchos movimientos (`@ManyToOne`). | `modelo/`, `repositorio/` |
| No usar `@Service` | No existe la capa de servicios. Los controladores usan los repositorios directamente; las reglas puras están en `dominio/`. | `web/`, `dominio/` |
| Página de aterrizaje | Página pública en la dirección principal, con el propósito, el recorrido del paquete, las funciones, los 9 roles y el botón «Iniciar sesión». | `InicioController`, `templates/aterrizaje.html` |
| Consumir una API externa | Se consume la API pública **API Colombia** (api-colombia.com, sin registro ni llave). Al registrar una orden, la ciudad del destinatario se elige de los 1.123 municipios oficiales con su departamento; una ciudad fuera de la lista se rechaza y, si la API no responde, se permite escribirla. La consulta la hace el servidor con `RestClient`. | `externo/ApiColombia.java`, `OrdenController`, `templates/ordenes/nueva.html` |
| Proyecto en línea y en GitHub | Publicado en Render y en un repositorio público con README de portafolio. | https://paqtrack.onrender.com |

# Qué Incluye el Producto

| Sprint | Historias | Funcionalidad |
| --- | --- | --- |
| Sprint 1 | HU-01 a HU-08 | Inicio y cierre de sesión con bloqueo por intentos fallidos, recuperación de contraseña, gestión de usuarios con 9 roles, menú por rol, registro y búsqueda de órdenes, registro de paquetes y ficha del paquete. |
| Sprint 2 | HU-09 a HU-13 | Estado de la orden (ABIERTA → EN_PROCESO → CERRADA), bodegas, recepción, almacenamiento, traslado, despacho y entrega con máquina de estados, historial inmutable y rastreo por código. |
| Ajustes | CR-002, CR-003, ADR-01 a ADR-05 | Página de aterrizaje, ciudades desde la API externa API Colombia, PostgreSQL con JPA, sin capa de servicios y publicación en línea. |

**Calidad.** 104 pruebas automáticas en verde. Incluyen la máquina de estados completa sin base de datos, el flujo de punta a punta con JPA real y los permisos de cada rol en el servidor.

# Cómo Ejecutarlo en el Equipo

1. Verificar que el servicio de PostgreSQL esté en ejecución y que exista la base `paqtrack` (usuario `postgres`).
2. En Spring Tools for Eclipse: clic derecho sobre el proyecto, **Maven → Update Project**.
3. Clic derecho sobre el proyecto, **Run As → Spring Boot App**.
4. Abrir http://localhost:8080 e iniciar sesión con un usuario de prueba.
5. Pruebas: clic derecho sobre el proyecto, **Run As → JUnit Test** (no necesitan PostgreSQL).

# Referencias

::: {custom-style="Bibliography"}
API Colombia. (s. f.). *API Colombia: API pública de información de Colombia* [Interfaz de programación de aplicaciones]. Recuperado el 3 de diciembre de 2026 de https://api-colombia.com

Ley 1581 de 2012. Por la cual se dictan disposiciones generales para la protección de datos personales. 17 de octubre de 2012. *Diario Oficial* No. 48.587.

Mavin, A., Wilkinson, P., Harwood, A. y Novak, M. (2009). Easy approach to requirements syntax (EARS). En *2009 17th IEEE International Requirements Engineering Conference* (pp. 317–322). IEEE. https://doi.org/10.1109/RE.2009.9

Schwaber, K. y Sutherland, J. (2020). *La guía Scrum: la guía definitiva de Scrum: las reglas del juego*. Scrum.org. https://scrumguides.org
:::
