# E1:Botonera de sonidos
<ins>ROBERTO ROBLEDILLO SÁNCHEZ 2ºDAM</ins>
## Niveles hechos

- **Nivel 1:** Tres botones de 80 dp (Beep, Boing y Tambor) con un único SoundPool. Si pulso muy seguido, los sonidos se solapan.
- **Nivel 2:** Un botón Play/Pausa con la música en bucle (`setLooping(true)`) y una barra de volumen de 0 a 100 % con `setVolume(v, v)`.
  (Uso `pista1.mp3` porque el proyecto no traía `pista2.mp3`.)
- **Reto aparte:**
- Barra de velocidad de los efectos, de 0,5x a 2,0x (último parámetro de `play()`).
- Interruptor "Silencio" que calla los efectos y la música.
- El SoundPool se crea en `onStart()` y todo se libera en `onStop()`.

    
## ¿Qué hace setMaxStreams()?

Indica cuántos sonidos pueden sonar a la vez en el SoundPool.
Yo tengo puesto 4, así que si pulso los botones muy rápido se pueden oír hasta 4 sonidos al mismo tiempo.

## Logcat (Reto)

Al salir de la app (botón Inicio) se llama a `onStop()` y se libera el SoundPool. Al volver se llama a `onStart()` y se vuelve a crear.

## Captura

![captura de la app](captura.png)