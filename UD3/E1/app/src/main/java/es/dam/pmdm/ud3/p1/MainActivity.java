package es.dam.pmdm.ud3.p1;
import android.widget.SeekBar;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import es.dam.pmdm.ud3.p1.databinding.ActivityMainBinding;

/**
 * Demo P1 · Dos formas de hacer sonar audio en Android.
 *  - SoundPool: efectos cortos que se cargan una vez en memoria y suenan al instante.
 *  - MediaPlayer: pistas largas (música) que se leen poco a poco desde el archivo.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "P1";

    private ActivityMainBinding binding;

    // ---- SoundPool (efectos) ----
    private SoundPool soundPool;
    private int idBeep, idBoing, idTambor;
    private int efectosListos = 0;

    private float velocidad = 1f;   // velocidad de los efectos (0,5x a 2,0x)
    private boolean silencio = false;  // true = no suena nada

    // ---- MediaPlayer (música) ----
    private MediaPlayer musica;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 1) Los efectos: el SoundPool ya NO se crea aquí, se crea en onStart() (Reto)
        // play(id, volIzq, volDer, prioridad, repeticiones, velocidad)
        binding.btnBeep.setOnClickListener(v -> tocarEfecto(idBeep));
        binding.btnBoing.setOnClickListener(v -> tocarEfecto(idBoing));
        binding.btnTambor.setOnClickListener(v -> tocarEfecto(idTambor));

        // 2) MediaPlayer: un solo botón que alterna Play / Pausa
        binding.btnPlay.setOnClickListener(v -> {
            if (musica == null) {
                //crea el reproductor apartir de la carpeta raw
                musica = MediaPlayer.create(this, R.raw.pista1);
                musica.setLooping(true); // que suene en bucle
                // le pongo el volumen que marque la barra
                aplicarVolumenMusica();
            }
            if (musica.isPlaying()) {
                musica.pause();
                mostrarMusica("en pausa");
                binding.btnPlay.setText(R.string.play);
            } else {
                musica.start();
                mostrarMusica("sonando");
                binding.btnPlay.setText(R.string.pausa);
            }
        });

        binding.btnStop.setOnClickListener(v -> {
            liberarMusica();
            mostrarMusica("parada");
            binding.btnPlay.setText(R.string.play);
        });

        // Barra de volumen: de 0 a 100 en la barra, de 0 a 1 en MediaPlayer
        binding.seekVolumen.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progreso, boolean fromUser) {
                binding.txtVolumen.setText(getString(R.string.volumen, progreso));
                aplicarVolumenMusica();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }

        });

        // Barra de velocidad: 0..150 en la barra → 0,5x..2,0x en play()
        binding.seekVelocidad.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progreso, boolean fromUser) {
                velocidad = 0.5f + progreso / 100f;
                binding.txtVelocidad.setText(getString(R.string.velocidad, velocidad));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        // Interruptor de silencio: calla efectos y música
        binding.swSilencio.setOnCheckedChangeListener((boton, activado) -> {
            silencio = activado;
            aplicarVolumenMusica();
        });
    }

    // Pone el volumen de la música: 0 si hay silencio, o lo que marque la barra
    private void aplicarVolumenMusica() {
        if (musica == null) return;   // si no hay música creada, no hacemos nada
        float vol = silencio ? 0f : binding.seekVolumen.getProgress() / 100f;
        musica.setVolume(vol, vol);
    }

    // Toca un efecto, pero solo si no estamos en silencio
    private void tocarEfecto(int idEfecto) {
        if (silencio || soundPool == null) return;   // en silencio (o sin SoundPool) no suena
        soundPool.play(idEfecto, 1f, 1f, 1, 0, velocidad);
    }
    private void mostrarMusica(String estado) {
        binding.txtMusica.setText(getString(R.string.musica_estado, estado));
        Log.d(TAG, "Música › " + estado);
    }

    private void liberarMusica() {
        if (musica != null) {
            musica.release();     // libera el decodificador y la memoria nativa
            musica = null;
        }
    }

    // ---- Reto: el SoundPool se crea al verse la app y se libera al dejar de verse ----

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart › creo el SoundPool y cargo los efectos");
        crearSoundPool();
    }

    private void crearSoundPool() {
        // AudioAttributes: le digo a Android QUÉ tipo de sonido es (juego, efecto)
        AudioAttributes atributos = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(4)                 // hasta 4 efectos sonando a la vez
                .setAudioAttributes(atributos)
                .build();

        // La carga es asíncrona: hay que esperar a que termine antes de reproducir
        efectosListos = 0;
        binding.txtEfectos.setText(R.string.efectos_cargando);
        soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
            Log.d(TAG, "Efecto " + sampleId + " cargado (status=" + status + ")");
            if (status == 0) efectosListos++;
            binding.txtEfectos.setText(getString(R.string.efectos_listos, efectosListos));
        });
        idBeep = soundPool.load(this, R.raw.efecto_beep, 1);
        idBoing = soundPool.load(this, R.raw.efecto_boing, 1);
        idTambor = soundPool.load(this, R.raw.efecto_tambor, 1);
    }

    @Override
    protected void onStop() {
        super.onStop();
        // La app deja de verse: libero todo (efectos y música)
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
            Log.d(TAG, "onStop › SoundPool liberado");
        }
        if (musica != null) {
            liberarMusica();
            mostrarMusica("parada");
            binding.btnPlay.setText(R.string.play);
            Log.d(TAG, "onStop › MediaPlayer liberado");
        }
    }

    @Override
    protected void onDestroy() {
        // por si acaso: si algo sigue vivo, lo libero
        liberarMusica();
        if (soundPool != null) soundPool.release();
        super.onDestroy();
    }

}
