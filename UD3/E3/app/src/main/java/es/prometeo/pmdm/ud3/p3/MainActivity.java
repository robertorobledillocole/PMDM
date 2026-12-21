package es.prometeo.pmdm.ud3.p3;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;

import java.util.Arrays;
import java.util.Collections;

import es.prometeo.pmdm.ud3.p3.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "E3";
    private static final String URL_RED = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4";
    private static final String CLAVE_INDICE = "indice";
    private static final String CLAVE_POSICION = "posicion";
    private static final String CLAVE_REPRODUCIR = "reproducir";

    private ActivityMainBinding binding;
    private ExoPlayer player;

    private int indice = 0;
    private long posicion = 0L;
    private boolean reproducirAlVolver = true;

    private final Player.Listener escucha = new Player.Listener() {
        @Override
        public void onPlaybackStateChanged(int playbackState) {
            String nombre;
            switch (playbackState) {
                case Player.STATE_IDLE: nombre = getString(R.string.estado_inactivo); break;
                case Player.STATE_BUFFERING: nombre = getString(R.string.estado_cargando); break;
                case Player.STATE_READY: nombre = getString(R.string.estado_listo); break;
                case Player.STATE_ENDED: nombre = getString(R.string.estado_terminado); break;
                default: nombre = "?";
            }
            if (playbackState != Player.STATE_IDLE) {
                binding.txtEstado.setText(getString(R.string.estado, nombre));
                binding.btnReintentar.setVisibility(View.GONE);
            }
            Log.d(TAG, "Estado › " + nombre);
        }

        @Override
        public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
            binding.txtTitulo.setText(mediaItem != null ? mediaItem.mediaMetadata.title : "");
        }

        @Override
        public void onPlayerError(@NonNull PlaybackException error) {
            binding.txtEstado.setText(getString(R.string.error, mensajeError(error.errorCode)));
            binding.btnReintentar.setVisibility(View.VISIBLE);
            Log.e(TAG, "Error de reproducción: " + error.getErrorCodeName(), error);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (savedInstanceState != null) {
            indice = savedInstanceState.getInt(CLAVE_INDICE, 0);
            posicion = savedInstanceState.getLong(CLAVE_POSICION, 0L);
            reproducirAlVolver = savedInstanceState.getBoolean(CLAVE_REPRODUCIR, true);
        }

        binding.btnAnterior.setOnClickListener(v -> {
            if (player != null) player.seekToPreviousMediaItem();
        });
        binding.btnSiguiente.setOnClickListener(v -> {
            if (player != null) player.seekToNextMediaItem();
        });
        binding.btnReintentar.setOnClickListener(v -> {
            if (player != null) {
                binding.btnReintentar.setVisibility(View.GONE);
                player.prepare();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        iniciarReproductor();
    }

    @Override
    protected void onStop() {
        super.onStop();
        liberarReproductor();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (player != null) {
            indice = player.getCurrentMediaItemIndex();
            posicion = player.getCurrentPosition();
            reproducirAlVolver = player.getPlayWhenReady();
        }
        outState.putInt(CLAVE_INDICE, indice);
        outState.putLong(CLAVE_POSICION, posicion);
        outState.putBoolean(CLAVE_REPRODUCIR, reproducirAlVolver);
    }

    private void iniciarReproductor() {
        Uri uriSubtitulos = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.subtitulos);
        MediaItem.SubtitleConfiguration subs = new MediaItem.SubtitleConfiguration.Builder(uriSubtitulos)
                .setMimeType(MimeTypes.TEXT_VTT)
                .setLanguage("es")
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build();

        MediaItem local = new MediaItem.Builder()
                .setUri("android.resource://" + getPackageName() + "/" + R.raw.video_prueba)
                .setMediaMetadata(new MediaMetadata.Builder().setTitle(getString(R.string.titulo_local)).build())
                .setSubtitleConfigurations(Collections.singletonList(subs))
                .build();
        MediaItem red = new MediaItem.Builder()
                .setUri(URL_RED)
                .setMediaMetadata(new MediaMetadata.Builder().setTitle(getString(R.string.titulo_red)).build())
                .build();

        player = new ExoPlayer.Builder(this).build();
        binding.playerView.setPlayer(player);
        player.addListener(escucha);
        player.setMediaItems(Arrays.asList(local, red), indice, posicion);
        player.setPlayWhenReady(reproducirAlVolver);
        player.prepare();
    }

    private void liberarReproductor() {
        if (player != null) {
            indice = player.getCurrentMediaItemIndex();
            posicion = player.getCurrentPosition();
            reproducirAlVolver = player.getPlayWhenReady();
            player.removeListener(escucha);
            player.release();
            player = null;
        }
        binding.playerView.setPlayer(null);
    }

    private String mensajeError(int codigo) {
        switch (codigo) {
            case PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED:
            case PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT:
                return getString(R.string.error_red);
            case PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS:
            case PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND:
                return getString(R.string.error_no_existe);
            case PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED:
            case PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED:
                return getString(R.string.error_formato);
            default:
                return getString(R.string.error_otro);
        }
    }
}
