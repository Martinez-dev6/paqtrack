# Guía para publicar PaqTrack en línea (Render)

El plan del curso indica para el Sprint 3: «Verificar seguridad, desplegar en Render y tomar la decisión de publicación». El proyecto ya trae todo lo necesario:

| Archivo | Para qué sirve |
| --- | --- |
| `Dockerfile` | Compila PaqTrack con Maven y arma una imagen liviana con Java 21. |
| `render.yaml` | Le dice a Render que cree una base **PostgreSQL** y el servicio web, y que los conecte con las variables `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` y `DB_PASSWORD`. |
| `application.properties` | Lee esas variables (y `PORT`, que pone Render). En tu equipo usa los valores por defecto: `localhost:5432/paqtrack`, usuario `postgres`. |

## Paso 1. Subir el proyecto a GitHub

Render publica desde un repositorio de GitHub.

1. Entra a https://github.com con tu cuenta y crea un repositorio nuevo llamado `paqtrack`. Puede ser **privado**, y no marques «Add a README».
2. En una terminal, dentro de la carpeta del proyecto (`D:\Proyecto Jueves\ForenTrack_Sprint1\forentrack`), ejecuta los comandos que GitHub te muestra. Son de esta forma (cambia `TU_USUARIO`):

```powershell
git remote add origin https://github.com/TU_USUARIO/paqtrack.git
```

```powershell
git branch -M main
```

```powershell
git push -u origin main
```

## Paso 2. Crear el servicio en Render

1. Entra a https://render.com y regístrate con **«Sign in with GitHub»**.
2. Haz clic en **New → Blueprint**.
3. Elige el repositorio `paqtrack` y autoriza a Render a leerlo.
4. Render lee `render.yaml` y te muestra dos recursos: la base `paqtrack-db` y el servicio web `paqtrack`. Haz clic en **Apply**.
5. Espera de 5 a 10 minutos mientras compila. Cuando el servicio diga **Live**, Render te da una dirección como `https://paqtrack-xxxx.onrender.com`.

## Paso 3. Ajustar la dirección pública

1. En Render, abre el servicio `paqtrack` → **Environment**.
2. Cambia `URL_BASE` por tu dirección real (por ejemplo `https://paqtrack-xxxx.onrender.com`) y guarda. Render reinicia el servicio.
   Esa dirección se usa en los enlaces de recuperación de contraseña.

## Paso 4. Probar

1. Abre tu dirección: verás la **página de aterrizaje**.
2. Pulsa **Iniciar sesión** y entra con `admin@paqtrack.test` y la contraseña `Envio#2026`. Los 9 usuarios de prueba se crean solos la primera vez.
3. Recorre la demo igual que en tu equipo.

## Lo que debes saber del plan gratuito

- El servicio **se duerme tras unos 15 minutos sin visitas**. La primera visita después tarda cerca de un minuto en despertar; ábrelo antes de presentar.
- La base PostgreSQL gratuita de Render tiene **vencimiento** (en las condiciones actuales, unos 30 días). Revisa el aviso en el panel de Render; para la entrega es suficiente.
- Los datos son ficticios y la franja «Entorno de pruebas: datos ficticios» se ve en todas las páginas (Ley 1581 de 2012).

## Si algo falla

- En Render, abre el servicio → **Logs**. Si ves `Connection refused` o `password authentication failed`, revisa que las variables `DB_*` vengan de la base `paqtrack-db` (en el Paso 2 se configuran solas).
- Si la compilación falla en `mvn package`, ejecuta en tu equipo **Run As → Maven install** en STS para ver el error.
