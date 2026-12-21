# E5 · Editor de fotos

<ins>ROBERTO ROBLEDILLO SÁNCHEZ 2ºDAM</ins>

## Lo que he hecho

- **Nivel 1:** con el botón Elegir abro el selector de fotos del móvil (no necesita permisos). La foto se carga más pequeña para no gastar mucha memoria, y en el Logcat sale cuánto la he reducido (`inSampleSize`). También hay un interruptor para ponerla en blanco y negro.
- **Nivel 2:** dos barras para cambiar el brillo y el contraste, y un botón para girar la foto 90°.
- **Reto:** una barra de calidad y un botón Comparar que dice cuánto ocupa la foto en JPEG, PNG y WebP y cuánto tarda cada uno. Con el botón Guardar la foto se guarda en la galería, en la carpeta `Pictures/UD3`.

## ¿Qué formato usaría?

- **Para una galería de fotos, JPEG o WebP**, porque ocupan mucho menos y en una foto no se nota la pérdida de calidad.
- **Para un icono con transparencia, PNG**, porque JPEG no tiene transparencia y PNG no pierde calidad, así que los bordes quedan limpios.

## Capturas

La foto cargada (800 x 533 px, reducida a la mitad):

![captura de la app](captura.png)

El selector de fotos del sistema:

![selector de fotos](captura_selector.png)

La foto girada 90° y con el brillo subido:

![foto girada](captura_rotar.png)
