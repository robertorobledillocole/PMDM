package es.prometeo.pmdm.ud3.e4;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import es.prometeo.pmdm.ud3.e4.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "E4";

    private ActivityMainBinding binding;
    private MediaRecorder grabadora;
    private MediaPlayer reproductor;
    private File archivoActual;
    private File ultimaNota;
    private long inicioGrabacion;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final ActivityResultLauncher<String> pedirPermiso =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                Log.d(TAG, "Permiso de micrófono concedido: " + concedido);
                if (concedido) {
                    empezarGrabacion();
                } else {
                    binding.txtEstado.setText(R.string.sin_permiso);
                    Toast.makeText(this, R.string.sin_permiso, Toast.LENGTH_SHORT).show();
                }
            });

    private final Runnable medidor = new Runnable() {
        @Override
        public void run() {
            if (grabadora != null) {
                long ms = SystemClock.elapsedRealtime() - inicioGrabacion;
                binding.txtCrono.setText(mmss(ms));
                binding.barraNivel.setProgress(grabadora.getMaxAmplitude());
                handler.postDelayed(this, 100);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnGrabar.setOnClickListener(v -> {
            if (grabadora == null) comprobarPermiso();
            else pararGrabacion();
        });
        binding.btnEscuchar.setOnClickListener(v -> escucharUltima());
    }

    private void comprobarPermiso() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED) {
            empezarGrabacion();
        } else if (shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.permiso_titulo)
                    .setMessage(R.string.permiso_explicacion)
                    .setPositiveButton(R.string.aceptar, (d, w) -> pedirPermiso.launch(Manifest.permission.RECORD_AUDIO))
                    .setNegativeButton(R.string.cancelar, null)
                    .show();
        } else {
            pedirPermiso.launch(Manifest.permission.RECORD_AUDIO);
        }
    }

    @SuppressWarnings("deprecation")
    private void empezarGrabacion() {
        pararReproductor();
        File carpeta = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        String fecha = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        archivoActual = new File(carpeta, "nota_" + fecha + ".m4a");

        grabadora = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                ? new MediaRecorder(this) : new MediaRecorder();
        try {
            grabadora.setAudioSource(MediaRecorder.AudioSource.MIC);
            grabadora.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            grabadora.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            grabadora.setOutputFile(archivoActual.getAbsolutePath());
            grabadora.prepare();
            grabadora.start();
        } catch (IOException | RuntimeException e) {
            Log.e(TAG, "No se pudo empezar a grabar", e);
            grabadora.release();
            grabadora = null;
            archivoActual.delete();
            binding.txtEstado.setText(R.string.error_grabar);
            return;
        }

        inicioGrabacion = SystemClock.elapsedRealtime();
        binding.btnGrabar.setText(R.string.parar);
        binding.btnEscuchar.setEnabled(false);
        binding.txtEstado.setText(R.string.grabando);
        handler.post(medidor);
        Log.d(TAG, "Grabando en " + archivoActual.getAbsolutePath());
    }

    private void pararGrabacion() {
        if (grabadora == null) return;
        handler.removeCallbacks(medidor);
        long duracion = SystemClock.elapsedRealtime() - inicioGrabacion;
        boolean valida = true;
        try {
            grabadora.stop();
        } catch (RuntimeException e) {
            Log.w(TAG, "stop() ha fallado: grabación demasiado corta", e);
            valida = false;
        }
        grabadora.release();
        grabadora = null;

        if (duracion < 1000) valida = false;

        binding.btnGrabar.setText(R.string.grabar);
        binding.barraNivel.setProgress(0);

        if (valida) {
            ultimaNota = archivoActual;
            long kb = ultimaNota.length() / 1024;
            binding.txtEstado.setText(getString(R.string.nota_guardada, ultimaNota.getName(), kb));
            Log.d(TAG, "Nota guardada en " + ultimaNota.getAbsolutePath() + " (" + kb + " KB)");
        } else {
            archivoActual.delete();
            binding.txtCrono.setText(R.string.crono_inicial);
            binding.txtEstado.setText(R.string.demasiado_corta);
            Toast.makeText(this, R.string.demasiado_corta, Toast.LENGTH_SHORT).show();
        }
        binding.btnEscuchar.setEnabled(ultimaNota != null);
    }

    private void escucharUltima() {
        if (ultimaNota == null || !ultimaNota.exists()) {
            Toast.makeText(this, R.string.sin_notas, Toast.LENGTH_SHORT).show();
            return;
        }
        pararReproductor();
        reproductor = new MediaPlayer();
        try {
            reproductor.setDataSource(ultimaNota.getAbsolutePath());
            reproductor.prepare();
            reproductor.setOnCompletionListener(mp -> pararReproductor());
            reproductor.start();
            binding.txtEstado.setText(getString(R.string.reproduciendo, ultimaNota.getName()));
        } catch (IOException e) {
            Log.e(TAG, "No se pudo reproducir la nota", e);
            Toast.makeText(this, R.string.error_escuchar, Toast.LENGTH_SHORT).show();
            pararReproductor();
        }
    }

    private void pararReproductor() {
        if (reproductor != null) {
            reproductor.release();
            reproductor = null;
        }
    }

    private static String mmss(long ms) {
        return String.format(Locale.getDefault(), "%d:%02d", ms / 60000, ms / 1000 % 60);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (grabadora != null) pararGrabacion();
        pararReproductor();
    }
}
