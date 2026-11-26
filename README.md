# Practika UI

Para desarrollo local, inicia MySQL desde XAMPP y ejecuta `..\practika-backend\iniciar-backend.bat`. Cuando indique `Backend listo`, conecta el celular por USB (o inicia el emulador), ejecuta `.\Conectar-USB.bat` e instala la variante **debug**. La app usa `PRACTIKA_API_URL=http://127.0.0.1:8080/` de `gradle.properties`; `adb reverse` conecta ese puerto de Android al API Gateway del computador. El script comprueba que el Gateway exponga la ruta de login antes de crear el reenvío.

Para verificar peticiones autenticadas desde el computador, ejecuta `..\practika-backend\comprobar-conexion.ps1 -Usuario ana.lagos@practika.local`; solicita la contraseña y consulta perfil, cursos, unidades y entregas a través del Gateway.

Practika es una **app educativa** hecha en Android con **Kotlin y Jetpack Compose**. Reúne las actividades prácticas, las pruebas y el material de cada asignatura en un solo lugar, para que los estudiantes practiquen y aprendan a su ritmo, los profesores revisen, califiquen y acompañen, y el equipo UTP prepare el contenido. Es el cliente de Practika y consume el backend via peticiones HTTP a través del API Gateway con autenticación JWT.

## Qué hace

- **Tiempo en el inicio**: temperatura actual y mínima y máxima del día para Antonio Varas 666, Providencia, mediante Open-Meteo. La tarjeta aparece al final del inicio y permite actualizar los datos.

- **Practicar en la app**: actividades y pruebas por unidad, con intentos, avance visible y la revisión del profesor.
- **Subir material de apoyo**: lecturas, imágenes, audio y archivos que acompañan las actividades y pruebas.
- **Acompañar al estudiante**: el profesor elige qué trabajar con su sección, ve participantes, califica respuestas y autoriza nuevos intentos.
- **Preparar contenido**: UTP crea unidades, objetivos, actividades y pruebas.
- **Gestionar cuentas y secciones**: el administrador crea y edita usuarios, roles, sección y estado de actividad.
- **Entrar fácil**: correo o RUN con una sesión cifrada.


## Autenticación y sesión

El login devuelve un token JWT. La app lo guarda cifrado con AES-GCM y una llave de Android Keystore en DataStore, y un interceptor lo añade como `Authorization: Bearer` a las llamadas al gateway, salvo el login. Si el gateway responde 401, la sesión se borra y la app vuelve al login con el aviso de que la sesión terminó.

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuario
    participant App as App Compose
    participant Store as DataStore + Keystore
    participant GW as API Gateway
    participant Auth as ms-auth

    U->>App: Correo o RUN + contraseña
    App->>GW: POST /api/v1/auth/login
    GW->>Auth: Valida credenciales
    Auth-->>GW: Token JWT
    GW-->>App: 200 con token
    App->>Store: Guarda el token cifrado (AES-GCM)
    App->>GW: GET /api/v1/auth/me (Bearer)
    GW-->>App: Usuario con rol
    App-->>U: Home según el rol
```

Al abrir la app se intenta restaurar la sesión antes de mostrar el login. Si el token ya no sirve, la app ofrece reintentar o entrar con otra cuenta en vez de borrar la sesión en silencio.

```mermaid
stateDiagram-v2
    [*] --> Restaurando
    state "Restaurando sesión" as Restaurando
    state "Sin sesión" as SinSesion
    state "Validando token" as Validando
    state "Sesión activa" as Autenticado
    state "Error de conexión" as Reconectar
    state "Ingresando credenciales" as Autenticando

    Restaurando --> SinSesion: sin token
    Restaurando --> Validando: token en DataStore
    Validando --> Autenticado: /auth/me responde 200
    Validando --> SinSesion: token vencido (401)
    Validando --> Reconectar: error de red
    SinSesion --> Autenticando: credenciales
    Autenticando --> Autenticado: login 200
    Autenticando --> SinSesion: 401
    Reconectar --> Validando: Volver a conectar
    Reconectar --> SinSesion: Entrar con otra cuenta
    Autenticado --> SinSesion: Cerrar sesión
```

## Herramientas y dependencias

| Pieza | Versión |
| --- | --- |
| Kotlin | 2.2.10 |
| Android Gradle Plugin | 9.3.3 |
| Gradle | 9.5.0 |
| Jetpack Compose (BOM) | 2026.02.01 |
| Material 3 + iconos extendidos | desde el BOM |
| Retrofit + converter-gson | 3.0.0 |
| OkHttp | vía Retrofit/Media3 |
| Coil (imágenes, GIF, SVG) | 2.7.0 |
| Media3 ExoPlayer + UI + OkHttp | 1.8.0 |
| DataStore Preferences | 1.2.1 |
| ExifInterface | 1.4.1 |
| Lifecycle / ViewModel Compose | 2.11.0 |
| SDK | minSdk 26, target y compile 37 |

Retrofit es el único cliente de la API: Describe los endpoints y un interceptor añade `Authorization: Bearer` salvo en el login y en medios externos. Coil y Media3 usan su propio OkHttp para imágenes y audio/video, pero las llamadas al backend pasan siempre por Retrofit. Las versiones están centralizadas en `gradle/libs.versions.toml`.
