# Guía de entrega del reto

## 1. Compilar y probar en Android Studio

1. Descomprime `MuseoEgipto.zip` y ábrelo en Android Studio con *File › Open*.
2. Espera a que termine la sincronización de Gradle.
3. Ejecuta la app en un emulador o teléfono con internet.

Si aparece un error de compilación, copia el mensaje completo de la pestaña *Build* para corregirlo.

## 2. Grabar el video demostrativo (3 a 5 minutos)

Graba la pantalla con la herramienta del emulador (botón «Record screen» en los controles extendidos) o con el grabador de pantalla de tu teléfono. Activa el audio del sistema: la música y la narración son parte de la evaluación.

Sigue este guion para que el evaluador vea cada criterio de la rúbrica:

| Tiempo | Qué mostrar | Criterio |
|---|---|---|
| 0:00 | Abre la app. En la bienvenida, elige **Niños** y toca **Ver bienvenida** (video local con ExoPlayer). | Diseño, video |
| 0:30 | En Inicio, **desliza** entre las tres salas y luego usa las **flechas**. Señala el friso de jeroglíficos y la tipografía. | Diseño, interactividad |
| 0:50 | Entra a **Arquitectura**. Muestra la lista de 5 artículos, la galería de 11 imágenes y los 5 sonidos; reproduce dos (uno ambiental y uno musical). | Contenido, imágenes, audio |
| 1:30 | Abre «Las pirámides de Guiza». Cambia entre **Niños**, **Adolescentes** y **Adultos** para que se vea cómo cambia el texto. Toca **Narrar artículo** y nota cómo baja la música. | Contenido por edades, audio |
| 2:00 | **Desliza** al siguiente artículo y regresa con los botones **Anterior / Siguiente**. **Pellizca el texto** para agrandarlo y usa **A− / A+**. | Interactividad, accesibilidad |
| 2:30 | Toca una imagen para abrir la **galería**. **Pellizca** para ampliar, haz **doble toque**, arrastra la imagen y usa los botones **+ / − / Ajustar**. **Desliza** entre imágenes y toca **Audiodescripción**. | Imágenes, gestos y alternativas, accesibilidad |
| 3:15 | **Desliza hacia abajo** para cerrar la galería. Abre un **documental** de la sala Arte y reprodúcelo unos segundos. | Video, interactividad |
| 3:45 | Abre **Accesibilidad**: cambia a **Alto contraste oscuro**, activa **Fuente de lectura fácil**, sube el tamaño de texto, activa **Describir imágenes automáticamente**, toca **Probar voz** y muestra la tabla de gestos. | Accesibilidad |
| 4:30 | Regresa a una sala para mostrar el nuevo contraste aplicado en toda la app. | Accesibilidad, diseño |

Antes de subirlo, comprime el video a menos de 100 MB, que es el límite por archivo de GitHub. Por ejemplo, con ffmpeg:

```bash
ffmpeg -i grabacion.mp4 -vf "scale=-2:1280" -c:v libx264 -crf 28 -c:a aac -b:a 128k docs/demo.mp4
```

## 3. Subir a GitHub (repositorio público)

1. En <https://github.com/new> crea un repositorio **público** llamado `museo-antiguo-egipto`. No agregues README, porque el proyecto ya incluye uno.
2. Copia el video a `docs/demo.mp4`.
3. En una terminal, dentro de la carpeta del proyecto, ejecuta:

```bash
git init
git add .
git commit -m "Museo Interactivo de Arte del Antiguo Egipto: app Android con Jetpack Compose"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/museo-antiguo-egipto.git
git push -u origin main
```

4. Abre el repositorio en el navegador y comprueba que se ven el README, la carpeta `app/` y el archivo `docs/demo.mp4`.
5. Entrega el enlace del repositorio con el botón **Subir archivo** de la plataforma.
