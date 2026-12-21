# E2  Lista de reproducción

<ins>ROBERTO ROBLEDILLO SÁNCHEZ 2ºDAM</ins>

## Niveles hechos

- **Nivel 1:** la barra de progreso avanza mientras suena (un `Handler` lee `getCurrentPosition()` cada 200 ms) y, si la muevo con el dedo, la música salta a ese punto (solo cuando `fromUser` es `true`). Debajo sale el tiempo en formato `0:12 / 0:20`.
- **Nivel 2:** lista de pistas hecha con la clase `Pista` (`titulo` y `resId`). Botones Anterior y Siguiente con lista circular (después de la última va a la primera), texto «2/4 - Título» y, al terminar una pista, empieza sola la siguiente (`onCompletion`).
  (El proyecto solo traía `pista1.mp3`, así que he añadido `pista2.mp3` y `pista3.mp3` de prueba.)
- **Reto:**
- He metido `pista_rota.mp3` en la lista. Al llegar a ella salta `onError`, la app avisa con un Toast y pasa sola a la siguiente sin cerrarse.
- El disco gira solo mientras suena (`ObjectAnimator` con `pause()` y `resume()`), también al saltar o pausar.
- Al girar la pantalla se mantiene la pista actual, guardándola en `onSaveInstanceState`.

## ¿Qué pasa si onError devuelve false?

Si devuelve `true`, le digo a Android que el error ya está gestionado y no pasa nada más.
Si devuelve `false`, Android entiende que el error no se ha gestionado y después llama a `onCompletion`, como si la pista hubiera terminado normal. En mi app eso haría que se pasara de pista dos veces (una por el error y otra por el `onCompletion`).

## Capturas

La app sonando, con la lista y el disco girando:

![captura de la app](captura.png)

Reto :Al llegar a la pista dañada sale el aviso y salta a la siguiente sin cerrarse:

![pista dañada](captura_error.png)

Reto :al girar la pantalla sigue en la misma pista:

![pantalla girada](captura_girar.png)
