# App-Bocadillos-IES-Valle-del-Jerte
App Bocadillos Cafetería IES Valle del Jerte

Aplicación Android para la cafetería del **IES Valle del Jerte**. Esta primera fase incluye el sistema de **autenticación y gestión de usuarios** sobre el que se construirá la gestión de pedidos de bocadillos.

> **Estado:** Fase 1 (registro, inicio de sesión, perfil y panel de administración).

## Funcionalidades

- **Registro** de cuenta con nombre, correo y contraseña (con repetición y validación).
- **Inicio de sesión** con correo y contraseña. La sesión se mantiene al cerrar y abrir la app.
- **Inicio**: pantalla de bienvenida con el nombre y el rol del usuario.
- **Perfil**: cambiar el nombre y cambiar la contraseña (pide la contraseña actual).
- **Administración** (solo rol `admin`): listado de usuarios registrados y eliminación de cuentas, con diálogo de confirmación. Un administrador no puede eliminarse a sí mismo.
- Mensajes de error claros: correo duplicado, contraseña débil, credenciales incorrectas, sin conexión, etc.
- Si un administrador elimina a un usuario, esa cuenta deja de poder acceder.

## Tecnologías

| Área | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| Interfaz | Jetpack Compose + Material 3 |
| Navegación | Navigation Compose (rutas con `kotlinx.serialization`) |
| Arquitectura | MVVM (`AuthViewModel` + `UsuarioRepository`) |
| Autenticación | Firebase Authentication (email y contraseña) |
| Base de datos | Cloud Firestore |
| Build | Gradle (Kotlin DSL) y catálogo de versiones `libs.versions.toml` |

Requisitos del proyecto: `minSdk 23`, `compileSdk / targetSdk 37`, Java 11.

## Estructura del proyecto

```
AppBocadillosIesValledelJerte/
└── app/src/main/java/com/example/appfase1/
    ├── MainActivity.kt          # Punto de entrada, barra superior e inferior
    ├── data/
    │   ├── Usuario.kt           # Modelo de usuario y roles
    │   └── UsuarioRepository.kt # Acceso a Firebase Auth y Firestore
    ├── viewmodel/
    │   ├── AuthViewModel.kt     # Estado y lógica de sesión, perfil y administración
    │   └── Validaciones.kt      # Validación de nombre, correo y contraseña
    └── ui/
        ├── navigation/          # Rutas y grafo de navegación
        ├── screens/             # Login, Registro, Inicio, Perfil, Admin, SinPermisos
        └── theme/               # Colores, tipografía y tema
```

## Modelo de datos

Colección **`usuarios`** en Firestore. El id del documento es el `uid` de Firebase Authentication.

| Campo | Tipo | Descripción |
|---|---|---|
| `uid` | string | Identificador del usuario |
| `nombre` | string | Nombre mostrado en la app |
| `email` | string | Correo electrónico |
| `rol` | string | `usuario` (por defecto) o `admin` |

Las contraseñas **no** se guardan en Firestore: las gestiona y cifra Firebase Authentication.

## Puesta en marcha

1. **Clona el repositorio** y abre la carpeta `AppBocadillosIesValledelJerte` con Android Studio.
2. **Configura Firebase** (si usas tu propio proyecto): **Firebase: <https://console.firebase.google.com/project/app-bocadillos-iesvjp/overview>**
   - Crea un proyecto en la [consola de Firebase](https://console.firebase.google.com/).
   - Añade una app Android con el paquete `com.example.appfase1`.
   - Descarga `google-services.json` y colócalo en `app/`.
   - Activa **Authentication → Sign-in method → Correo electrónico/contraseña**.
   - Crea la base de datos en **Firestore Database**.
   - Añade las huellas **SHA-1 y SHA-256** de debug en *Project settings* (`./gradlew signingReport`).
3. **Sincroniza Gradle** y ejecuta la app en un emulador o dispositivo con Google Play Services.

## Crear un administrador

Por seguridad, nadie puede hacerse administrador desde la app: todo registro se crea con rol `usuario`. Para asignar el rol:

1. Regístrate normalmente en la app.
2. En **Firebase Console → Firestore Database → colección `usuarios`**, abre tu documento.
3. Cambia el campo `rol` de `usuario` a `admin`.
4. Cierra sesión en la app y vuelve a entrar.

## Reglas de seguridad de Firestore

La app comprueba el rol en el cliente, pero la seguridad real debe aplicarla Firestore. Las reglas deben garantizar, como mínimo, que:

- Cada usuario solo pueda **leer y crear su propio documento**, y siempre con `rol == 'usuario'`.
- Un usuario solo pueda modificar el campo **`nombre`** (nunca `rol`).
- Solo un **administrador** pueda leer todos los usuarios y eliminarlos (y nunca a sí mismo).

## Problemas frecuentes

| Problema | Solución |
|---|---|
| `Could not find ...firebase-auth-ktx` | Los módulos `-ktx` ya no existen. Usa `firebase-auth` y `firebase-firestore` con el BoM de Firebase. |
| La app se cierra al abrir con `trying to draw too large bitmap` | La imagen `logo` es demasiado grande. Reduce su tamaño (por ejemplo 512×512) o conviértela a WebP/vector. |
| `PERMISSION_DENIED` en Firestore | Revisa las reglas y que el documento solo tenga los campos `uid`, `nombre`, `email @educarex` y `rol`. |
| Mensaje de reCAPTCHA | Añade las huellas SHA-1/SHA-256 y vuelve a descargar `google-services.json`. |

## Licencia

Distribuido bajo la licencia **Apache 2.0**. Consulta el archivo [LICENSE](LICENSE).  
