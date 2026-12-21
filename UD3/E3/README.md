# E3 - Reproductor de vídeo

<ins>ROBERTO ROBLEDILLO SÁNCHEZ 2ºDAM</ins>

## Lo que he hecho

- **Nivel 1:** al abrir la app se reproduce el vídeo `video_prueba.mp4` que está en `res/raw`.
- **Nivel 2:** hay una lista con dos vídeos (el local y uno de Internet). Con los botones Anterior y Siguiente cambio de vídeo, y abajo sale el título y el estado: Cargando…, Listo o Terminado.
- **Reto:** el vídeo local tiene subtítulos en español. Si hay un error (por ejemplo, en modo avión) sale un mensaje que se entiende y un botón para reintentar. Y si giro el móvil, el vídeo sigue por donde iba.

## Estados que salen en el Logcat

Al abrir la app sale `Cargando…` y luego `Listo`. Cuando el vídeo acaba sale `Terminado`.
Si pongo el modo avión y paso al vídeo de Internet, sale el error y se queda en `Sin preparar` hasta que le doy a Reintentar.

## Capturas

El vídeo local con los subtítulos:

![vídeo local con subtítulos](captura.png)

El vídeo de Internet, al darle a Siguiente:

![vídeo en red](captura_red.png)
