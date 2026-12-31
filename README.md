# Editor de video (fase 1)
## Obtener el APK
1. Crea un repositorio en GitHub y sube el CONTENIDO de esta carpeta a la rama main (incluida .github).
2. En Actions, abre "Build APK" y espera a que termine.
3. Descarga el artifact "apks", descomprime e instala.
Sin secretos, la firma es temporal y cambia en cada build: desinstala antes de actualizar.

## Limitaciones y pendientes
- Un solo clip: sin multipista, split, transiciones ni Room.
- Sin croma, LUTs, mezcla de audio, texto, stickers, IA ni Smart Crop.
- Exporta sin Foreground Service: mantén la app abierta.
- Salida H.264; HDR y algunos codecs pueden fallar según el dispositivo.
- La edición se pierde si el sistema cierra la app.
