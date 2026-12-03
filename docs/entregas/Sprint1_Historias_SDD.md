::: {custom-style="Cover"}
**PaqTrack: Historias SDD, Requisitos EARS y Criterios Given/When/Then del Sprint 1**

José Francisco Martínez Aguilar

Universitaria Tecnológica de Santander

Desarrollo de Aplicaciones Empresariales

Docente: Julián Barney Jaimes Rincón

19 de noviembre de 2026 (actualizado el 26 de noviembre de 2026)
:::

```{=openxml}
<w:p><w:r><w:br w:type="page"/></w:r></w:p>
```

# Introducción

Este documento desarrolla las 8 historias de usuario del Sprint 1 de PaqTrack (HU-01 a HU-08) en formato SDD: cada historia trae sus reglas de negocio, sus requisitos en notación EARS y sus criterios de aceptación en Given/When/Then. Corresponde a la Fase 3 del ciclo SDD (requisitos y criterios), que se revisa en la Puerta 1 con el Product Owner.

PaqTrack es un prototipo web para la trazabilidad de envíos y paquetes de una empresa de mensajería. Su objetivo de producto (Product Goal) es: «Que ningún paquete pierda su trazabilidad: todo paquete queda registrado, ubicado, movido solo por quien su rol autoriza y entregado con su historial completo.» Esta versión reemplaza la del tema anterior (ForenTrack, evidencias forenses): conserva la misma numeración de historias y la misma estructura, con el dominio de órdenes de envío y paquetes.

Cada requisito usa «deberá» y se puede probar; cada criterio es binario (cumple o no cumple) y cubre el camino feliz, los valores límite y los errores.

**Tecnología.** Tras la revisión del Sprint 2, PaqTrack se implementa con Java 21, Spring Boot, Spring Data JPA y PostgreSQL. Las páginas se generan con Thymeleaf y los controladores web usan directamente los repositorios JPA, sin capa de servicios ni API REST. Las decisiones están registradas como ADR-01 a ADR-05 en el documento del Sprint 2, que también incluye la página de aterrizaje (CR-002) y el consumo de la API externa API Colombia para las ciudades del destinatario (CR-003).

## Convención de Identificadores

| Prefijo | Qué identifica | Ejemplo |
| --- | --- | --- |
| HU-## | Historia de usuario | HU-02 |
| BR-PT-## | Regla de negocio | BR-PT-04 |
| REQ-PT-### | Requisito funcional EARS | REQ-PT-006 |
| NFR-PT-### | Requisito no funcional | NFR-PT-001 |
| AC-###.# | Criterio de aceptación del requisito ### | AC-006.2 |

## Patrones EARS Usados

| Patrón | Plantilla | Ejemplo en este documento |
| --- | --- | --- |
| Ubicuo | El sistema deberá \<respuesta\>. | REQ-PT-014, REQ-PT-027 |
| Evento | Cuando \<evento\>, el sistema deberá \<respuesta\>. | REQ-PT-001, REQ-PT-016 |
| Estado | Mientras \<estado\>, el sistema deberá \<respuesta\>. | REQ-PT-022 |
| Opcional | Donde \<característica\>, el sistema deberá \<respuesta\>. | REQ-PT-026, REQ-PT-029 |
| No deseado | Si \<condición no deseada\>, entonces el sistema deberá \<respuesta\>. | REQ-PT-002, REQ-PT-009 |

Todos los datos de los ejemplos son ficticios, conforme a la Ley 1581 de 2012.

## Roles del Sistema

| Rol | Qué puede hacer |
| --- | --- |
| Administrador | Gestiona usuarios y roles; también crea órdenes y registra paquetes |
| Asesor de servicio | Crea órdenes y registra paquetes en órdenes no cerradas |
| Jefe de operaciones | Crea órdenes, cambia su estado (Sprint 2) y consulta todo |
| Recepcionista | Registra paquetes en órdenes no cerradas |
| Operador de bodega | Consulta; registra bodegas y movimientos de bodega (Sprint 2) |
| Coordinador de rutas | Consulta; asigna paquetes a mensajeros (Sprint 3) |
| Mensajero | Consulta; registra la entrega de paquetes EN_RUTA (Sprint 2) |
| Auditor | Solo consulta; consulta y filtra la auditoría (Sprint 3) |
| Consultor | Solo un resumen sin datos personales (Sprint 3) |

# Supuestos y Aclaraciones Pendientes

El plan de trabajo no fija todos los valores que piden los requisitos. Los que siguen se tomaron como supuestos para que cada criterio sea verificable; el PO debe confirmarlos o corregirlos en la Puerta 1.

| ID | Supuesto o duda | Valor asumido | Afecta |
| --- | --- | --- | --- |
| SUP-01 | Bloqueo por intentos fallidos de inicio de sesión | 5 intentos seguidos bloquean la cuenta 15 minutos | REQ-PT-004 |
| SUP-02 | Vencimiento de la sesión por inactividad | 30 minutos | REQ-PT-005 |
| SUP-03 | Duración del bloqueo tras 5 solicitudes de recuperación en una hora (la presentación de clase indica que aún debe aclararse) | 60 minutos | REQ-PT-008 |
| SUP-04 | Política de contraseñas | Mínimo 8 caracteres, con mayúscula, minúscula, número y símbolo | REQ-PT-009 |
| SUP-05 | Formato del código de orden | ORD-AAAA-NNNN, consecutivo por año | REQ-PT-016 |
| SUP-06 | Formato del código de paquete | {código de la orden}-PQ-NNN, consecutivo por orden | REQ-PT-021 |
| SUP-07 | Qué es una «orden abierta» para registrar paquetes | Toda orden que no esté CERRADA (ABIERTA o EN_PROCESO) | REQ-PT-021, REQ-PT-022 |
| SUP-08 | Ubicación inicial de un paquete nuevo | Mostrador | REQ-PT-021 |
| SUP-24 | Longitudes y formatos de la orden | Nombres de 3 a 100 caracteres; teléfono de 7 a 10 dígitos; dirección de 5 a 150; ciudad de 3 a 60; observaciones opcionales hasta 500 | REQ-PT-017 |
| SUP-25 | Datos del paquete | Descripción de 5 a 300 caracteres; peso de 0,1 a 50 kg con máximo 2 decimales; valor declarado de 0 a 100.000.000 COP | REQ-PT-023 |

*Nota.* SUP-09 a SUP-23 pertenecen al Sprint 2; SUP-24 y SUP-25 se agregaron al adaptar este documento a PaqTrack.

**[NECESITA ACLARACIÓN]**

- **ACL-01.** HU-05 dice que crean órdenes el Asesor de servicio o el Jefe de operaciones, pero la tabla de roles dice que el Administrador también puede. Se asumió la tabla de roles (los tres pueden).
- **ACL-02.** HU-06 y HU-08 dicen «cualquier rol», pero el Consultor solo debe ver un resumen sin datos personales. Se asumió que el Consultor no consulta órdenes ni fichas de paquetes; verá solo su resumen en el Sprint 3.
- **ACL-03.** ¿La cuenta nueva recibe un enlace para definir la contraseña o una contraseña temporal? Se asumió el enlace, con las mismas reglas de HU-02.

# Historias del Sprint 1

## HU-01 · Iniciar y Cerrar Sesión

**Historia.** Como usuario de cualquiera de los 9 roles, quiero iniciar y cerrar sesión con mi correo y contraseña, para acceder solo a las funciones de mi rol y proteger la información de los envíos.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Reglas de negocio**

- BR-PT-01. Solo las cuentas en estado ACTIVA pueden iniciar sesión.
- BR-PT-02. El mensaje de error no revela si el correo existe; 5 intentos fallidos seguidos bloquean la cuenta 15 minutos (SUP-01).
- BR-PT-03. La sesión vence tras 30 minutos sin actividad (SUP-02).

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-001 | Evento | Cuando un usuario con cuenta activa ingresa su correo y su contraseña correctos, el sistema deberá iniciar la sesión y mostrar el menú de su rol. |
| REQ-PT-002 | No deseado | Si el correo o la contraseña son incorrectos, entonces el sistema deberá rechazar el acceso con el mensaje «Correo o contraseña incorrectos», sin indicar cuál de los dos falló. |
| REQ-PT-003 | No deseado | Si la cuenta está INACTIVA, entonces el sistema deberá rechazar el acceso aunque las credenciales sean correctas. |
| REQ-PT-004 | No deseado | Si una cuenta acumula 5 intentos fallidos seguidos, entonces el sistema deberá bloquear su inicio de sesión durante 15 minutos. |
| REQ-PT-005 | Evento | Cuando el usuario cierra sesión o completa 30 minutos sin actividad, el sistema deberá invalidar la sesión y llevarlo a la pantalla de inicio de sesión. |

**Criterios de aceptación**

```gherkin
Scenario: AC-001.1 Inicio de sesión exitoso
  Given un Operador de bodega con cuenta ACTIVA y correo bodega1@paqtrack.test
  When ingresa su correo y su contraseña correctos
  Then el sistema inicia la sesión
  And muestra el menú del rol Operador de bodega

Scenario: AC-002.1 Contraseña incorrecta
  Given un usuario con cuenta ACTIVA
  When ingresa su correo y una contraseña equivocada
  Then el sistema rechaza el acceso con el mensaje "Correo o contraseña incorrectos"

Scenario: AC-002.2 Correo no registrado
  Given que el correo nadie@paqtrack.test no existe
  When alguien intenta iniciar sesión con ese correo
  Then el sistema muestra el mismo mensaje "Correo o contraseña incorrectos"

Scenario: AC-003.1 Cuenta inactiva
  Given un Mensajero cuya cuenta fue desactivada
  When ingresa sus credenciales correctas
  Then el sistema rechaza el acceso
  And no crea ninguna sesión

Scenario Outline: AC-004.1 Bloqueo por intentos fallidos
  Given una cuenta ACTIVA con <fallidos> intentos fallidos seguidos
  When el usuario ingresa la contraseña correcta
  Then el resultado es <resultado>

  Examples:
    | fallidos | resultado                   |
    | 4        | sesión iniciada             |
    | 5        | acceso bloqueado 15 minutos |

Scenario: AC-005.1 Cierre por inactividad
  Given un usuario con sesión iniciada
  When pasan 30 minutos sin actividad y luego intenta abrir una orden
  Then el sistema lo lleva a la pantalla de inicio de sesión
```

## HU-02 · Recuperar la Contraseña

**Historia.** Como usuario de cualquier rol, quiero recuperar mi contraseña con mi correo, para volver a entrar sin depender del Administrador.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Reglas de negocio**

- BR-PT-04. El enlace de recuperación es de un solo uso y vence a los 30 minutos.
- BR-PT-05. La respuesta en pantalla es la misma exista o no el correo.
- BR-PT-06. Un correo con más de 5 solicitudes en una hora queda bloqueado 60 minutos (SUP-03).
- BR-PT-07. La contraseña nueva cumple la política vigente (SUP-04).

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-006 | Evento | Cuando un usuario solicita recuperar la contraseña con un correo, el sistema deberá mostrar «Si el correo está registrado, recibirás un enlace» y, solo si el correo pertenece a una cuenta activa, enviar un enlace de un solo uso válido por 30 minutos. |
| REQ-PT-007 | No deseado | Si el enlace ya fue usado o tiene 30 minutos o más, entonces el sistema deberá rechazarlo e invitar a solicitar uno nuevo. |
| REQ-PT-008 | No deseado | Si un correo supera 5 solicitudes en 60 minutos, entonces el sistema deberá dejar de enviarle enlaces durante 60 minutos, mostrando la misma respuesta en pantalla. |
| REQ-PT-009 | No deseado | Si la contraseña nueva no cumple la política, entonces el sistema deberá rechazarla e indicar qué condición falta. |

**Criterios de aceptación**

```gherkin
Scenario: AC-006.1 Correo registrado
  Given un Jefe de operaciones con cuenta ACTIVA y correo jefe1@paqtrack.test
  When solicita recuperar su contraseña con ese correo
  Then el sistema muestra "Si el correo está registrado, recibirás un enlace"
  And envía un enlace de un solo uso a jefe1@paqtrack.test

Scenario: AC-006.2 Correo no registrado
  Given que el correo nadie@paqtrack.test no existe
  When alguien solicita recuperar la contraseña con ese correo
  Then el sistema muestra el mismo mensaje
  And no envía ningún correo

Scenario Outline: AC-007.1 Vigencia del enlace
  Given un enlace de recuperación sin usar emitido hace <minutos> minutos
  When el usuario lo abre
  Then el enlace es <resultado>

  Examples:
    | minutos | resultado |
    | 29      | aceptado  |
    | 30      | rechazado |
    | 31      | rechazado |

Scenario: AC-007.2 Enlace usado dos veces
  Given un enlace con el que el usuario ya cambió su contraseña
  When lo abre de nuevo
  Then el sistema lo rechaza e invita a solicitar uno nuevo

Scenario Outline: AC-008.1 Límite de solicitudes por hora
  Given un correo registrado con <previas> solicitudes en los últimos 60 minutos
  When se hace una solicitud más
  Then el sistema <envio> un enlace
  And muestra el mismo mensaje en pantalla

  Examples:
    | previas | envio    |
    | 4       | envía    |
    | 5       | no envía |

Scenario Outline: AC-009.1 Política de contraseñas
  Given un usuario con un enlace de recuperación válido
  When escribe la contraseña nueva <clave>
  Then el sistema la <resultado>

  Examples:
    | clave      | resultado                            |
    | Envio#2026 | acepta                               |
    | envio2026  | rechaza: falta mayúscula y símbolo   |
    | En#1       | rechaza: tiene menos de 8 caracteres |
```

## HU-03 · Gestionar Usuarios y Roles

**Historia.** Como Administrador, quiero crear usuarios asignándoles uno de los 9 roles y desactivar cuentas, para que cada persona solo haga lo que su función exige.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Reglas de negocio**

- BR-PT-08. El correo de cada usuario es único en el sistema.
- BR-PT-09. Cada usuario tiene exactamente un rol de los 9 definidos.
- BR-PT-10. Las cuentas no se borran: se desactivan, para conservar la trazabilidad.
- BR-PT-11. El Administrador no puede desactivar su propia cuenta.

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-010 | Evento | Cuando el Administrador registra un usuario con nombre, correo y uno de los 9 roles, el sistema deberá crear la cuenta en estado ACTIVA y enviar al correo un enlace para definir la contraseña (ACL-03). |
| REQ-PT-011 | No deseado | Si el correo ya pertenece a otra cuenta, entonces el sistema deberá rechazar el registro con el mensaje «El correo ya está registrado». |
| REQ-PT-012 | Evento | Cuando el Administrador desactiva una cuenta, el sistema deberá cambiarla a INACTIVA, cerrar sus sesiones abiertas y conservar todo su historial. |
| REQ-PT-013 | No deseado | Si el Administrador intenta desactivar su propia cuenta, entonces el sistema deberá rechazar la acción. |

**Criterios de aceptación**

```gherkin
Scenario: AC-010.1 Crear un usuario con rol
  Given un Administrador con sesión iniciada
  When registra a "Laura Gómez" con correo mensajero2@paqtrack.test y rol Mensajero
  Then el sistema crea la cuenta en estado ACTIVA con rol Mensajero
  And envía un enlace para definir la contraseña a mensajero2@paqtrack.test

Scenario: AC-010.2 Rol fuera de la lista
  Given un Administrador con sesión iniciada
  When intenta registrar un usuario sin rol o con un rol que no es uno de los 9
  Then el sistema rechaza el registro e indica que el rol es obligatorio

Scenario: AC-011.1 Correo duplicado
  Given que ya existe una cuenta con correo bodega1@paqtrack.test
  When el Administrador registra otro usuario con ese correo
  Then el sistema rechaza el registro con "El correo ya está registrado"

Scenario: AC-012.1 Desactivar una cuenta
  Given un Asesor de servicio con sesión abierta
  When el Administrador desactiva su cuenta
  Then la cuenta queda INACTIVA
  And la sesión del Asesor se cierra
  And las órdenes que registró siguen mostrándolo como creador

Scenario: AC-013.1 Desactivarse a sí mismo
  Given un Administrador con sesión iniciada
  When intenta desactivar su propia cuenta
  Then el sistema rechaza la acción
  And la cuenta sigue ACTIVA
```

## HU-04 · Ver Solo las Opciones de mi Rol

**Historia.** Como usuario de cualquier rol, quiero ver en el menú solo las opciones permitidas para mi rol, para no intentar acciones que no me corresponden.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Reglas de negocio**

- BR-PT-12. Los permisos salen de la tabla de roles de PaqTrack (sección Roles del Sistema).
- BR-PT-13. Ocultar una opción no basta: el servidor también debe negar la acción.

**Menú esperado en el Sprint 1** (opciones de las historias HU-01 a HU-08; ACL-01 y ACL-02)

| Rol | Usuarios | Órdenes (consultar) | Registrar orden | Registrar paquete |
| --- | --- | --- | --- | --- |
| Administrador | Sí | Sí | Sí | Sí |
| Asesor de servicio | No | Sí | Sí | Sí |
| Jefe de operaciones | No | Sí | Sí | No |
| Recepcionista | No | Sí | No | Sí |
| Operador de bodega | No | Sí | No | No |
| Coordinador de rutas | No | Sí | No | No |
| Mensajero | No | Sí | No | No |
| Auditor | No | Sí | No | No |
| Consultor | No | No | No | No |

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-014 | Ubicuo | El sistema deberá mostrar en el menú de cada usuario solo las opciones que la matriz de permisos autoriza para su rol. |
| REQ-PT-015 | No deseado | Si un usuario pide directamente (por URL o por la API) una función que su rol no autoriza, entonces el sistema deberá negar el acceso con el mensaje «Acceso no autorizado», no ejecutar la acción y registrar el intento en la auditoría. |

**Criterios de aceptación**

```gherkin
Scenario Outline: AC-014.1 Menú según el rol
  Given un usuario con rol <rol> y sesión iniciada
  When abre el menú principal
  Then ve exactamente las opciones <opciones>

  Examples:
    | rol                 | opciones                                                  |
    | Administrador       | Usuarios, Órdenes, Registrar orden, Registrar paquete     |
    | Jefe de operaciones | Órdenes, Registrar orden                                  |
    | Recepcionista       | Órdenes, Registrar paquete                                |
    | Mensajero           | Órdenes                                                   |

Scenario: AC-015.1 Acceso directo no autorizado
  Given un Mensajero con sesión iniciada
  When escribe en el navegador la dirección del formulario "Registrar orden"
  Then el sistema muestra "Acceso no autorizado"
  And no se crea ninguna orden
  And la auditoría registra el intento con el usuario y la fecha-hora
```

*Nota.* En el Sprint 2 el menú suma las opciones Bodegas y Rastrear paquete (ver HU-10 y HU-13).

## HU-05 · Registrar una Orden de Envío

**Historia.** Como Asesor de servicio o Jefe de operaciones, quiero registrar una orden de envío con los datos del remitente y del destinatario, para que todos sus paquetes queden asociados a ella desde el inicio.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Reglas de negocio**

- BR-PT-14. Son obligatorios el nombre y el teléfono del remitente, y el nombre, la dirección, la ciudad y el teléfono del destinatario; las observaciones son opcionales (SUP-24).
- BR-PT-15. El sistema genera el código con formato ORD-AAAA-NNNN, consecutivo por año (SUP-05); el usuario no lo escribe.
- BR-PT-16. Toda orden nace en estado ABIERTA y guarda quién la creó y cuándo.

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-016 | Evento | Cuando un Asesor de servicio, un Jefe de operaciones o el Administrador registra una orden con datos válidos, el sistema deberá crearla en estado ABIERTA, asignarle el siguiente código ORD-AAAA-NNNN y guardar el usuario creador y la fecha-hora. |
| REQ-PT-017 | No deseado | Si falta un dato obligatorio o no cumple la longitud o el formato permitido (SUP-24), entonces el sistema deberá rechazar el registro e indicar el campo con error. |

**Criterios de aceptación**

```gherkin
Scenario: AC-016.1 Registro exitoso
  Given un Asesor de servicio con sesión iniciada
  And la última orden de 2026 es ORD-2026-0007
  When registra una orden de "Pedro Páez" para "Marta Rincón" en Cúcuta con datos válidos
  Then el sistema crea la orden ORD-2026-0008 en estado ABIERTA
  And la orden muestra al Asesor como creador con la fecha-hora del registro

Scenario Outline: AC-017.1 Teléfono del destinatario
  Given un Jefe de operaciones con sesión iniciada
  When registra una orden con el teléfono del destinatario <telefono> y los demás datos válidos
  Then el sistema <resultado> el registro

  Examples:
    | telefono    | resultado |
    | 123456      | rechaza   |
    | 1234567     | acepta    |
    | 3109876543  | acepta    |
    | 31098765432 | rechaza   |
    | 310-987-654 | rechaza   |

Scenario: AC-017.2 Dirección vacía
  Given un Asesor de servicio con sesión iniciada
  When registra una orden sin la dirección del destinatario
  Then el sistema rechaza el registro e indica que la dirección es obligatoria
  And no se consume ningún código de orden
```

## HU-06 · Buscar Órdenes

**Historia.** Como usuario autorizado, quiero buscar órdenes por código o por estado, para encontrar en menos de un minuto la orden en la que tengo que trabajar.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Reglas de negocio**

- BR-PT-17. Los estados válidos son ABIERTA, EN_PROCESO y CERRADA.
- BR-PT-18. La búsqueda por código no distingue mayúsculas de minúsculas.
- BR-PT-19. El Consultor no usa esta búsqueda (ACL-02).

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-018 | Evento | Cuando un usuario autorizado busca un código de orden, el sistema deberá mostrar la orden cuyo código coincide exactamente. |
| REQ-PT-019 | Evento | Cuando un usuario autorizado filtra por estado, el sistema deberá mostrar solo las órdenes en ese estado, de la más reciente a la más antigua. |
| REQ-PT-020 | No deseado | Si la búsqueda no encuentra órdenes, entonces el sistema deberá mostrar «No se encontraron órdenes» sin generar un error. |

**Criterios de aceptación**

```gherkin
Scenario: AC-018.1 Buscar por código
  Given que existe la orden ORD-2026-0003
  When un Auditor busca "ord-2026-0003"
  Then el sistema muestra únicamente la orden ORD-2026-0003

Scenario: AC-019.1 Filtrar por estado
  Given 3 órdenes ABIERTA y 2 órdenes CERRADA
  When un Recepcionista filtra por estado ABIERTA
  Then el sistema muestra las 3 órdenes ABIERTA
  And no muestra ninguna orden CERRADA
  And la orden registrada más recientemente aparece primero

Scenario: AC-020.1 Sin resultados
  Given que no existe la orden ORD-2026-9999
  When un Mensajero busca "ORD-2026-9999"
  Then el sistema muestra "No se encontraron órdenes"
```

## HU-07 · Registrar un Paquete

**Historia.** Como Recepcionista, Asesor de servicio o Administrador, quiero registrar un paquete en una orden abierta con un código único generado, para que su trazabilidad empiece desde el momento en que llega al mostrador.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Reglas de negocio**

- BR-PT-20. Solo se registran paquetes en órdenes que no estén CERRADAS (SUP-07).
- BR-PT-21. El código lo genera el sistema con formato {código de la orden}-PQ-NNN, consecutivo por orden (SUP-06).
- BR-PT-22. Son obligatorios: tipo (SOBRE, CAJA o FRÁGIL), descripción del contenido, peso en kg (0,1 a 50), valor declarado en COP y fecha-hora de recepción en mostrador (SUP-25).
- BR-PT-23. Todo paquete nuevo queda en estado REGISTRADO y en la ubicación Mostrador (SUP-08).

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-021 | Evento | Cuando un rol autorizado registra un paquete con datos válidos en una orden no cerrada, el sistema deberá crearlo con el siguiente código {código de la orden}-PQ-NNN, en estado REGISTRADO y en la ubicación Mostrador. |
| REQ-PT-022 | Estado | Mientras una orden esté CERRADA, el sistema deberá impedir que se registren paquetes en ella. |
| REQ-PT-023 | No deseado | Si el peso está fuera del rango de 0,1 a 50 kg o la fecha-hora de recepción es posterior al momento del registro, entonces el sistema deberá rechazar el paquete e indicar el campo con error. |

**Criterios de aceptación**

```gherkin
Scenario: AC-021.1 Registro exitoso
  Given la orden ORD-2026-0008 en estado ABIERTA y sin paquetes
  When un Recepcionista registra un paquete CAJA "Libros de texto" de 3,2 kg
  Then el sistema crea el paquete ORD-2026-0008-PQ-001
  And su estado es REGISTRADO y su ubicación es Mostrador

Scenario: AC-021.2 Consecutivo por orden
  Given que la orden ORD-2026-0008 ya tiene el paquete ORD-2026-0008-PQ-001
  When un Asesor de servicio registra otro paquete en esa orden
  Then el sistema le asigna el código ORD-2026-0008-PQ-002

Scenario Outline: AC-022.1 Estado de la orden
  Given una orden en estado <estado>
  When un Recepcionista intenta registrar un paquete válido
  Then el sistema <resultado> el registro

  Examples:
    | estado     | resultado |
    | ABIERTA    | acepta    |
    | EN_PROCESO | acepta    |
    | CERRADA    | rechaza   |

Scenario Outline: AC-023.1 Peso del paquete
  Given una orden ABIERTA
  When un Recepcionista registra un paquete de <peso> kg
  Then el sistema <resultado> el registro

  Examples:
    | peso  | resultado |
    | 0,09  | rechaza   |
    | 0,1   | acepta    |
    | 50    | acepta    |
    | 50,01 | rechaza   |

Scenario: AC-023.2 Fecha de recepción futura
  Given una orden ABIERTA
  When un Recepcionista registra un paquete con fecha de recepción de mañana
  Then el sistema rechaza el paquete e indica que la fecha no puede ser futura
```

## HU-08 · Consultar los Paquetes de una Orden

**Historia.** Como usuario autorizado, quiero consultar los paquetes de una orden y la ficha de cada uno con su estado y ubicación actual, para saber en todo momento qué hay y dónde está.

Prioridad: Must · Hace: José Francisco · Valida: Julián Barney Jaimes Rincón (PO)

**Reglas de negocio**

- BR-PT-24. La consulta es de solo lectura: desde la ficha no se edita ningún dato del paquete.
- BR-PT-25. El Consultor no ve fichas de paquetes (ACL-02).

**Requisitos EARS**

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-024 | Evento | Cuando un usuario autorizado abre una orden, el sistema deberá listar sus paquetes con código, tipo, estado y ubicación actual. |
| REQ-PT-025 | Evento | Cuando un usuario autorizado abre la ficha de un paquete, el sistema deberá mostrar código, orden, tipo, contenido, peso, valor declarado, fecha-hora de recepción, quién lo registró, estado y ubicación actual. |
| REQ-PT-026 | Opcional | Donde el paquete aún no tenga prueba de entrega registrada, el sistema deberá mostrar en la ficha el campo Prueba de entrega con el valor «Pendiente» hasta que se registre (Sprint 3). |

**Criterios de aceptación**

```gherkin
Scenario: AC-024.1 Listar paquetes
  Given la orden ORD-2026-0008 con 2 paquetes registrados
  When un Operador de bodega abre la orden
  Then el sistema lista los 2 paquetes con código, tipo, estado y ubicación actual

Scenario: AC-024.2 Orden sin paquetes
  Given la orden ORD-2026-0009 sin paquetes
  When un Jefe de operaciones abre la orden
  Then el sistema muestra "Esta orden no tiene paquetes registrados"

Scenario: AC-025.1 Ficha completa
  Given el paquete ORD-2026-0008-PQ-001
  When un Auditor abre su ficha
  Then ve código, orden, tipo, contenido, peso, valor declarado, fecha-hora de recepción, quién lo registró, estado y ubicación
  And la ficha no ofrece ninguna opción para editar esos datos

Scenario Outline: AC-026.1 Campo de prueba de entrega
  Given un paquete en estado <estado> sin prueba de entrega registrada
  When un Coordinador de rutas abre su ficha
  Then el campo Prueba de entrega <campo>

  Examples:
    | estado     | campo                          |
    | REGISTRADO | aparece con el valor Pendiente |
    | ENTREGADO  | aparece con el valor Pendiente |
```

## Requisitos Transversales

Aplican a todas las historias del Sprint 1 y se revisan en la Definition of Done.

| ID | Patrón | Requisito |
| --- | --- | --- |
| REQ-PT-027 | Ubicuo | El sistema deberá registrar en la auditoría el usuario, el rol, la acción, el objeto afectado, el resultado (éxito o rechazo) y la fecha-hora UTC de cada inicio de sesión, cambio de cuenta y registro de orden o paquete. |
| REQ-PT-028 | Ubicuo | El sistema deberá impedir que se edite o borre un registro de auditoría. |
| REQ-PT-029 | Opcional | Donde el sistema se ejecute en el entorno de pruebas, el sistema deberá mostrar en todas las pantallas la franja «Entorno de pruebas: datos ficticios». |
| NFR-PT-001 | Ubicuo | El sistema deberá guardar las contraseñas solo como hash con sal, nunca en texto plano ni en los registros (logs). |
| NFR-PT-002 | Ubicuo | El sistema deberá cargar el listado de órdenes y la ficha de un paquete en menos de 2 segundos, medido con las herramientas de red del navegador con 50 órdenes registradas. |

```gherkin
Scenario: AC-027.1 Auditoría de un registro
  Given un Asesor de servicio con sesión iniciada
  When registra la orden ORD-2026-0010
  Then la auditoría tiene un registro con el Asesor, su rol, la acción "Registrar orden", ORD-2026-0010, el resultado éxito y la fecha-hora UTC

Scenario: AC-028.1 Auditoría inalterable
  Given un registro de auditoría existente
  When cualquier usuario, incluido el Administrador, intenta editarlo o borrarlo
  Then el sistema rechaza la acción y el registro no cambia

Scenario: AC-NFR-001.1 Contraseña protegida
  Given un usuario creado con la contraseña Envio#2026
  When se revisa la base de datos PostgreSQL y los logs de la aplicación
  Then el texto Envio#2026 no aparece en ninguno de los dos

Scenario: AC-NFR-002.1 Tiempo de respuesta
  Given 50 órdenes registradas en el entorno de pruebas
  When un Jefe de operaciones abre el listado de órdenes
  Then la pestaña Red del navegador muestra que la página cargó en menos de 2 segundos
```

*Nota.* Los datos de prueba se crean al arrancar con la contraseña Envio#2026, que solo aparece en el mensaje de arranque del entorno de pruebas; en la base de datos se guarda únicamente su hash BCrypt.

# Matriz de Trazabilidad del Sprint 1

Las 8 historias quedan cubiertas por 29 requisitos EARS, 2 no funcionales y 38 escenarios. La columna Prueba indica la prueba automatizada o la verificación manual de cada historia.

| HU | Requisitos | Criterios de aceptación | Prueba |
| --- | --- | --- | --- |
| HU-01 | REQ-PT-001 a REQ-PT-005 | AC-001.1, AC-002.1, AC-002.2, AC-003.1, AC-004.1, AC-005.1 | Manual en la demo (inicio de sesión, bloqueo) |
| HU-02 | REQ-PT-006 a REQ-PT-009 | AC-006.1, AC-006.2, AC-007.1, AC-007.2, AC-008.1, AC-009.1 | `PoliticaContrasenaTest` (AC-009.1); manual (enlace en consola) |
| HU-03 | REQ-PT-010 a REQ-PT-013 | AC-010.1, AC-010.2, AC-011.1, AC-012.1, AC-013.1 | Manual en la demo |
| HU-04 | REQ-PT-014, REQ-PT-015 | AC-014.1, AC-015.1 | `SeguridadWebTest`; manual (menú por rol) |
| HU-05 | REQ-PT-016, REQ-PT-017 | AC-016.1, AC-017.1, AC-017.2 | Manual en la demo |
| HU-06 | REQ-PT-018 a REQ-PT-020 | AC-018.1, AC-019.1, AC-020.1 | Manual en la demo |
| HU-07 | REQ-PT-021 a REQ-PT-023 | AC-021.1, AC-021.2, AC-022.1, AC-023.1, AC-023.2 | `ReglasOrdenTest.ac033_1` (orden cerrada); manual |
| HU-08 | REQ-PT-024 a REQ-PT-026 | AC-024.1, AC-024.2, AC-025.1, AC-026.1 | Manual en la demo |
| Transversal | REQ-PT-027 a REQ-PT-029, NFR-PT-001, NFR-PT-002 | AC-027.1, AC-028.1, AC-NFR-001.1, AC-NFR-002.1 | Manual (colección `auditoria`, franja de pruebas) |

# Referencias

::: {custom-style="Bibliography"}
ISO/IEC/IEEE. (2018). *Systems and software engineering — Life cycle processes — Requirements engineering* (ISO/IEC/IEEE 29148:2018).

Ley 1581 de 2012. Por la cual se dictan disposiciones generales para la protección de datos personales. 17 de octubre de 2012. *Diario Oficial* No. 48.587.

Mavin, A., Wilkinson, P., Harwood, A. y Novak, M. (2009). Easy approach to requirements syntax (EARS). En *2009 17th IEEE International Requirements Engineering Conference* (pp. 317–322). IEEE. https://doi.org/10.1109/RE.2009.9

North, D. (2006). Introducing BDD. *Better Software*.

Schwaber, K. y Sutherland, J. (2020). *La guía Scrum: la guía definitiva de Scrum: las reglas del juego*. Scrum.org. https://scrumguides.org
:::
