# Chora TV — UI & Performance Improvements / Mejoras de Interfaz y Rendimiento

[English](#english) | [Español](#español)

---

## English

Custom build focused on polishing the Android TV / Google TV experience for Navidrome users.

### What's New
- **Wavy Progress Bar:** Added an animated squiggly progress bar (Material 3 Expressive style) that smoothly flattens when paused. Optimized with `Path.rewind()` and resolution-independent stepping to avoid GC overhead on low-RAM TV devices.
- **Audio Quality Pill:** Displays `Format • Sample Rate • Bitrate` (e.g., `FLAC • 44.1 kHz • 816 kbps`) centered beneath the artist name. Automatically updates to reflect active transcoding settings (e.g., `MP3 • 320 kbps`).
- **Lyrics Toggle Redesign:** Replaced the text label with a clean vector icon, an active indicator dot, and an automatic disabled state when no lyrics are available—positioned independently so playback controls stay 100% centered.
- **Layout & Ergonomics:** Fixed cover/controls overlap using animated scaling and padding, and extended the controls auto-hide timeout to **10 seconds**.
- **Smart Playlist Caching:** Added a lightweight 3-minute in-memory cache in `PlaylistRepository` (with automatic invalidation on edits) to speed up repeated opens of large or `.nsp` smart playlists.
- **Bug Fix:** Fixed duplicate "Wi-Fi" label in TV Playback Settings (`TvSettingsPlayback.kt`) so Mobile Data bitrate is labeled correctly.

### Installation Note
Because this APK is signed with a different key than the official build, **uninstall the official Chora app first** before installing this APK.

---

## Español

Compilación personalizada enfocada en pulir la experiencia de Android TV / Google TV para usuarios de Navidrome.

### Novedades
- **Barra de progreso ondulada:** Se agregó una barra animada estilo Material 3 Expressive que se aplana suavemente al pausar. Optimizada con `Path.rewind()` y pasos independientes de la resolución para evitar presión en el *Garbage Collector* en televisores con poca RAM.
- **Cápsula de calidad de audio:** Muestra `Formato • Frecuencia • Bitrate` (ej. `FLAC • 44.1 kHz • 816 kbps`) centrada debajo del artista. Se actualiza automáticamente para reflejar la transcodificación activa (ej. `MP3 • 320 kbps`).
- **Rediseño del botón de letras:** Se reemplazó el texto por un ícono vectorial limpio, un punto indicador cuando está activo y estado deshabilitado automático si la canción no tiene letra, ubicado de forma independiente para mantener los controles de reproducción 100% centrados.
- **Diseño y ergonomía:** Se corrigió el solapamiento entre la portada y los controles mediante escalado y *padding* animados, y se amplió el tiempo de auto-ocultado de controles a **10 segundos**.
- **Caché para Smart Playlists:** Se añadió una caché ligera en memoria de 3 minutos en `PlaylistRepository` (con invalidación automática al editar) para acelerar la apertura repetida de listas grandes o `.nsp`.
- **Corrección de errores:** Se corrigió la etiqueta duplicada de "Wi-Fi" en los ajustes de reproducción de TV (`TvSettingsPlayback.kt`) para mostrar correctamente "Datos móviles".

### Nota de instalación
Debido a que este APK está firmado con una llave distinta a la compilación oficial, **desinstala primero la versión oficial de Chora** antes de instalar este APK.
