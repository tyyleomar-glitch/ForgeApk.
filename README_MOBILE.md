# Crear GameOpt APK desde el celular (sin PC)

Este proyecto incluye un flujo de GitHub Actions para compilar la APK en la nube.

1. En el celular, abre https://github.com y crea una cuenta o inicia sesión.
2. Crea un repositorio nuevo (por ejemplo `GameOptAndroid`). Déjalo **Private**.
3. Descomprime este ZIP con el administrador de archivos del teléfono.
4. Sube el contenido de la carpeta `GameOptAndroid` al repositorio, conservando las carpetas y archivos (incluida `.github/workflows/build-apk.yml`). Puedes hacerlo desde Chrome en la web de GitHub con **Add file > Upload files**.
5. Abre la pestaña **Actions**, elige **Build GameOpt APK** y pulsa **Run workflow** si no comenzó automáticamente.
6. Cuando termine en verde, abre la ejecución y descarga el artefacto **GameOpt-debug-apk**.
7. Descomprime el artefacto descargado y abre `app-debug.apk`. Android puede pedir permiso para instalar aplicaciones desde Chrome o Archivos; permite solo para esa aplicación si confías en el archivo que acabas de compilar.

La compilación se realiza en los servidores de GitHub; no necesitas instalar Android Studio ni AndroidIDE en el teléfono. El repositorio privado evita publicar el código de forma pública.

## Servicio nativo en segundo plano (V4.2)

- El botón **Segundo plano** inicia/detiene `BackgroundSessionService`, un servicio Android de primer plano con notificación persistente.
- La notificación permite volver a GameOpt o detener el servicio.
- Android 13 o posterior puede solicitar permiso para mostrar notificaciones. Si se deniega, Android puede mostrar el servicio en el administrador de tareas sin mostrar la notificación normal.
- El servicio mantiene viva la sesión nativa, pero Android puede limitar o pausar el WebView y sus temporizadores/mediciones visuales. Al volver, GameOpt sincroniza el tiempo guardado.
- El servicio no aumenta FPS ni modifica CPU/GPU de otros juegos. Algunos fabricantes pueden detener servicios por sus políticas de batería.
