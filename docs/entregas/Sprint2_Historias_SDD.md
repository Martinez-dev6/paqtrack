::: {custom-style="Cover"}
**PaqTrack: Historias SDD, Requisitos EARS y Criterios Given/When/Then del Sprint 2**

José Francisco Martínez Aguilar

Universitaria Tecnológica de Santander

Desarrollo de Aplicaciones Empresariales

Docente: Julián Barney Jaimes Rincón

26 de noviembre de 2026
:::

```{=openxml}
<w:p><w:r><w:br w:type="page"/></w:r></w:p>
```

# Introducción

Este documento desarrolla las 5 historias de usuario del Sprint 2 de PaqTrack (HU-09 a HU-13) en formato SDD: cada historia trae sus reglas de negocio, sus requisitos en notación EARS y sus criterios de aceptación en Given/When/Then. Continúa la numeración del Sprint 1 (BR-PT-01 a BR-PT-25, REQ-PT-001 a REQ-PT-029, NFR-PT-001 y NFR-PT-002, SUP-01 a SUP-08, SUP-24 y SUP-25, ACL-01 a ACL-03).

**Meta del Sprint 2.** Al terminar el sprint, el Operador de bodega puede recibir, almacenar, trasladar y despachar un paquete, el Mensajero puede entregarlo, y cualquier rol autorizado puede consultar su historial cronológico, sin movimientos incoherentes y sin órdenes cerradas modificables.

**Product Goal.** «Que ningún paquete pierda su trazabilidad: todo paquete queda registrado, ubicado, movido solo por quien su rol autoriza y entregado con su historial completo.»

Cada requisito usa «deberá» y se puede probar; cada criterio es binario (cumple o no cumple) y cubre el camino feliz, los valores límite y los errores.

## Convención de Identificadores

| Prefijo | Qué identifica | Ejemplo |
| --- | --- | --- |
| HU-## | Historia de usuario | HU-12 |
| BR-PT-## | Regla de negocio | BR-PT-40 |
| REQ-PT-### | Requisito funcional EARS | REQ-PT-050 |
| NFR-PT-### | Requisito no funcional | NFR-PT-003 |
| AC-###.# | Criterio de aceptación del requisito ### | AC-050.1 |

## Patrones EARS Usados

| Patrón | Plantilla | Ejemplo en este documento |
| --- | --- | --- |
| Ubicuo | El sistema deberá \<respuesta\>. | REQ-PT-045, REQ-PT-058 |
| Evento | Cuando \<evento\>, el sistema deberá \<respuesta\>. | REQ-PT-030, REQ-PT-041 |
| Estado | Mientras \<estado\>, el sistema deberá \<respuesta\>. | REQ-PT-033 |
| Opcional | Donde \<característica\>, el sistema deberá \<respuesta\>. | REQ-PT-055 |
| No deseado | Si \<condición no deseada\>, entonces el sistema deberá \<respuesta\>. | REQ-PT-031, REQ-PT-050 |

Todos los datos de los ejemplos son ficticios, conforme a la Ley 1581 de 2012.

# Supuestos y Aclaraciones Pendientes

El backlog no fija todos los valores que piden los requisitos. Los que siguen se tomaron como supuestos para que cada criterio sea verificable; el PO debe confirmarlos o corregirlos en la Puerta 1.

| ID | Supuesto o duda | Valor asumido | Afecta |
| --- | --- | --- | --- |
| SUP-09 | ¿Se puede saltar un estado de la orden (ABIERTA → CERRADA)? | No. Solo ABIERTA → EN_PROCESO y EN_PROCESO → CERRADA | REQ-PT-031 |
| SUP-10 | ¿Se puede cerrar una orden sin paquetes (por ejemplo, creada por error)? | Sí: no tiene paquetes pendientes de entrega | REQ-PT-032 |
| SUP-11 | Formato del código de bodega | BOD-NNN, consecutivo único para todo el sistema (no se reinicia por año) | REQ-PT-035 |
| SUP-12 | Longitud del nombre y de la ciudad de una bodega | Nombre de 3 a 80 caracteres; ciudad de 3 a 60 | REQ-PT-037 |
| SUP-13 | Cómo se compara el nombre para la unicidad por ciudad | Sin distinguir mayúsculas ni espacios al inicio o al final; las tildes sí cuentan | REQ-PT-036 |
| SUP-14 | ¿Una bodega desactivada se puede volver a activar? | Sí, la reactiva el Operador de bodega o el Administrador | REQ-PT-038 |
| SUP-15 | ¿Qué pasa al desactivar una bodega que tiene paquetes? | Se rechaza si tiene paquetes EN_BODEGA en ella o EN_TRASLADO hacia ella | REQ-PT-039 |
| SUP-16 | Ubicación interna de un paquete recién recibido en una bodega | «Zona de recepción» | REQ-PT-041, REQ-PT-042 |
| SUP-17 | ¿Quién fija la fecha-hora de un movimiento? | El servidor, en UTC, en el momento de registrarlo; el usuario no la escribe | REQ-PT-045 |
| SUP-18 | Observación de un movimiento | Opcional, máximo 300 caracteres | REQ-PT-045 |
| SUP-19 | Ubicación interna en el ALMACENAMIENTO | Texto libre de 2 a 40 caracteres (por ejemplo «Estante A-03»), distinto de la ubicación actual | REQ-PT-046 |
| SUP-20 | Aviso para paquetes FRÁGIL | Se muestra «Paquete frágil: manipular con cuidado» en la ficha y en los formularios de movimiento | REQ-PT-055 |
| SUP-21 | ¿Se mueven paquetes de una orden ABIERTA? ¿La orden cambia sola de estado? | Sí se mueven mientras la orden no esté CERRADA; la orden no cambia sola, la cambia el Jefe de operaciones | REQ-PT-033, REQ-PT-045 |
| SUP-22 | ¿Qué Mensajero puede entregar un paquete? | Cualquier Mensajero, porque la asignación de mensajero llega en el Sprint 3 | REQ-PT-049 |
| SUP-23 | Nombre de quien recibe la entrega | Obligatorio, de 3 a 100 caracteres | REQ-PT-049 |

**Aclaraciones resueltas en la Puerta 1** (no queda ningún [NECESITA ACLARACIÓN] abierto)

- **ACL-04 (resuelta).** El Administrador registra bodegas, pero **no** registra movimientos de paquetes: solo el Operador de bodega mueve paquetes y solo el Mensajero los entrega (separación de funciones).
- **ACL-05 (supuesto aceptado).** Un PUNTO_DE_ATENCION admite los mismos movimientos que una BODEGA; el tipo solo describe el lugar.
- **ACL-06 (resuelta).** El proyecto lo desarrolla José Francisco Martínez Aguilar; valida cada historia el Product Owner (docente) en la Sprint Review.

# Máquina de Estados del Paquete

Es la regla central del sprint (BR-PT-40). Toda combinación que no aparezca en la tabla se rechaza.

| Estado actual | Movimiento | Quién | Origen → destino | Estado nuevo |
| --- | --- | --- | --- | --- |
| REGISTRADO | RECEPCION | Operador de bodega | Mostrador → bodega activa | EN_BODEGA |
| EN_BODEGA | ALMACENAMIENTO | Operador de bodega | Ubicación interna actual → ubicación interna nueva (misma bodega) | EN_BODEGA |
| EN_BODEGA | TRASLADO | Operador de bodega | Bodega actual → otra bodega activa | EN_TRASLADO |
| EN_TRASLADO | RECEPCION | Operador de bodega | Bodega de origen → bodega destino del traslado | EN_BODEGA |
| EN_BODEGA | DESPACHO | Operador de bodega | Bodega actual → Ruta | EN_RUTA |
| EN_RUTA | ENTREGA | Mensajero | Ruta → destinatario | ENTREGADO |

ENTREGADO es un estado final: no admite más movimientos en el Sprint 2.

# Historias del Sprint 2

## HU-09 · Cambiar el Estado de una Orden

**Historia.** Como Jefe de operaciones, quiero cambiar el estado de una orden de envío de ABIERTA a EN_PROCESO y de EN_PROCESO a CERRADA, para reflejar en qué va el servicio y cerrar solo las órdenes que ya se entregaron completas.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Reglas de negocio**

- BR-PT-26. Solo el Jefe de operaciones y el Administrador cambian el estado de una orden.
- BR-PT-27. Las únicas transiciones válidas son ABIERTA → EN_PROCESO y EN_PROCESO → CERRADA; no se retrocede ni se salta un estado (SUP-09).
- BR-PT-28. Una orden solo se cierra cuando todos sus paquetes están ENTREGADO; una orden sin paquetes sí se puede cerrar (SUP-10).
- BR-PT-29. Una orden CERRADA no admite cambios de estado, paquetes nuevos ni movimientos de sus paquetes.

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-030 | Evento | Cuando el Jefe de operaciones o el Administrador cambia el estado de una orden siguiendo una transición válida (BR-PT-27, BR-PT-28), el sistema deberá guardar el estado nuevo, el usuario que lo cambió y la fecha-hora UTC, y registrar el cambio en la auditoría. |
| REQ-PT-031 | No deseado | Si se pide una transición distinta de ABIERTA → EN_PROCESO o EN_PROCESO → CERRADA, entonces el sistema deberá rechazarla con el mensaje «Cambio de estado no permitido: la orden está \<estado\>» y dejar la orden sin cambios. |
| REQ-PT-032 | No deseado | Si se intenta cerrar una orden que tiene al menos un paquete en un estado distinto de ENTREGADO, entonces el sistema deberá rechazar el cierre con el mensaje «La orden tiene \<n\> paquete(s) sin entregar». |
| REQ-PT-033 | Estado | Mientras una orden esté CERRADA, el sistema deberá rechazar cualquier cambio de su estado, el registro de paquetes nuevos en ella y cualquier movimiento de sus paquetes. |

**Criterios de aceptación**

```gherkin
Scenario: AC-030.1 Poner una orden en proceso
  Given la orden ORD-2026-0003 en estado ABIERTA
  And un Jefe de operaciones con sesión iniciada y correo jefe1@paqtrack.test
  When cambia el estado de la orden a EN_PROCESO
  Then la orden queda EN_PROCESO
  And la orden muestra a jefe1@paqtrack.test como quien hizo el cambio, con la fecha-hora
  And la auditoría tiene el registro "Cambiar estado de orden", ORD-2026-0003, "ABIERTA → EN_PROCESO", éxito

Scenario: AC-030.2 Rol sin permiso
  Given un Asesor de servicio con sesión iniciada
  And la orden ORD-2026-0003 en estado ABIERTA
  When envía directamente la petición para cambiarla a EN_PROCESO
  Then el sistema muestra "Acceso no autorizado"
  And la orden sigue ABIERTA
  And la auditoría registra el intento

Scenario Outline: AC-031.1 Transiciones permitidas y prohibidas
  Given una orden en estado <actual> cuyos paquetes están todos ENTREGADO
  When el Jefe de operaciones pide cambiarla a <nuevo>
  Then el sistema <resultado>

  Examples:
    | actual     | nuevo      | resultado                                                            |
    | ABIERTA    | EN_PROCESO | acepta el cambio                                                     |
    | EN_PROCESO | CERRADA    | acepta el cambio                                                     |
    | ABIERTA    | CERRADA    | rechaza con "Cambio de estado no permitido: la orden está ABIERTA"   |
    | EN_PROCESO | ABIERTA    | rechaza con "Cambio de estado no permitido: la orden está EN_PROCESO"|
    | CERRADA    | EN_PROCESO | rechaza con "Cambio de estado no permitido: la orden está CERRADA"   |
    | CERRADA    | ABIERTA    | rechaza con "Cambio de estado no permitido: la orden está CERRADA"   |

Scenario Outline: AC-032.1 Cierre según los paquetes entregados
  Given una orden EN_PROCESO con <total> paquetes, de los cuales <entregados> están ENTREGADO
  When el Jefe de operaciones intenta cerrarla
  Then el sistema <resultado>

  Examples:
    | total | entregados | resultado                                                   |
    | 3     | 3          | la cierra                                                   |
    | 3     | 2          | rechaza con "La orden tiene 1 paquete(s) sin entregar"      |
    | 0     | 0          | la cierra                                                   |

Scenario: AC-033.1 Orden cerrada no admite paquetes
  Given la orden ORD-2026-0001 en estado CERRADA
  When un Recepcionista intenta registrar un paquete válido en ella
  Then el sistema rechaza el registro con "La orden está cerrada: no admite paquetes nuevos"
  And no se consume ningún código de paquete

Scenario: AC-033.2 Orden cerrada no admite movimientos
  Given un paquete EN_BODEGA cuya orden figura CERRADA
  When el Operador de bodega intenta registrar cualquier movimiento
  Then el sistema rechaza el movimiento con "La orden está cerrada: no admite movimientos"
  # Por BR-PT-28 la interfaz no permite llegar a esta situación; se verifica con la prueba unitaria de la regla.

Scenario: AC-033.3 Ficha de una orden cerrada
  Given la orden ORD-2026-0001 en estado CERRADA
  When el Jefe de operaciones abre la orden
  Then la pantalla no ofrece cambiar el estado ni registrar paquetes
```

## HU-10 · Registrar Bodegas

**Historia.** Como Operador de bodega, quiero registrar las bodegas y los puntos de atención con su ciudad, y desactivarlos cuando dejen de operar, para que cada paquete se ubique siempre en un lugar conocido.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Reglas de negocio**

- BR-PT-30. Registran y desactivan bodegas el Operador de bodega y el Administrador; los demás roles con consulta solo las ven.
- BR-PT-31. El sistema genera el código con formato BOD-NNN, consecutivo único (SUP-11); el usuario no lo escribe.
- BR-PT-32. Son obligatorios el nombre (3 a 80 caracteres), la ciudad (3 a 60) y el tipo: BODEGA o PUNTO_DE_ATENCION (SUP-12).
- BR-PT-33. El nombre es único dentro de la misma ciudad (SUP-13).
- BR-PT-34. Toda bodega nace ACTIVA. Las bodegas no se borran: se desactivan y se pueden reactivar (SUP-14).
- BR-PT-35. No se desactiva una bodega que tiene paquetes EN_BODEGA en ella o EN_TRASLADO hacia ella (SUP-15).

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-034 | Evento | Cuando un usuario autorizado abre la opción Bodegas, el sistema deberá listar todas las bodegas con código, nombre, ciudad, tipo y estado (ACTIVA o INACTIVA), ordenadas por código. |
| REQ-PT-035 | Evento | Cuando el Operador de bodega o el Administrador registra una bodega con nombre, ciudad y tipo válidos, el sistema deberá crearla en estado ACTIVA con el siguiente código BOD-NNN. |
| REQ-PT-036 | No deseado | Si ya existe en la misma ciudad una bodega con el mismo nombre, entonces el sistema deberá rechazar el registro con el mensaje «Ya existe una bodega con ese nombre en \<ciudad\>». |
| REQ-PT-037 | No deseado | Si el nombre, la ciudad o el tipo faltan o no cumplen la longitud permitida, entonces el sistema deberá rechazar el registro, indicar el campo con error y no consumir ningún código. |
| REQ-PT-038 | Evento | Cuando el Operador de bodega o el Administrador desactiva una bodega sin paquetes en ella ni en camino hacia ella, el sistema deberá cambiarla a INACTIVA, dejar de ofrecerla como destino de movimientos y conservarla en el listado y en el historial de los paquetes que pasaron por ella. |
| REQ-PT-039 | No deseado | Si la bodega que se quiere desactivar tiene paquetes EN_BODEGA en ella o EN_TRASLADO hacia ella, entonces el sistema deberá rechazar la desactivación e indicar cuántos paquetes tiene. |
| REQ-PT-040 | Ubicuo | El sistema deberá impedir que se borre una bodega, aun cuando esté INACTIVA. |

**Criterios de aceptación**

```gherkin
Scenario: AC-034.1 Listar bodegas
  Given las bodegas BOD-001 ACTIVA y BOD-002 INACTIVA
  When un Auditor abre la opción Bodegas
  Then el sistema lista BOD-001 y BOD-002 con código, nombre, ciudad, tipo y estado
  And no ofrece registrar ni desactivar bodegas

Scenario: AC-035.1 Registro exitoso
  Given un Operador de bodega con sesión iniciada
  And la última bodega registrada es BOD-002
  When registra la bodega "Bodega Central" en la ciudad "Bucaramanga" de tipo BODEGA
  Then el sistema crea la bodega BOD-003 en estado ACTIVA

Scenario: AC-035.2 Rol sin permiso
  Given un Mensajero con sesión iniciada
  When escribe en el navegador la dirección del formulario "Registrar bodega"
  Then el sistema muestra "Acceso no autorizado"
  And no se crea ninguna bodega

Scenario Outline: AC-036.1 Nombre único por ciudad
  Given que existe la bodega "Bodega Central" en "Bucaramanga"
  When el Operador de bodega registra una bodega con nombre <nombre> en la ciudad <ciudad>
  Then el sistema <resultado> el registro

  Examples:
    | nombre             | ciudad      | resultado |
    | "Bodega Central"   | Bucaramanga | rechaza   |
    | " bodega central " | Bucaramanga | rechaza   |
    | "Bodega Central"   | Cúcuta      | acepta    |

Scenario Outline: AC-037.1 Longitud del nombre
  Given un Operador de bodega con sesión iniciada
  When registra una bodega con un nombre de <caracteres> caracteres, ciudad y tipo válidos
  Then el sistema <resultado> el registro

  Examples:
    | caracteres | resultado |
    | 2          | rechaza   |
    | 3          | acepta    |
    | 80         | acepta    |
    | 81         | rechaza   |

Scenario: AC-037.2 Tipo obligatorio
  Given la última bodega registrada es BOD-003
  When el Operador de bodega registra una bodega sin tipo
  Then el sistema rechaza el registro e indica que el tipo es obligatorio
  And la siguiente bodega que se registre recibe el código BOD-004

Scenario: AC-038.1 Desactivar una bodega vacía
  Given la bodega BOD-003 ACTIVA sin paquetes EN_BODEGA ni EN_TRASLADO hacia ella
  When el Operador de bodega la desactiva
  Then la bodega queda INACTIVA y sigue en el listado
  And no aparece como opción de recepción ni de destino de traslado

Scenario: AC-038.2 Reactivar una bodega
  Given la bodega BOD-003 INACTIVA
  When el Administrador la activa
  Then la bodega queda ACTIVA y vuelve a aparecer como opción de recepción

Scenario Outline: AC-039.1 Desactivar una bodega con paquetes
  Given la bodega BOD-001 con <enBodega> paquetes EN_BODEGA y <enCamino> paquetes EN_TRASLADO hacia ella
  When el Operador de bodega intenta desactivarla
  Then el sistema <resultado>

  Examples:
    | enBodega | enCamino | resultado                                                         |
    | 0        | 0        | la desactiva                                                      |
    | 1        | 0        | rechaza con "La bodega tiene 1 paquete(s) en ella o en camino"    |
    | 0        | 2        | rechaza con "La bodega tiene 2 paquete(s) en ella o en camino"    |

Scenario: AC-040.1 Una bodega no se borra
  Given la bodega BOD-002 INACTIVA
  When un Administrador busca la opción de borrarla o envía directamente una petición de borrado
  Then el sistema no ofrece la opción y rechaza la petición
  And BOD-002 sigue en el listado
```

## HU-11 · Registrar la Recepción de un Paquete en Bodega

**Historia.** Como Operador de bodega, quiero registrar la recepción de un paquete en una bodega activa, para que su ubicación quede registrada desde que sale del mostrador o llega de un traslado.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Reglas de negocio**

- BR-PT-36. Solo el Operador de bodega registra recepciones (ACL-04).
- BR-PT-37. Se reciben paquetes REGISTRADO (vienen del Mostrador) o EN_TRASLADO (vienen de otra bodega), y solo en una bodega ACTIVA.
- BR-PT-38. Un paquete EN_TRASLADO solo se recibe en la bodega destino de su traslado.
- BR-PT-39. Al recibirse, el paquete queda EN_BODEGA, en esa bodega y en la ubicación interna «Zona de recepción» (SUP-16).

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-041 | Evento | Cuando el Operador de bodega registra la recepción de un paquete REGISTRADO en una bodega activa, el sistema deberá cambiarlo a EN_BODEGA en esa bodega, con ubicación interna «Zona de recepción», y guardar un movimiento RECEPCION con origen Mostrador y destino la bodega. |
| REQ-PT-042 | Evento | Cuando el Operador de bodega registra la recepción de un paquete EN_TRASLADO en la bodega destino de su traslado, el sistema deberá cambiarlo a EN_BODEGA en esa bodega, con ubicación interna «Zona de recepción», y guardar un movimiento RECEPCION con origen la bodega de donde salió y destino la bodega que lo recibe. |
| REQ-PT-043 | No deseado | Si la bodega de recepción está INACTIVA, o el paquete está EN_TRASLADO hacia otra bodega, entonces el sistema deberá rechazar la recepción con el mensaje «La bodega \<código\> está inactiva» o «El paquete va en traslado hacia \<código\>», según el caso, y no cambiar el paquete. |

**Criterios de aceptación**

```gherkin
Scenario: AC-041.1 Recepción desde el mostrador
  Given el paquete ORD-2026-0003-PQ-001 en estado REGISTRADO y ubicación Mostrador
  And la bodega BOD-001 ACTIVA
  When un Operador de bodega registra su recepción en BOD-001
  Then el paquete queda EN_BODEGA en BOD-001 con ubicación interna "Zona de recepción"
  And el historial muestra un movimiento RECEPCION de Mostrador a BOD-001 con el Operador y la fecha-hora

Scenario: AC-041.2 Rol sin permiso
  Given el paquete ORD-2026-0003-PQ-001 en estado REGISTRADO
  When un Recepcionista envía directamente la petición de recepción en BOD-001
  Then el sistema muestra "Acceso no autorizado"
  And el paquete sigue REGISTRADO en Mostrador

Scenario: AC-042.1 Recepción al terminar un traslado
  Given el paquete ORD-2026-0003-PQ-001 EN_TRASLADO de BOD-001 hacia BOD-002
  When un Operador de bodega registra su recepción en BOD-002
  Then el paquete queda EN_BODEGA en BOD-002 con ubicación interna "Zona de recepción"
  And el movimiento RECEPCION tiene origen BOD-001 y destino BOD-002

Scenario Outline: AC-043.1 Bodega de recepción
  Given un paquete en estado <estado>
  When un Operador de bodega registra su recepción en <bodega>
  Then el sistema <resultado>

  Examples:
    | estado                   | bodega             | resultado                                                    |
    | REGISTRADO               | BOD-001 (ACTIVA)   | acepta la recepción                                          |
    | REGISTRADO               | BOD-004 (INACTIVA) | rechaza con "La bodega BOD-004 está inactiva"                |
    | EN_TRASLADO hacia BOD-002 | BOD-002 (ACTIVA)  | acepta la recepción                                          |
    | EN_TRASLADO hacia BOD-002 | BOD-003 (ACTIVA)  | rechaza con "El paquete va en traslado hacia BOD-002"        |
```

## HU-12 · Registrar Movimientos del Paquete

**Historia.** Como Operador de bodega, quiero registrar el almacenamiento, el traslado entre bodegas y el despacho a ruta de un paquete, y como Mensajero quiero registrar su entrega, para que cada cambio de lugar quede registrado y el sistema rechace los movimientos que no tienen sentido.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Reglas de negocio**

- BR-PT-40. Todo movimiento sigue la máquina de estados del paquete; cualquier otra combinación se rechaza.
- BR-PT-41. RECEPCION, ALMACENAMIENTO, TRASLADO y DESPACHO los registra solo el Operador de bodega; ENTREGA, solo el Mensajero (ACL-04, SUP-22).
- BR-PT-42. Cada movimiento guarda paquete, tipo, estado anterior y nuevo, origen, destino, usuario, rol, fecha-hora UTC puesta por el servidor (SUP-17) y una observación opcional de hasta 300 caracteres (SUP-18).
- BR-PT-43. El ALMACENAMIENTO cambia la ubicación interna dentro de la misma bodega; la nueva tiene de 2 a 40 caracteres y es distinta de la actual (SUP-19).
- BR-PT-44. El TRASLADO va hacia una bodega ACTIVA distinta de la bodega actual.
- BR-PT-45. La ENTREGA exige el nombre de quien recibe, de 3 a 100 caracteres (SUP-23). En el Sprint 3, el cambio CR-001 exigirá además un código de verificación de 6 dígitos.
- BR-PT-46. No se registran movimientos de paquetes cuya orden esté CERRADA (BR-PT-29).

**Menú y acciones esperadas en el Sprint 2** (amplía la tabla de HU-04; ACL-02 y ACL-04)

| Rol | Bodegas (ver) | Registrar o desactivar bodega | Cambiar estado de orden | Movimientos de bodega | Entrega | Historial del paquete |
| --- | --- | --- | --- | --- | --- | --- |
| Administrador | Sí | Sí | Sí | No | No | Sí |
| Asesor de servicio | Sí | No | No | No | No | Sí |
| Jefe de operaciones | Sí | No | Sí | No | No | Sí |
| Recepcionista | Sí | No | No | No | No | Sí |
| Operador de bodega | Sí | Sí | No | Sí | No | Sí |
| Coordinador de rutas | Sí | No | No | No | No | Sí |
| Mensajero | Sí | No | No | No | Sí | Sí |
| Auditor | Sí | No | No | No | No | Sí |
| Consultor | No | No | No | No | No | No |

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-044 | Ubicuo | El sistema deberá ofrecer en la ficha del paquete solo los movimientos que la máquina de estados permite para su estado actual y para el rol del usuario. |
| REQ-PT-045 | Ubicuo | El sistema deberá validar cada movimiento contra la máquina de estados y guardar cada movimiento aceptado con los datos de BR-PT-42. |
| REQ-PT-046 | Evento | Cuando el Operador de bodega registra el almacenamiento de un paquete EN_BODEGA con una ubicación interna nueva válida, el sistema deberá cambiar su ubicación interna dentro de la misma bodega y mantenerlo EN_BODEGA. |
| REQ-PT-047 | Evento | Cuando el Operador de bodega registra el traslado de un paquete EN_BODEGA hacia otra bodega activa, el sistema deberá cambiarlo a EN_TRASLADO y mostrar como ubicación «En traslado hacia \<código destino\>». |
| REQ-PT-048 | Evento | Cuando el Operador de bodega registra el despacho a ruta de un paquete EN_BODEGA, el sistema deberá cambiarlo a EN_RUTA y mostrar como ubicación «En ruta». |
| REQ-PT-049 | Evento | Cuando un Mensajero registra la entrega de un paquete EN_RUTA con el nombre de quien recibe, el sistema deberá cambiarlo a ENTREGADO, mostrar como ubicación «Entregado a \<nombre\>» y guardar ese nombre en el movimiento. |
| REQ-PT-050 | No deseado | Si el movimiento pedido no está permitido para el estado actual del paquete, entonces el sistema deberá rechazarlo con el mensaje «Movimiento no permitido: el paquete está \<estado\>», sin cambiar el paquete ni guardar el movimiento. |
| REQ-PT-051 | No deseado | Si el destino de un traslado es la misma bodega en la que está el paquete o una bodega INACTIVA, entonces el sistema deberá rechazar el traslado con el mensaje «El destino debe ser otra bodega activa». |
| REQ-PT-052 | No deseado | Si un usuario pide un movimiento que su rol no autoriza (BR-PT-41), entonces el sistema deberá negar el acceso con el mensaje «Acceso no autorizado», no registrar el movimiento y dejar el intento en la auditoría. |
| REQ-PT-053 | No deseado | Si dos usuarios registran al mismo tiempo un movimiento sobre el mismo paquete, entonces el sistema deberá aceptar solo el primero y rechazar el segundo con el mensaje «El paquete cambió mientras registrabas el movimiento; revisa su estado e inténtalo de nuevo». |
| REQ-PT-054 | No deseado | Si la nueva ubicación interna de un almacenamiento falta, no cumple la longitud o es igual a la actual, o si falta el nombre de quien recibe una entrega, entonces el sistema deberá rechazar el movimiento e indicar el campo con error. |
| REQ-PT-055 | Opcional | Donde el paquete sea de tipo FRÁGIL, el sistema deberá mostrar el aviso «Paquete frágil: manipular con cuidado» en su ficha y en cada formulario de movimiento (SUP-20). |

**Criterios de aceptación**

```gherkin
Scenario Outline: AC-044.1 Acciones según el estado y el rol
  Given un paquete en estado <estado> de una orden no cerrada
  When un usuario con rol <rol> abre la ficha del paquete
  Then ve exactamente las acciones <acciones>

  Examples:
    | rol                | estado      | acciones                                  |
    | Operador de bodega | REGISTRADO  | Recepción                                 |
    | Operador de bodega | EN_BODEGA   | Almacenamiento, Traslado, Despacho a ruta |
    | Operador de bodega | EN_TRASLADO | Recepción                                 |
    | Operador de bodega | EN_RUTA     | ninguna                                   |
    | Mensajero          | EN_RUTA     | Entrega                                   |
    | Mensajero          | EN_BODEGA   | ninguna                                   |
    | Administrador      | EN_BODEGA   | ninguna                                   |
    | Auditor            | REGISTRADO  | ninguna                                   |

Scenario Outline: AC-045.1 Movimientos permitidos por la máquina de estados
  Given un paquete en estado <actual> de una orden no cerrada
  When el rol <rol> registra un movimiento <movimiento> con datos válidos
  Then el paquete queda en estado <nuevo>
  And el historial tiene un movimiento más

  Examples:
    | actual      | movimiento     | rol                | nuevo       |
    | REGISTRADO  | RECEPCION      | Operador de bodega | EN_BODEGA   |
    | EN_BODEGA   | ALMACENAMIENTO | Operador de bodega | EN_BODEGA   |
    | EN_BODEGA   | TRASLADO       | Operador de bodega | EN_TRASLADO |
    | EN_TRASLADO | RECEPCION      | Operador de bodega | EN_BODEGA   |
    | EN_BODEGA   | DESPACHO       | Operador de bodega | EN_RUTA     |
    | EN_RUTA     | ENTREGA        | Mensajero          | ENTREGADO   |

Scenario: AC-045.2 Datos guardados en un movimiento
  Given el paquete ORD-2026-0003-PQ-001 EN_BODEGA en BOD-001
  When bodega1@paqtrack.test registra un traslado hacia BOD-002 con la observación "Sale en el camión de las 14:00"
  Then el movimiento guardado tiene el tipo TRASLADO, el estado anterior EN_BODEGA, el estado nuevo EN_TRASLADO, el origen BOD-001, el destino BOD-002, el usuario bodega1@paqtrack.test, el rol Operador de bodega, la fecha-hora UTC y la observación

Scenario: AC-046.1 Almacenamiento dentro de la bodega
  Given el paquete ORD-2026-0003-PQ-001 EN_BODEGA en BOD-001, en la ubicación interna "Zona de recepción"
  When el Operador de bodega registra su almacenamiento en "Estante A-03"
  Then el paquete sigue EN_BODEGA en BOD-001
  And su ubicación interna es "Estante A-03"
  And el movimiento tiene origen "BOD-001 · Zona de recepción" y destino "BOD-001 · Estante A-03"

Scenario: AC-047.1 Traslado entre bodegas
  Given el paquete ORD-2026-0003-PQ-001 EN_BODEGA en BOD-001
  And la bodega BOD-002 ACTIVA
  When el Operador de bodega registra su traslado hacia BOD-002
  Then el paquete queda EN_TRASLADO
  And su ubicación es "En traslado hacia BOD-002"

Scenario: AC-048.1 Despacho a ruta
  Given el paquete ORD-2026-0003-PQ-001 EN_BODEGA en BOD-002
  When el Operador de bodega registra su despacho a ruta
  Then el paquete queda EN_RUTA con ubicación "En ruta"
  And el movimiento tiene origen BOD-002 y destino Ruta

Scenario: AC-049.1 Entrega al destinatario
  Given el paquete ORD-2026-0003-PQ-001 EN_RUTA
  When un Mensajero registra su entrega indicando que la recibió "Marta Rincón"
  Then el paquete queda ENTREGADO con ubicación "Entregado a Marta Rincón"
  And el movimiento ENTREGA guarda el nombre "Marta Rincón"

Scenario Outline: AC-050.1 Movimientos incompatibles
  Given un paquete en estado <actual> de una orden no cerrada
  When el rol autorizado intenta registrar un movimiento <movimiento>
  Then el sistema lo rechaza con "Movimiento no permitido: el paquete está <actual>"
  And el paquete no cambia y no se guarda ningún movimiento

  Examples:
    | actual      | movimiento     |
    | REGISTRADO  | ALMACENAMIENTO |
    | REGISTRADO  | TRASLADO       |
    | REGISTRADO  | DESPACHO       |
    | REGISTRADO  | ENTREGA        |
    | EN_BODEGA   | RECEPCION      |
    | EN_BODEGA   | ENTREGA        |
    | EN_TRASLADO | ALMACENAMIENTO |
    | EN_TRASLADO | TRASLADO       |
    | EN_TRASLADO | DESPACHO       |
    | EN_TRASLADO | ENTREGA        |
    | EN_RUTA     | RECEPCION      |
    | EN_RUTA     | ALMACENAMIENTO |
    | EN_RUTA     | TRASLADO       |
    | EN_RUTA     | DESPACHO       |
    | ENTREGADO   | RECEPCION      |
    | ENTREGADO   | ENTREGA        |

Scenario Outline: AC-051.1 Destino del traslado
  Given un paquete EN_BODEGA en BOD-001
  When el Operador de bodega registra su traslado hacia <destino>
  Then el sistema <resultado>

  Examples:
    | destino            | resultado                                                    |
    | BOD-002 (ACTIVA)   | acepta el traslado                                           |
    | BOD-001 (ACTIVA)   | rechaza con "El destino debe ser otra bodega activa"         |
    | BOD-004 (INACTIVA) | rechaza con "El destino debe ser otra bodega activa"         |

Scenario Outline: AC-052.1 Movimiento con un rol no autorizado
  Given un paquete en estado <estado>
  When un usuario con rol <rol> envía directamente la petición de <movimiento>
  Then el sistema muestra "Acceso no autorizado"
  And el paquete no cambia
  And la auditoría registra el intento

  Examples:
    | rol                  | estado    | movimiento |
    | Operador de bodega   | EN_RUTA   | ENTREGA    |
    | Mensajero            | EN_BODEGA | DESPACHO   |
    | Administrador        | EN_BODEGA | TRASLADO   |
    | Coordinador de rutas | REGISTRADO| RECEPCION  |

Scenario: AC-053.1 Dos movimientos al mismo tiempo
  Given el paquete ORD-2026-0003-PQ-001 EN_BODEGA en BOD-001
  And dos Operadores de bodega abrieron su ficha al mismo tiempo
  When el primero registra un despacho a ruta y luego el segundo registra un traslado hacia BOD-002
  Then el despacho se acepta y el paquete queda EN_RUTA
  And el traslado se rechaza con "El paquete cambió mientras registrabas el movimiento; revisa su estado e inténtalo de nuevo"

Scenario Outline: AC-054.1 Ubicación interna del almacenamiento
  Given un paquete EN_BODEGA con ubicación interna "Zona de recepción"
  When el Operador de bodega registra un almacenamiento con la ubicación <ubicacion>
  Then el sistema <resultado>

  Examples:
    | ubicacion                 | resultado |
    | (vacía)                   | rechaza   |
    | 1 carácter                | rechaza   |
    | 2 caracteres              | acepta    |
    | 40 caracteres             | acepta    |
    | 41 caracteres             | rechaza   |
    | "Zona de recepción"       | rechaza   |

Scenario: AC-054.2 Entrega sin nombre de quien recibe
  Given un paquete EN_RUTA
  When un Mensajero registra la entrega sin el nombre de quien recibe
  Then el sistema rechaza la entrega e indica que el nombre de quien recibe es obligatorio
  And el paquete sigue EN_RUTA

Scenario Outline: AC-055.1 Aviso de paquete frágil
  Given un paquete de tipo <tipo> EN_BODEGA
  When el Operador de bodega abre su ficha y el formulario de traslado
  Then el aviso "Paquete frágil: manipular con cuidado" <aviso>

  Examples:
    | tipo   | aviso      |
    | FRÁGIL | aparece    |
    | CAJA   | no aparece |
    | SOBRE  | no aparece |
```

## HU-13 · Consultar el Historial de un Paquete

**Historia.** Como usuario autorizado, quiero consultar el historial cronológico de un paquete y rastrearlo por su código, para saber por dónde ha pasado, quién lo movió y cuándo.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Reglas de negocio**

- BR-PT-47. El historial empieza con el registro del paquete en el Mostrador y sigue con todos sus movimientos, del más antiguo al más reciente.
- BR-PT-48. Los movimientos solo se agregan: nadie los edita ni los borra, incluido el Administrador.
- BR-PT-49. Consultan el historial los roles con consulta; el Consultor no (ACL-02).

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-056 | Evento | Cuando un rol autorizado registra un paquete (HU-07), el sistema deberá guardar como primer evento de su historial un movimiento REGISTRO con destino Mostrador, el usuario y la fecha-hora UTC. |
| REQ-PT-057 | Evento | Cuando un usuario autorizado abre la ficha de un paquete, el sistema deberá mostrar su historial del evento más antiguo al más reciente, con fecha-hora en hora de Bogotá, tipo de movimiento, estado anterior y nuevo, origen, destino, usuario y observación. |
| REQ-PT-058 | Ubicuo | El sistema deberá impedir que se edite o se borre cualquier movimiento del historial. |
| REQ-PT-059 | Evento | Cuando un usuario autorizado rastrea un paquete escribiendo su código, sin distinguir mayúsculas de minúsculas, el sistema deberá abrir la ficha de ese paquete con su historial. |
| REQ-PT-060 | No deseado | Si el código rastreado no corresponde a ningún paquete, entonces el sistema deberá mostrar «No se encontró el paquete \<código\>» sin generar un error. |

**Criterios de aceptación**

```gherkin
Scenario: AC-056.1 El registro abre el historial
  Given la orden ORD-2026-0003 ABIERTA
  When el Recepcionista recepcion1@paqtrack.test registra el paquete ORD-2026-0003-PQ-002
  Then el historial del paquete tiene un solo evento: REGISTRO, destino Mostrador, recepcion1@paqtrack.test y la fecha-hora

Scenario: AC-057.1 Historial en orden cronológico
  Given el paquete ORD-2026-0003-PQ-001 con los eventos REGISTRO, RECEPCION, TRASLADO, RECEPCION, DESPACHO y ENTREGA
  When un Auditor abre su ficha
  Then ve los 6 eventos en ese orden, del más antiguo al más reciente
  And cada evento muestra fecha-hora, tipo, estado anterior y nuevo, origen, destino, usuario y observación

Scenario: AC-058.1 Historial inalterable
  Given un movimiento existente del paquete ORD-2026-0003-PQ-001
  When cualquier usuario, incluido el Administrador, intenta editarlo o borrarlo
  Then la ficha no ofrece esas opciones
  And una petición directa de edición o borrado se rechaza y el movimiento no cambia

Scenario: AC-059.1 Rastrear por código
  Given que existe el paquete ORD-2026-0003-PQ-001
  When un Coordinador de rutas rastrea "ord-2026-0003-pq-001"
  Then el sistema abre la ficha de ORD-2026-0003-PQ-001 con su historial

Scenario: AC-059.2 El Consultor no ve el historial
  Given un Consultor con sesión iniciada
  When escribe en el navegador la dirección de la ficha de ORD-2026-0003-PQ-001
  Then el sistema muestra "Acceso no autorizado"

Scenario: AC-060.1 Paquete inexistente
  Given que no existe el paquete ORD-2026-0003-PQ-099
  When un Mensajero rastrea "ORD-2026-0003-PQ-099"
  Then el sistema muestra "No se encontró el paquete ORD-2026-0003-PQ-099"
```

## Requisitos Transversales

Aplican a todas las historias del Sprint 2 y se revisan en la Definition of Done.

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-061 | Ubicuo | El sistema deberá registrar en la auditoría el usuario, el rol, la acción, el objeto, el resultado (éxito o rechazo con su motivo) y la fecha-hora UTC de cada cambio de estado de orden, cada registro, desactivación o activación de bodega y cada movimiento de paquete, aceptado o rechazado. |
| NFR-PT-003 | Ubicuo | El sistema deberá cargar la ficha de un paquete con 50 movimientos en su historial en menos de 2 segundos, medido con las herramientas de red del navegador. |
| NFR-PT-004 | Ubicuo | La máquina de estados del paquete deberá estar en una clase de dominio sin dependencias de Spring ni de la base de datos, con una prueba automatizada por cada fila permitida y por cada rechazo de AC-050.1. |

```gherkin
Scenario: AC-061.1 Auditoría de un movimiento rechazado
  Given el paquete ORD-2026-0003-PQ-001 EN_RUTA
  When el Operador de bodega intenta registrar un traslado
  Then la auditoría tiene un registro con el Operador, su rol, la acción "Registrar movimiento TRASLADO", ORD-2026-0003-PQ-001, "RECHAZO: Movimiento no permitido: el paquete está EN_RUTA" y la fecha-hora UTC

Scenario: AC-NFR-003.1 Tiempo de la ficha con historial largo
  Given un paquete con 50 movimientos en su historial en el entorno de pruebas
  When un Auditor abre su ficha
  Then la pestaña Red del navegador muestra que la página cargó en menos de 2 segundos

Scenario: AC-NFR-004.1 Regla probada sin base de datos
  Given la clase de dominio de la máquina de estados
  When se ejecutan sus pruebas JUnit sin ninguna base de datos en marcha
  Then todas las pruebas pasan
```

# Ajustes tras la Sprint Review

En la revisión del Sprint 2 el Product Owner (docente) pidió cuatro cambios. Siguiendo la regla de SDD «si cambia el comportamiento, primero cambia la spec», se registran aquí antes de aplicarlos. El comportamiento de HU-01 a HU-13 no cambia: los mismos criterios de aceptación siguen vigentes y se volvieron a probar.

## Decisiones técnicas

| ID | Decisión | Motivo | Consecuencia |
| --- | --- | --- | --- |
| ADR-01 | La base de datos pasa de MongoDB a **PostgreSQL**. | Indicación del PO: la base debe ser MySQL o PostgreSQL. Se eligió PostgreSQL porque ya estaba instalado en el equipo de desarrollo. | Las colecciones pasan a ser tablas relacionadas: una orden tiene muchos paquetes y un paquete tiene muchos movimientos. |
| ADR-02 | El acceso a datos usa **Spring Data JPA**: entidades con `@Entity` y repositorios que extienden `JpaRepository`. | Indicación del PO: usar repositorios JPA. | Hibernate crea las tablas a partir de las entidades. El historial y la auditoría son entidades inmutables (`@Immutable`) que rechazan la edición y el borrado. |
| ADR-03 | **No hay capa de servicios** (`@Service`): los controladores usan directamente los repositorios JPA. | Indicación del PO. | Las reglas de negocio puras (`ReglasMovimiento`, `ReglasOrden`, `PoliticaContrasena`) quedan como clases Java sin anotaciones de Spring, para seguir probándolas con JUnit (NFR-PT-004). |
| ADR-04 | La interfaz sigue siendo de **páginas web con Thymeleaf** (`@Controller`); no hay API REST (`@RestController`). | Indicación del PO. | Sin cambios: ya cumplía. |

## CR-002 · Página de Aterrizaje

**Historia.** Como visitante, quiero ver una página de presentación de PaqTrack antes de iniciar sesión, para entender qué hace el sistema y entrar desde allí.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Reglas de negocio**

- BR-PT-50. La página de aterrizaje es pública: no exige iniciar sesión y no muestra datos de órdenes, paquetes ni personas.
- BR-PT-51. Después de iniciar sesión, cada usuario llega a su panel de inicio (HU-04), no a la página de aterrizaje.

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-062 | Evento | Cuando un visitante abre la dirección principal del sistema, el sistema deberá mostrar la página de aterrizaje con el propósito de PaqTrack, el recorrido de estados del paquete, sus funciones, los 9 roles y un botón «Iniciar sesión». |
| REQ-PT-063 | Estado | Mientras el usuario tenga la sesión iniciada, el sistema deberá cambiar en la página de aterrizaje el botón «Iniciar sesión» por «Ir a mi panel». |
| REQ-PT-064 | No deseado | Si un visitante sin sesión pide el panel de inicio o cualquier función interna, entonces el sistema deberá llevarlo a la pantalla de inicio de sesión. |

**Criterios de aceptación**

```gherkin
Scenario: AC-062.1 Página pública
  Given un visitante sin sesión iniciada
  When abre la dirección principal de PaqTrack
  Then ve la página de aterrizaje con el texto "Que ningún paquete pierda su rastro"
  And ve el botón "Iniciar sesión"

Scenario: AC-063.1 Usuario con sesión
  Given un Mensajero con sesión iniciada
  When abre la dirección principal de PaqTrack
  Then ve el botón "Ir a mi panel" en lugar de "Iniciar sesión"

Scenario: AC-064.1 Panel protegido
  Given un visitante sin sesión iniciada
  When escribe la dirección del panel de inicio
  Then el sistema lo lleva a la pantalla de inicio de sesión
```

## CR-003 · Ciudades de Colombia desde una API Externa

**Historia.** Como asesor de servicio, quiero elegir la ciudad del destinatario de la lista oficial de municipios de Colombia, para que las órdenes no queden con ciudades mal escritas o inexistentes.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Decisión técnica**

| ID | Decisión | Motivo | Consecuencia |
| --- | --- | --- | --- |
| ADR-05 | Se consume la API pública **API Colombia** (`https://api-colombia.com/api/v1`, recursos `City` y `Department`). | Indicación del PO: el proyecto debe consumir una API externa. API Colombia es gratuita, no pide registro ni llave y sus datos (1.123 municipios y 33 departamentos) sirven directamente al negocio de envíos. | La consulta la hace el servidor con `RestClient` de Spring desde el componente `ApiColombia` (paquete `externo`). PaqTrack sigue sin publicar API propia (ADR-04) y sin capa de servicios (ADR-03). |

**Reglas de negocio**

- BR-PT-52. La ciudad del destinatario se guarda con el formato «Ciudad (Departamento)», por ejemplo «Cúcuta (Norte de Santander)», porque hay municipios con el mismo nombre en departamentos distintos.
- BR-PT-53. La lista se consulta a la API una sola vez y se guarda en memoria durante 24 horas; si la API falla, se vuelve a intentar a los 5 minutos.
- BR-PT-54. Si la API Colombia no está disponible, registrar órdenes no se detiene: la ciudad se escribe a mano, como en el Sprint 1.

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-065 | Evento | Cuando un usuario autorizado abre «Registrar orden», el sistema deberá ofrecer en el campo Ciudad del destinatario la lista de municipios de Colombia obtenida de API Colombia, con el formato «Ciudad (Departamento)» y en orden alfabético. |
| REQ-PT-066 | No deseado | Si la ciudad enviada no está en la lista de API Colombia, entonces el sistema deberá rechazar la orden con el mensaje «Elige una ciudad de la lista oficial de Colombia» y no gastar un código de orden. |
| REQ-PT-067 | No deseado | Si API Colombia no responde en 5 segundos o responde con error, entonces el sistema deberá permitir escribir la ciudad a mano y mostrar el aviso «No se pudo consultar API Colombia; escribe la ciudad». |
| REQ-PT-068 | Ubicuo | El sistema deberá consultar API Colombia desde el servidor, sin exponer datos de órdenes ni de personas a la API externa. |

**Criterios de aceptación**

```gherkin
Scenario: AC-065.1 Lista de ciudades en el formulario
  Given un Asesor de servicio con sesión iniciada
  And API Colombia responde con sus municipios y departamentos
  When abre "Registrar orden"
  Then el campo Ciudad sugiere "Cúcuta (Norte de Santander)"

Scenario: AC-066.1 Ciudad fuera de la lista
  Given la lista de API Colombia está cargada
  When el Asesor registra una orden con la ciudad "Ciudad Inventada"
  Then ve el mensaje "Elige una ciudad de la lista oficial de Colombia"
  And la orden no se registra

Scenario: AC-066.2 Ciudad escrita en minúsculas
  Given la lista de API Colombia está cargada
  When el Asesor registra una orden con la ciudad "cúcuta (norte de santander)"
  Then la orden queda con la ciudad "Cúcuta (Norte de Santander)"

Scenario: AC-067.1 API no disponible
  Given API Colombia no responde
  When el Asesor abre "Registrar orden"
  Then ve el aviso "No se pudo consultar API Colombia; escribe la ciudad"
  And puede registrar la orden con la ciudad "Cúcuta" escrita a mano
```

# Matriz de Trazabilidad del Sprint 2

Las 5 historias y los cambios CR-002 y CR-003 quedan cubiertos por 39 requisitos EARS, 2 no funcionales y 51 escenarios. La columna Prueba indica las clases JUnit (cada método lleva el AC en su nombre, por ejemplo `ac050_1_movimientosIncompatiblesSeRechazan`) y lo que se verificó a mano en la aplicación con PostgreSQL. `FlujoPaqueteIntegracionTest` recorre el flujo completo con los controladores y los repositorios JPA reales sobre una base H2 en memoria. Resultado: 104 pruebas automatizadas, 0 fallas (incluye `DatosDemoTest`, que verifica que los datos de demostración del sitio en línea respetan la máquina de estados).

| HU | Requisitos | Criterios de aceptación | Prueba |
| --- | --- | --- | --- |
| HU-09 | REQ-PT-030 a REQ-PT-033 | AC-030.1, AC-030.2, AC-031.1, AC-032.1, AC-033.1, AC-033.2, AC-033.3 | `ReglasOrdenTest`, `FlujoPaqueteIntegracionTest` (AC-030.1, AC-031.1, AC-032.1), `SeguridadWebTest` (AC-030.1, AC-030.2), `ReglasMovimientoTest.ac033_2`; manual: AC-033.3 |
| HU-10 | REQ-PT-034 a REQ-PT-040 | AC-034.1, AC-035.1, AC-035.2, AC-036.1, AC-037.1, AC-037.2, AC-038.1, AC-038.2, AC-039.1, AC-040.1 | `FlujoPaqueteIntegracionTest` (AC-035.1, AC-036.1, AC-037.2, AC-039.1, AC-040.1), `SeguridadWebTest` (AC-035.2, AC-040.1); manual: AC-034.1, AC-037.1, AC-038.1, AC-038.2 |
| HU-11 | REQ-PT-041 a REQ-PT-043 | AC-041.1, AC-041.2, AC-042.1, AC-043.1 | `ReglasMovimientoTest`, `FlujoPaqueteIntegracionTest` (AC-041.1, AC-042.1, AC-043.1), `SeguridadWebTest.ac041_2` |
| HU-12 | REQ-PT-044 a REQ-PT-055 | AC-044.1, AC-045.1, AC-045.2, AC-046.1, AC-047.1, AC-048.1, AC-049.1, AC-050.1, AC-051.1, AC-052.1, AC-053.1, AC-054.1, AC-054.2, AC-055.1 | `ReglasMovimientoTest`, `FlujoPaqueteIntegracionTest` (flujo completo, AC-050.1, AC-053.1, AC-054.1, AC-054.2, AC-055.1), `SeguridadWebTest` (AC-052.1) |
| HU-13 | REQ-PT-056 a REQ-PT-060 | AC-056.1, AC-057.1, AC-058.1, AC-059.1, AC-059.2, AC-060.1 | `FlujoPaqueteIntegracionTest` (AC-056.1, AC-057.1, AC-058.1, AC-059.1), `SeguridadWebTest` (AC-058.1, AC-059.2); manual: AC-060.1 |
| CR-002 | REQ-PT-062 a REQ-PT-064 | AC-062.1, AC-063.1, AC-064.1 | `FlujoPaqueteIntegracionTest.cr002_...`, `SeguridadWebTest.cr002_...`; manual: AC-063.1 |
| CR-003 | REQ-PT-065 a REQ-PT-068 | AC-065.1, AC-066.1, AC-066.2, AC-067.1 | `ApiColombiaTest` (API simulada, error y caída), `FlujoPaqueteIntegracionTest.cr003_...`; manual: AC-065.1 contra la API real |
| Transversal | REQ-PT-061, NFR-PT-003, NFR-PT-004 | AC-061.1, AC-NFR-003.1, AC-NFR-004.1 | `FlujoPaqueteIntegracionTest.ac050_1` (AC-061.1); `ReglasMovimientoTest` y `ReglasOrdenTest` corren sin base de datos (AC-NFR-004.1); manual: AC-NFR-003.1 |

# Referencias

::: {custom-style="Bibliography"}
API Colombia. (s. f.). *API Colombia: API pública de información de Colombia* [Interfaz de programación de aplicaciones]. Recuperado el 3 de diciembre de 2026 de https://api-colombia.com

ISO/IEC/IEEE. (2018). *Systems and software engineering — Life cycle processes — Requirements engineering* (ISO/IEC/IEEE 29148:2018).

Ley 1581 de 2012. Por la cual se dictan disposiciones generales para la protección de datos personales. 17 de octubre de 2012. *Diario Oficial* No. 48.587.

Mavin, A., Wilkinson, P., Harwood, A. y Novak, M. (2009). Easy approach to requirements syntax (EARS). En *2009 17th IEEE International Requirements Engineering Conference* (pp. 317–322). IEEE. https://doi.org/10.1109/RE.2009.9

North, D. (2006). Introducing BDD. *Better Software*.

Schwaber, K. y Sutherland, J. (2020). *La guía Scrum: la guía definitiva de Scrum: las reglas del juego*. Scrum.org. https://scrumguides.org
:::
