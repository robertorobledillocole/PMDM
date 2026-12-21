# E4 - Grabadora de notas de voz

<ins>ROBERTO ROBLEDILLO SÁNCHEZ 2ºDAM</ins>

## Lo que he hecho

- **Nivel 1:** el permiso del micrófono se pide al pulsar Grabar. Si antes lo había denegado, primero sale un mensaje explicando para qué lo uso. Si lo deniego, la app avisa y no se cierra.
- **Nivel 2:** grabo notas de voz en `.m4a`. El botón Grabar cambia a Parar, y al parar sale el nombre del archivo y lo que ocupa. Con «Escuchar la última nota» la puedo oír.
- **Reto:** mientras grabo sale un cronómetro y una barra que se mueve con el volumen del micrófono. Si la grabación dura menos de un segundo, se borra y sale «Grabación demasiado corta». Si salgo de la app mientras grabo, la grabación se para.

## Dónde se guardan las notas (Device Explorer)

```
/storage/emulated/0/Android/data/es.prometeo.pmdm.ud3.e4/files/Music/
```

Es la carpeta propia de la app, así que no hace falta pedir permiso de almacenamiento y se borra si desinstalo la app.

## Capturas

La app lista para grabar:

![captura de la app](captura.png)

Al pulsar Grabar se pide el permiso del micrófono:

![permiso del micrófono](captura_permiso.png)
