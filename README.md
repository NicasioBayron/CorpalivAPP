# CorpalivApp

Aplicación móvil Android para apoyar la difusión de CORPALIV y Alba Lab, gestionar solicitudes de contacto y registrar aportes de demostración.

## Integrantes

- Bayron Nicasio — `NicasioBayron`
- Eileen Salas — `SAlly-26`

## Funcionalidades

- Información institucional y navegación mediante menú lateral.
- Registro e inicio de sesión con validación de campos y contraseñas almacenadas mediante PBKDF2 con sal individual.
- Perfil con datos del usuario y cambio de fotografía.
- Formulario de contacto y consulta de solicitudes del usuario.
- Registro de aportes de demostración con monto, fecha, región, comuna, aceptación de condiciones y preferencia de seguimiento.
- Captura y confirmación de una fotografía de prueba antes de guardar un aporte.
- Historial de aportes por usuario.
- Búsqueda de comunas con sugerencias y validación de selección.
- Notificaciones locales de prueba y solicitud del permiso de notificaciones en Android 13 o superior.
- Tema claro y oscuro.
- Persistencia local con Room, corrutinas y migraciones.
- Pruebas unitarias y pruebas instrumentadas para validaciones y componentes principales.

## Advertencia:
Todo aporte y verificacion son simulados: la aplicación no procesa pagos ni verifica la identidad de una persona a partir de la fotografía.

## Tecnologías y arquitectura

- Kotlin, Jetpack Compose y Material 3.
- Arquitectura MVVM en las funcionalidades principales.
- Room para persistencia local.
- Retrofit, Gson y OkHttp para comunicación HTTP.
- Android SDK: `compileSdk 37`, `targetSdk 37`, `minSdk 26`.
- Java 11 para la compilación.

## Endpoints utilizados

### Microservicios propios

La aplicación contiene los contratos Retrofit de los siguientes servicios. El host por defecto configurado es `172.20.10.2`; puede cambiarse en tiempo de ejecución desde `RetrofitConfig`.

| Servicio | Puerto | Método | Ruta |
| --- | ---: | --- | --- |
| Usuarios | 8081 | POST | `/usuarios/login` |
| Usuarios | 8081 | POST | `/usuarios/register` |
| Usuarios | 8081 | GET | `/usuarios/{id}` |
| Donaciones | 8082 | POST | `/donaciones` |
| Donaciones | 8082 | GET | `/donaciones/usuario/{usuarioId}` |
| Donaciones | 8082 | GET | `/donaciones` |
| Donaciones | 8082 | PUT | `/donaciones/{id}/estado` |
| Contacto | 8083 | POST | `/contacto` |
| Contacto | 8083 | GET | `/contacto/usuario/{usuarioId}` |
| Contacto | 8083 | GET | `/contacto` |

También está declarado el puerto `9090` para un API Gateway. En el cliente actual, `RetrofitClient` construye los clientes directamente contra los puertos `8081`, `8082` y `8083`; el código del gateway no está incluido en este repositorio.

### Servicio externo

| Servicio | URL base | Método | Ruta | Uso |
| --- | --- | --- | --- | --- |
| Mi Código Postal | `https://micodigopostal.fun/v1/` | GET | `/regions` | Consulta de regiones y comunas de Chile |

## Código fuente

- App móvil: [app/src/main](app/src/main)
- Pruebas unitarias: [app/src/test](app/src/test)
- Pruebas instrumentadas: [app/src/androidTest](app/src/androidTest)
- Interfaces de API: [network/api](app/src/main/java/com/example/corpalivapp/network/api)
- Configuración de Retrofit: [RetrofitConfig.kt](app/src/main/java/com/example/corpalivapp/network/RetrofitConfig.kt)

El código fuente de los microservicios y del API Gateway no se encuentra en este repositorio

## Requisitos

- Android Studio compatible con el Android Gradle Plugin y Gradle declarados en el proyecto.
- JDK 11.
- Android SDK API 37.
- Dispositivo o emulador con Android 8.0 (API 26) o superior.
- Aplicación de cámara disponible para probar la captura de la fotografía.
- Conexión a Internet para descargar dependencias y consultar el servicio externo de regiones.

## Ejecución

1. Clonar el repositorio y abrir su carpeta raíz en Android Studio.
2. Esperar la sincronización de Gradle e instalar los SDK solicitados.
3. Configurar `local.properties` con la ruta del SDK local; este archivo no debe copiarse entre equipos.
4. Conectar un dispositivo con depuración USB o iniciar un emulador con API 26 o superior.
5. Seleccionar el módulo `app` y pulsar **Run**.
6. Crear una cuenta de prueba desde **Iniciar sesión → Regístrate**. No hay credenciales iniciales.

Para compilar desde PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

Para ejecutar las pruebas unitarias:

```powershell
.\gradlew.bat testDebugUnitTest
```

El host y los puertos de backend se configuran en [RetrofitConfig.kt](app/src/main/java/com/example/corpalivapp/network/RetrofitConfig.kt). Si se usa un emulador Android, normalmente el backend local del computador se alcanza mediante `10.0.2.2`; en un teléfono físico se debe usar la IP del computador dentro de la misma red (como la que esta por defecto).

## APK y firma

El APK firmado y generado se encuentra aqui (darle click a view-raw):
- [Descargar APK firmado](app/release/app-release.apk)

Por motivos de seguridad el archivo .jks se encuentra fuera del repositorio
## Evidencia de trabajo colaborativo

El historial de Git registra 25 commits en total, distribuidos así:

| Integrante | Usuario de Git | Correo registrado | Commits |
| --- | --- | --- | ---: |
| Bayron Nicasio | `NicasioBayron` | `bayrongd932@gmail.com` | 14 |
| Eileen Salas | `SAlly-26` | `eil.salas@duocuc.cl` | 11 |

Ejemplos de aportes visibles en el historial:

- `NicasioBayron`: creación de la app, integración de la carpeta de microservicios, versión final y correcciones de funcionamiento.
- `SAlly-26`: diseño del menú, inicio de sesión y registro, carpeta `data`, modo oscuro, solicitudes y pruebas.

Para revisar la evidencia completa:

```powershell
git shortlog -sne --all
git log --format="%h | %an | %ad | %s" --date=short
```

