# 𓂀 Museo Interactivo de Arte del Antiguo Egipto

Aplicación Android nativa (**Kotlin + Jetpack Compose**) para el Museo Interactivo de Arte del Antiguo Egipto. Recorre tres salas temáticas —**Vida cotidiana**, **Arquitectura** y **Arte**— con artículos adaptados a niños, adolescentes y adultos, imágenes de alta resolución, paisajes sonoros y música original, documentales en video, gestos táctiles con alternativas accesibles, audiodescripción de cada imagen y ajustes de texto y contraste.

> 📹 **Video demostrativo:** [`docs/Mi video-5.mp4`](docs/Mi video-5.mp4)



---

## Cumplimiento de la rúbrica

| Criterio | Cómo se cumple | Dónde está en el código |
|---|---|---|
| **Diseño (10)** | Paleta de pigmentos egipcios (lapislázuli, oro, papiro, ocre, turquesa), tipografía **Cinzel** de inscripción monumental, frisos y cartuchos con la fuente **Noto Sans Egyptian Hieroglyphs**, ícono de pirámide bajo el disco de Ra, ilustración del amanecer en Guiza. Botones de al menos 48 dp y navegación con encabezado, botón Volver y acceso directo a Accesibilidad en todas las pantallas. | `ui/theme/Theme.kt`, `ui/components/Components.kt` |
| **Organización del contenido (10)** | 3 salas × **5 artículos** (15 en total). Cada artículo tiene **tres versiones del texto** (niños, adolescentes y adultos), periodo histórico, 4 datos clave y un «¿Sabías que…?». El público se elige en la bienvenida y se puede cambiar en cualquier pantalla. | `data/MuseumContent.kt`, `data/Models.kt` |
| **Imágenes (20)** | **33 imágenes de alta resolución, 11 por sala**, todas relacionadas con su artículo. Se cargan desde Wikimedia Commons en anchos estándar (500, 960, 1280 y 1920 px) con caché en disco de 250 MB. Hay galería por sala a pantalla completa. | `MuseoApp.kt`, `ui/screens/GalleryScreen.kt` |
| **Audio (20)** | **15 pistas originales, 5 por sala**, que combinan sonidos ambientales (Nilo, cantera, templo, taller, tumba) y música inspirada en instrumentos egipcios (arpa, laúd, flauta ney, sistro, darbuka). A eso se suma la **narración** de cada artículo, introducción y documental con voz en español. La música baja de volumen sola mientras habla la narración. | `res/raw/*.ogg`, `audio/SoundscapePlayer.kt`, `audio/AudioDescriber.kt`, `tools/generar_audio.py` |
| **Video (20)** | **6 documentales** (vida cotidiana, construcción de pirámides, arte y religión), reproducidos dentro de la app con el reproductor de YouTube, más un **video local de bienvenida** reproducido con **Media3 ExoPlayer**. | `ui/screens/VideoScreen.kt`, `res/raw/intro_museo.mp4` |
| **Interactividad (10)** | Deslizar entre salas, artículos e imágenes. **Pellizcar** para ampliar imágenes (hasta 5×) y también el **texto**. **Doble toque** para ampliar en un punto. Arrastrar para recorrer una imagen ampliada. Deslizar hacia abajo para cerrar la galería. **Cada gesto tiene un botón equivalente y una acción de TalkBack**; la tabla de abajo los detalla. | `ui/components/ZoomableImage.kt`, `ui/screens/*` |
| **Accesibilidad (10)** | **Audiodescripción detallada de las 33 imágenes**, con botón en cada una y opción de lectura automática en la galería. Tamaño de texto del 85 % al 200 % que se combina con el del sistema. **4 esquemas de color**, dos de ellos de alto contraste con bordes gruesos. Fuente de lectura fácil, texto en negrita, velocidad de voz ajustable, encabezados semánticos y compatibilidad con TalkBack. | `ui/screens/SettingsScreen.kt`, `data/SettingsRepository.kt` |

### Gestos y sus alternativas accesibles

| Gesto | Qué hace | Alternativa con botón | Alternativa con TalkBack |
|---|---|---|---|
| Deslizar ← → | Cambia de sala, de artículo o de imagen | Flechas ‹ › y botones Anterior / Siguiente | Acciones «Sala / Artículo / Imagen siguiente o anterior» |
| Pellizcar sobre una imagen | Amplía de 1× a 5× | Botones Acercar (+), Alejar (−) y Ajustar | Acciones «Acercar» y «Alejar» |
| Doble toque | Amplía 2.5× en el punto tocado | Botón Acercar | Acción «Acercar» |
| Arrastrar con zoom | Recorre la imagen ampliada | — | Acciones «Mover a la izquierda / derecha / arriba / abajo» |
| Deslizar hacia abajo | Cierra la galería | Botón ✕ y gesto «atrás» | Acción «Cerrar galería» |
| Pellizcar sobre el texto | Agranda o reduce la letra | Botones A− / A+ y control deslizante en Ajustes | Control deslizante con su valor en porcentaje |
| Tocar | Selecciona salas, artículos, imágenes y audios | — | Elementos etiquetados con su descripción |

---

## Cómo ejecutar el proyecto

**Requisitos**

- Android Studio Meerkat (2024.3) o una versión más reciente
- JDK 17
- Android SDK 36
- Un dispositivo o emulador con Android 8.0 (API 26) o superior y conexión a internet (para las imágenes y los documentales)

**Pasos**

1. En Android Studio, elige *File › Open* y selecciona la carpeta `MuseoEgipto`.
2. Espera a que termine la sincronización de Gradle. La primera vez se descargan Gradle 8.11.1 y las dependencias.
3. Pulsa ▶ *Run*.

Si la narración no se escucha en español, instala la voz «Español (México)» en el teléfono, en *Ajustes › Accesibilidad › Salida de texto a voz*.

### Dependencias principales

| Biblioteca | Uso |
|---|---|
| Jetpack Compose (BOM 2024.10.01), Material 3, Navigation Compose | Interfaz y navegación |
| Coil 2.7 + OkHttp | Carga de imágenes con caché en memoria y en disco |
| Media3 ExoPlayer 1.4.1 | Video local de bienvenida |
| android-youtube-player 13.0.0 | Documentales de YouTube dentro de la app |
| TextToSpeech, MediaPlayer y SoundPool (Android) | Narración, paisajes sonoros y sonidos de interfaz |

---

## Estructura del proyecto

```
app/src/main/
├── java/com/museo/egipto/
│   ├── MainActivity.kt          Navegación entre pantallas y ciclo de vida del audio
│   ├── MuseoApp.kt              Configuración de Coil (caché, User-Agent)
│   ├── MuseumViewModel.kt       Estado global: ajustes, narración y paisaje sonoro
│   ├── audio/                   AudioDescriber (voz) y SoundscapePlayer (música y ambiente)
│   ├── data/                    Modelos, contenido del museo y ajustes persistentes
│   └── ui/
│       ├── theme/               Paleta, tipografías y esquemas de contraste
│       ├── components/          Encabezado, tarjetas, imagen ampliable, barra de audio
│       └── screens/             Inicio, Sala, Artículo, Galería, Video y Ajustes
└── res/
    ├── font/                    Cinzel y Noto Sans Egyptian Hieroglyphs (licencia OFL)
    └── raw/                     15 pistas de audio, sonido de interfaz y video de bienvenida
tools/
├── generar_audio.py             Síntesis de las 16 pistas de audio
└── generar_video_intro.py       Render del video de bienvenida
```

---

## Audio y video originales

Todos los audios del proyecto son **originales** y se generaron por síntesis digital con `tools/generar_audio.py`, así que no tienen restricciones de derechos de autor. Las técnicas usadas son:

- Cuerda pulsada Karplus-Strong para el arpa y el laúd
- Flauta tipo ney con vibrato y sonido de soplo
- Percusión de marco con el ritmo *maqsum*
- Sistros metálicos y crótalos
- Coros con filtros de formantes
- Ruido filtrado para el viento, el agua y la cantera

La escala principal es el modo **Hijaz**, y todas las pistas están normalizadas a −18 LUFS. Las reconstrucciones son interpretativas: no se conserva notación musical egipcia descifrada, como se explica en el artículo «Música, juegos y fiestas».

El video de bienvenida se renderizó con `tools/generar_video_intro.py`. Para regenerar ambos (requiere Python 3 con numpy, scipy y Pillow, además de ffmpeg):

```bash
python3 tools/generar_audio.py
python3 tools/generar_video_intro.py
```

---

## Créditos

### Imágenes (33)

Todas provienen de Wikimedia Commons; los facsímiles del Metropolitan Museum of Art son CC0.

| Sala | Artículo | Imagen | Autor / licencia |
|---|---|---|---|
| Vida cotidiana | El Nilo y la agricultura | [Sennedyem arando la tierra](https://commons.wikimedia.org/wiki/File:Maler_der_Grabkammer_des_Sennudem_001.jpg) | Dominio público |
| Vida cotidiana | El Nilo y la agricultura | [Escenas agrícolas de la tumba de Najt](https://commons.wikimedia.org/wiki/File:Agricultural_Scenes,_Tomb_of_Nakht_MET_DT306954.jpg) | The Metropolitan Museum of Art (CC0) |
| Vida cotidiana | La familia y el hogar | [Najt y su familia cazando y pescando](https://commons.wikimedia.org/wiki/File:Nakht_and_Family_Fishing_and_Fowling,_Tomb_of_Nakht_MET_DT12059.jpg) | The Metropolitan Museum of Art (CC0) |
| Vida cotidiana | La familia y el hogar | [Sennedyem e Iineferti en el Campo de Juncos](https://commons.wikimedia.org/wiki/File:Sennedjem_and_Iineferti_in_the_Fields_of_Iaru_MET_DT11771.jpg) | The Metropolitan Museum of Art (CC0) |
| Vida cotidiana | Alimentación y banquetes | [Najt y su esposa reciben ofrendas](https://commons.wikimedia.org/wiki/File:Nakht_and_his_Wife_Receiving_Offerings,_Tomb_of_Nakht_MET_DT206358.jpg) | The Metropolitan Museum of Art (CC0) |
| Vida cotidiana | Alimentación y banquetes | [Banquete con músicos](https://commons.wikimedia.org/wiki/File:Banquet_Scene_with_Musicians,_Tomb_of_Nakht_MET_LC-15_5_19j-k_EGDP028769.jpg) | The Metropolitan Museum of Art (CC0) |
| Vida cotidiana | Música, juegos y fiestas | [Las tres músicas de la tumba de Najt](https://commons.wikimedia.org/wiki/File:Tomb_of_Nacht,_3_musicians.jpg) | Dominio público |
| Vida cotidiana | Oficios, escribas y escritura | [Artesanos de la tumba de Nebamón e Ipuki](https://commons.wikimedia.org/wiki/File:Craftsmen,_Tomb_of_Nebamun_and_Ipuky_MET_DT10888.jpg) | The Metropolitan Museum of Art (CC0) |
| Vida cotidiana | Oficios, escribas y escritura | [Fundición de metal en la tumba de Rejmira](https://commons.wikimedia.org/wiki/File:Casting_Metal,_Tomb_of_Rekhmire_MET_33.8.5_EGDP017259.jpg) | The Metropolitan Museum of Art (CC0) |
| Vida cotidiana | Oficios, escribas y escritura | [Escriba sentado con rollo de papiro](https://commons.wikimedia.org/wiki/File:Seated_scribe_with_papyrus_scroll_Louvre.JPG) | Janmad, CC BY 3.0 |
| Vida cotidiana | Oficios, escribas y escritura | [La Piedra de Rosetta](https://commons.wikimedia.org/wiki/File:Rosetta_Stone.JPG) | Hans Hillewaert, CC BY-SA 4.0 |
| Arquitectura | Las pirámides de Guiza | [Las pirámides de Guiza](https://commons.wikimedia.org/wiki/File:All_Gizah_Pyramids.jpg) | Ricardo Liberato, CC BY-SA 2.0 |
| Arquitectura | Las pirámides de Guiza | [La Gran Pirámide de Keops](https://commons.wikimedia.org/wiki/File:Great_Pyramid_of_Giza_-_20080716a.jpg) | Barcex, CC BY-SA 3.0 |
| Arquitectura | De la mastaba a la pirámide | [Pirámide escalonada de Djoser en Saqqara](https://commons.wikimedia.org/wiki/File:Saqqara_pyramid_ver_2.jpg) | Wikimedia Commons, CC BY-SA 3.0 |
| Arquitectura | De la mastaba a la pirámide | [Fabricantes de ladrillos en la tumba de Rejmira](https://commons.wikimedia.org/wiki/File:Brickmakers,_Tomb_of_Rekhmire_MET_DT10882.jpg) | The Metropolitan Museum of Art (CC0) |
| Arquitectura | La Gran Esfinge | [La Gran Esfinge de Guiza](https://commons.wikimedia.org/wiki/File:Great_Sphinx_of_Giza_-_20080716a.jpg) | Barcex, CC BY-SA 3.0 |
| Arquitectura | La Gran Esfinge | [La Esfinge y la pirámide de Keops](https://commons.wikimedia.org/wiki/File:Great_Sphinx_of_Giza_and_Pyramid_of_Cheops.jpg) | Wikimedia Commons |
| Arquitectura | El templo de Karnak | [Columnas de la Gran Sala Hipóstila](https://commons.wikimedia.org/wiki/File:Karnak_Hypostyle_Hall_R05.jpg) | MJJR |
| Arquitectura | El templo de Karnak | [Panorámica de la Sala Hipóstila](https://commons.wikimedia.org/wiki/File:Karnakpanorama.jpg) | Blalonde |
| Arquitectura | Los templos de Abu Simbel | [Gran templo de Ramsés II](https://commons.wikimedia.org/wiki/File:Abu_Simbel_Temple_May_30_2007.jpg) | Than217, dominio público |
| Arquitectura | Los templos de Abu Simbel | [Templo de Nefertari](https://commons.wikimedia.org/wiki/File:Nefertari_Temple_Abu_Simbel_May_30_2007.jpg) | Than217, dominio público |
| Arquitectura | Los templos de Abu Simbel | [El rescate de Abu Simbel](https://commons.wikimedia.org/wiki/File:Abusimbel.jpg) | Wikimedia Commons |
| Arte | La máscara de Tutankamón | [Máscara funeraria de Tutankamón](https://commons.wikimedia.org/wiki/File:CairoEgMuseumTaaMaskMostlyPhotographed.jpg) | Roland Unger |
| Arte | La máscara de Tutankamón | [La máscara en su vitrina](https://commons.wikimedia.org/wiki/File:Mask_of_Tutankhamun_2003-12-07.jpg) | Bjørn Christian Tørrissen |
| Arte | El busto de Nefertiti | [Busto de Nefertiti](https://commons.wikimedia.org/wiki/File:Nofretete_Neues_Museum.jpg) | Philip Pikart, CC BY-SA 3.0 |
| Arte | El busto de Nefertiti | [Detalle del rostro de Nefertiti](https://commons.wikimedia.org/wiki/File:Nefertiti_%28Neues_Museum,_Berlin%29_%286099517676%29.jpg) | Jean-Pierre Dalbéra, CC BY 2.0 |
| Arte | El Libro de los Muertos | [El juicio de Hunefer ante Osiris](https://commons.wikimedia.org/wiki/File:The_judgement_of_the_dead_in_the_presence_of_Osiris.jpg) | Dominio público |
| Arte | El Libro de los Muertos | [El pesaje del corazón en el papiro de Ani](https://commons.wikimedia.org/wiki/File:BD_Weighing_of_the_Heart.jpg) | Dominio público |
| Arte | El Libro de los Muertos | [Ani ante Osiris](https://commons.wikimedia.org/wiki/File:BD_Ani_before_Osiris.jpg) | Dominio público |
| Arte | La escultura y el canon | [El Escriba sentado](https://commons.wikimedia.org/wiki/File:Le_Scribe_accroupi_-_Musée_du_Louvre_Antiquités_égyptiennes_E_3023.jpg) | Wikimedia Commons |
| Arte | La escultura y el canon | [Rostro del Escriba sentado](https://commons.wikimedia.org/wiki/File:The_Seated_Scribe,_Louvre_28_May_2017_001_cropped.jpg) | xiquinhosilva |
| Arte | Pintura, color y símbolos | [Techo astronómico de la tumba de Senenmut](https://commons.wikimedia.org/wiki/File:Astronomical_Ceiling,_Tomb_of_Senenmut_MET_DT207429.jpg) | The Metropolitan Museum of Art (CC0) |
| Arte | Pintura, color y símbolos | [Friso de cabezas de Hathor](https://commons.wikimedia.org/wiki/File:Painted_Restoration_of_the_Hathor-Head_Frieze_in_the_Tomb_of_Senenmut_MET_37.4.1_EGDP013002.jpg) | The Metropolitan Museum of Art (CC0) |

### Documentales

| Sala | Documental | Autor | Enlace |
|---|---|---|---|
| Vida cotidiana | Un día en la vida de una médica del antiguo Egipto | TED-Ed · Elizabeth Cox | [YouTube](https://www.youtube.com/watch?v=2rvLEJrQm7g) |
| Arquitectura | ¿Cómo se construyó la Gran Pirámide de Guiza? | TED-Ed · Soraya Field Fiorio | [YouTube](https://www.youtube.com/watch?v=fJBlEPOj4Fk) |
| Arquitectura | Pirámides de Egipto (español) | Documental doblado al español | [YouTube](https://www.youtube.com/watch?v=kbBywFfO4LY) |
| Arquitectura | Los secretos de la Gran Pirámide (español) | Documental HD en español | [YouTube](https://www.youtube.com/watch?v=fw6RsA0Za6s) |
| Arte | El Libro de los Muertos: guía para el inframundo | TED-Ed · Tejal Gala | [YouTube](https://www.youtube.com/watch?v=1yv_MXNYbAo) |
| Arte | Tutmose: el busto de Nefertiti | Smarthistory · Beth Harris y Steven Zucker | [YouTube](https://www.youtube.com/watch?v=cZuYdIRAIAs) |

Los documentales se reproducen con el reproductor oficial de YouTube y no se redistribuyen. Si el autor de un video desactiva la reproducción en otras apps, el botón «Abrir en la app de YouTube» sirve como alternativa.

### Tipografías

- [Cinzel](https://fonts.google.com/specimen/Cinzel), de Natanael Gama, con licencia SIL Open Font License 1.1.
- [Noto Sans Egyptian Hieroglyphs](https://notofonts.github.io/), de Google, con licencia SIL Open Font License 1.1.

---

Proyecto educativo desarrollado para el reto «Plataforma Museo Interactivo de Arte del Antiguo Egipto».
