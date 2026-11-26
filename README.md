# PaqTrack · Sprint 2

Prototipo web para la trazabilidad de envíos y paquetes de una empresa de mensajería. Incluye el Sprint 1 (acceso por rol, usuarios, órdenes y paquetes) y el Sprint 2: estado de la orden, bodegas, recepción, movimientos con máquina de estados e historial del paquete.

**Tecnología:** Java 21, Spring Boot 3.5, Spring Security, MongoDB, Thymeleaf y Bootstrap 5.

**Documentos:** especificación aprobada en [docs/specs/sprint2-spec.md](docs/specs/sprint2-spec.md); entregas en [docs/entregas/](docs/entregas/).

## Cómo probarlo en Spring Tools for Eclipse (STS)

1. Verifica que el servicio **MongoDB** esté en ejecución (Servicios de Windows → MongoDB → En ejecución).
2. En STS, clic derecho sobre el proyecto **forentrack** → **Maven → Update Project…** → marca *Force Update of Snapshots/Releases* → **OK**. Así STS descarga la dependencia nueva de pruebas y reconoce el paquete `co.edu.uts.paqtrack`.
3. Si te queda una configuración de ejecución vieja de ForenTrack, bórrala: **Run → Run Configurations… → Spring Boot App → ForenTrack… → Delete**. La clase principal ahora es `co.edu.uts.paqtrack.PaqTrackApplication`.
4. Clic derecho sobre el proyecto → **Run As → Spring Boot App**. En la consola aparece `Started PaqTrackApplication`.
5. Abre http://localhost:8080 e inicia sesión con un usuario de prueba.
6. Para correr las pruebas: clic derecho sobre el proyecto → **Run As → JUnit Test** (o **Maven test**). Deben pasar las 108.

La primera vez se crea la base de datos `paqtrack` con 9 usuarios de prueba y 2 bodegas de ejemplo (BOD-001 Bodega Central, Bucaramanga; BOD-002 Bodega Norte, Cúcuta). Los warnings de STS por `DaoAuthenticationProvider()` y `setUserDetailsService` son esperados.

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

## Recorrido para la demo (unos 10 minutos)

1. **Asesor** (`asesor1`): *Registrar orden* con remitente y destinatario ficticios → queda **ORD-2026-0001 ABIERTA**. En la orden, *Registrar paquete* de tipo **Frágil**, 2,5 kg → queda **ORD-2026-0001-PQ-001 REGISTRADO en Mostrador**. El Asesor **no** ve el botón para cambiar el estado de la orden.
2. **Operador de bodega** (`bodega1`), en *Bodegas*:
   - Registra «bodega central» en Bucaramanga → **rechazo**: «Ya existe una bodega con ese nombre en Bucaramanga» (HU-10).
   - Registra «Punto Cabecera», Bucaramanga, Punto de atención → **BOD-003 ACTIVA**.
3. Sigue como **Operador**: en el menú, *Rastrear* `ord-2026-0001-pq-001` (en minúsculas también funciona). La ficha muestra el aviso **«Paquete frágil: manipular con cuidado»**, solo la acción **Recepción** y el historial con el evento **Registro**.
   - *Recepción* en BOD-001 → **EN_BODEGA**, «Zona de recepción».
   - *Almacenamiento* con la ubicación «zona de recepción» → **rechazo** (debe ser distinta). Luego con «Estante A-03» → aceptado.
   - *Traslado* a BOD-002 con la observación «Sale en el camión de las 14:00» → **EN_TRASLADO**.
4. Con el paquete en camino, en *Bodegas* intenta **Desactivar BOD-002** → **rechazo**: «La bodega tiene 1 paquete(s) en ella o en camino».
5. Vuelve al paquete: *Recepción* (la bodega destino ya viene fijada) → EN_BODEGA en BOD-002. *Despacho a ruta* → **EN_RUTA**. El Operador ya no ve acciones: la entrega es del Mensajero.
6. **Seguridad en el servidor:** como Operador, si se envía directamente la petición de entrega, el sistema responde «Acceso no autorizado» y lo registra en la auditoría (lo prueba `SeguridadWebTest`). También puedes entrar como `consultor1` y abrir `http://localhost:8080/paquetes/ORD-2026-0001-PQ-001`: sale **Acceso no autorizado**.
7. **Mensajero** (`mensajero1`): *Rastrear* `ORD-2026-0001-PQ-099` → «No se encontró el paquete…». Rastrear el paquete real → acción **Entrega**. Entregar sin nombre → **rechazo**. Con «Marta Rincón» → **ENTREGADO**, «Entregado a Marta Rincón».
8. Muestra el **historial**: 7 eventos en orden cronológico, con origen → destino, usuario, rol, fecha-hora y observación. No hay opción de editar ni borrar.
9. **Jefe de operaciones** (`jefe1`): abre la orden → *Pasar a EN_PROCESO* → *Cerrar la orden* → **CERRADA**. La orden ya no ofrece cambiar el estado ni registrar paquetes. (Si se intenta cerrar con un paquete sin entregar, sale «La orden tiene 1 paquete(s) sin entregar».)
10. Cierre: ejecuta las pruebas JUnit en STS y muestra las **108 en verde**, en especial `ReglasMovimientoTest`, que recorre toda la máquina de estados sin base de datos.

## Qué historia cubre cada parte

| HU | Qué hace | Dónde está |
| --- | --- | --- |
| HU-01 a HU-04 | Sesión, bloqueo, recuperación, usuarios y menú por rol | `seguridad/`, `UsuarioService`, `RecuperacionService`, `fragmentos.html` |
| HU-05 y HU-06 | Registrar y buscar órdenes ORD-AAAA-NNNN | `OrdenService`, `OrdenController` |
| HU-07 y HU-08 | Registrar paquetes {orden}-PQ-NNN y ver su ficha | `PaqueteService`, `PaqueteController` |
| HU-09 | Estado de la orden ABIERTA → EN_PROCESO → CERRADA | `dominio/ReglasOrden`, `OrdenService.cambiarEstado` |
| HU-10 | Bodegas BOD-NNN: registrar, desactivar, reactivar (no se borran) | `BodegaService`, `BodegaController` |
| HU-11 y HU-12 | Recepción, almacenamiento, traslado, despacho y entrega | `dominio/ReglasMovimiento` (máquina de estados pura), `MovimientoService` |
| HU-13 | Historial cronológico de solo inserción y rastreo por código | `MovimientoRepository` (sin save ni delete), `paquetes/ficha.html` |
| Transversal | Auditoría de aciertos y rechazos, franja de pruebas, BCrypt | `AuditoriaService`, `SeguridadConfig` |

## Notas

- **Correo simulado:** los correos se escriben en la consola del servidor con la etiqueta `[CORREO SIMULADO]`.
- **Fechas:** se guardan en UTC y se muestran en hora de Bogotá.
- **Concurrencia:** si dos usuarios mueven el mismo paquete a la vez, solo se acepta el primero (`@Version` en `Paquete`).
- **Docker (opcional):** `docker compose up --build` levanta MongoDB y la app.
