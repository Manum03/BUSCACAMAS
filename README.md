# BuscaCamas

App Android (Kotlin + Jetpack Compose) para **buscar, reservar y listar moteles**, al estilo de las apps de hoteles.
Primera entrega: diseño de vistas, navegación y conceptos de UI/UX (Taller 3).

## Configurar Firebase (una sola vez por equipo)

La app usa **Firebase Authentication** (correo y contraseña). Sin el archivo `app/google-services.json`
el proyecto **no compila** (error *"File google-services.json is missing"*). Pasos:

1. Entrar a <https://console.firebase.google.com> → **Crear un proyecto** (por ejemplo `BuscaCamas`).
   Google Analytics se puede desactivar.
2. En el proyecto: **Agregar app → Android**.
   - Nombre del paquete: **`com.buscacamas.app`** (tiene que ser exactamente este).
   - El SHA-1 no hace falta para correo y contraseña.
3. Descargar **`google-services.json`** y copiarlo en la carpeta **`app/`** del proyecto
   (queda `BuscaCamas/app/google-services.json`). Los pasos de "Agregar el SDK" de la consola ya están hechos en el código: se pueden saltar.
4. En el menú de la consola: **Authentication → Comenzar → Método de acceso → Correo electrónico/contraseña →
   Habilitar → Guardar**. Si no se activa, la app muestra "El inicio de sesión con correo no está activado…".
5. En Android Studio: **Sync Project with Gradle Files** y **Run ▶**.
   El emulador debe tener una imagen con **Google APIs** o **Google Play** (las de los Pixel la traen).

Los usuarios creados se ven en la consola, en **Authentication → Users**. Todos los integrantes deben usar el
**mismo** `google-services.json` (el mismo proyecto de Firebase).

## Cómo ejecutarla

1. Abrir **Android Studio** → `File > Open…` → seleccionar esta carpeta (`BuscaCamas`).
2. Esperar a que termine el **Gradle Sync** (la primera vez descarga Gradle 8.11.1 y las librerías; necesita internet).
   - Si Android Studio ofrece actualizar el *Android Gradle Plugin*, se puede aceptar o ignorar: el proyecto funciona con la versión configurada (AGP 8.7.3).
   - Si pide un SDK, instalar **Android 15 (API 35)** desde el SDK Manager.
3. Crear o elegir un emulador (`Device Manager`), por ejemplo un **Pixel 7 con API 34 o 35**.
4. Pulsar **Run ▶** (`app`).

> Desde la terminal (Linux): `chmod +x gradlew && ./gradlew installDebug` con un emulador abierto.

> Requisitos: Android Studio Ladybug (2024.2) o más reciente, JDK 17+ (el que trae Android Studio sirve). minSdk 26 (Android 8.0).

## Vistas (10)

| # | Vista | Ruta | Archivo |
|---|-------|------|---------|
| 1 | Bienvenida (confirmación +18) | `bienvenida` | `ui/screens/BienvenidaScreen.kt` |
| 2 | Explorar (inicio, pestaña) | `explorar` | `ui/screens/ExplorarScreen.kt` |
| 3 | Resultados | `resultados` | `ui/screens/ResultadosScreen.kt` |
| 4 | Detalle del motel | `detalle/{motelId}` | `ui/screens/DetalleScreen.kt` |
| 5 | Formulario de reserva | `reserva/{motelId}/{habitacionId}` | `ui/screens/ReservaScreen.kt` |
| 6 | Confirmación / detalle de reserva | `confirmacion/{codigo}/{nueva}` | `ui/screens/ConfirmacionScreen.kt` |
| 7 | Mis reservas (pestaña) | `reservas` | `ui/screens/PestanasScreens.kt` |
| 8 | Favoritos (pestaña) | `favoritos` | `ui/screens/PestanasScreens.kt` |
| 9 | Perfil (pestaña) | `perfil` | `ui/screens/PestanasScreens.kt` |
| 10 | Publicar mi motel | `publicar` | `ui/screens/PublicarScreen.kt` |
| 11 | Iniciar sesión (Firebase) | `login` | `ui/screens/AuthScreens.kt` |
| 12 | Crear cuenta (Firebase) | `registro` | `ui/screens/AuthScreens.kt` |

Flujo principal: **Bienvenida → Iniciar sesión / Crear cuenta → Explorar → Resultados → Detalle → Formulario → Confirmación → Mis reservas**.

## Estructura

```
app/src/main/java/com/buscacamas/app/
├── MainActivity.kt            // punto de entrada, tema y edge-to-edge
├── AppViewModel.kt            // estado compartido (búsqueda, favoritos, reservas, preferencias)
├── auth/AuthViewModel.kt      // Firebase Auth: iniciar sesión, registrarse, recuperar clave, salir
├── data/
│   ├── Modelos.kt             // Motel, Habitacion, Reserva, Duracion, Amenidad, MetodoPago…
│   └── Datos.kt               // 6 moteles de ejemplo + función de búsqueda
├── navigation/Navegacion.kt   // rutas y NavHost (coincide con el diagrama de navegación)
├── ui/theme/Theme.kt          // paleta de colores (con contrastes WCAG documentados)
├── ui/components/Componentes.kt // tarjetas, chips, menú inferior, estados vacíos…
├── ui/screens/…               // las 10 pantallas
└── util/Formato.kt            // formato de precios/fechas en español y selectores nativos
```

La autenticación es real (Firebase). El resto de datos (moteles, reservas, favoritos) todavía vive en memoria:
los moteles son ficticios y las reservas se pierden al cerrar la app. Si ya hay una sesión guardada, la app
entra directo a Explorar; al cerrar sesión se borran los datos de la sesión anterior.

## Entregables del taller (carpeta `docs/`)

- `Taller3_BuscaCamas.pdf` — documento: vistas con mockups, diagrama de navegación, UI/UX y accesibilidad.
- `guion_video.md` — guion sugerido para grabar el video (2–5 min).
- `mockups/` — imágenes de cada pantalla y del diagrama de navegación.
# BUSCACAMAS
