package es.prometeo.pmdm.ud3.e5;

import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import es.prometeo.pmdm.ud3.e5.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "E5";
    private static final int LADO_MAXIMO = 1080;

    private ActivityMainBinding binding;
    private Bitmap base;
    private Bitmap editada;

    private boolean gris = false;
    private int brillo = 0;
    private float contraste = 1f;
    private int calidad = 80;

    private final ActivityResultLauncher<PickVisualMediaRequest> elegirFoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) cargarDesdeUri(uri);
                else Log.d(TAG, "No se eligió ninguna foto");
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        cargarDesdeRecurso();

        binding.btnElegir.setOnClickListener(v -> elegirFoto.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));

        binding.btnRotar.setOnClickListener(v -> {
            base = rotar(base, 90f);
            aplicar();
        });

        binding.swGris.setOnCheckedChangeListener((boton, activado) -> {
            gris = activado;
            aplicar();
        });

        binding.seekBrillo.setOnSeekBarChangeListener(new CambioBarra() {
            @Override
            public void onProgressChanged(SeekBar sb, int progreso, boolean fromUser) {
                brillo = progreso - 100;
                aplicar();
            }
        });

        binding.seekContraste.setOnSeekBarChangeListener(new CambioBarra() {
            @Override
            public void onProgressChanged(SeekBar sb, int progreso, boolean fromUser) {
                contraste = 0.5f + progreso / 100f;
                aplicar();
            }
        });

        binding.seekCalidad.setOnSeekBarChangeListener(new CambioBarra() {
            @Override
            public void onProgressChanged(SeekBar sb, int progreso, boolean fromUser) {
                calidad = 5 + progreso;
                binding.txtCalidad.setText(getString(R.string.calidad, calidad));
            }
        });

        binding.btnComparar.setOnClickListener(v -> comparar());
        binding.btnGuardar.setOnClickListener(v -> guardarEnGaleria());

        calidad = 5 + binding.seekCalidad.getProgress();
        binding.txtCalidad.setText(getString(R.string.calidad, calidad));
    }

    private void cargarDesdeRecurso() {
        BitmapFactory.Options opciones = new BitmapFactory.Options();
        opciones.inJustDecodeBounds = true;
        BitmapFactory.decodeResource(getResources(), R.drawable.paisaje, opciones);
        opciones.inSampleSize = muestreo(opciones.outWidth, opciones.outHeight);
        Log.d(TAG, "paisaje.jpg: " + opciones.outWidth + "x" + opciones.outHeight + " · inSampleSize = " + opciones.inSampleSize);
        opciones.inJustDecodeBounds = false;
        mostrarNueva(BitmapFactory.decodeResource(getResources(), R.drawable.paisaje, opciones));
    }

    private void cargarDesdeUri(Uri uri) {
        BitmapFactory.Options opciones = new BitmapFactory.Options();
        opciones.inJustDecodeBounds = true;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, opciones);
        } catch (IOException e) {
            Log.e(TAG, "No se pudo leer la foto", e);
            return;
        }
        opciones.inSampleSize = muestreo(opciones.outWidth, opciones.outHeight);
        Log.d(TAG, "Foto elegida: " + opciones.outWidth + "x" + opciones.outHeight + " · inSampleSize = " + opciones.inSampleSize);
        opciones.inJustDecodeBounds = false;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            Bitmap bmp = BitmapFactory.decodeStream(in, null, opciones);
            if (bmp != null) mostrarNueva(bmp);
        } catch (IOException e) {
            Log.e(TAG, "No se pudo decodificar la foto", e);
        }
    }

    private static int muestreo(int ancho, int alto) {
        int n = 1;
        while (Math.max(ancho, alto) / n >= LADO_MAXIMO) n *= 2;
        return n;
    }

    private void mostrarNueva(Bitmap bmp) {
        base = bmp;
        aplicar();
    }

    private void aplicar() {
        if (base == null) return;
        float t = (1f - contraste) * 128f + brillo;
        ColorMatrix m = new ColorMatrix(new float[]{
                contraste, 0f, 0f, 0f, t,
                0f, contraste, 0f, 0f, t,
                0f, 0f, contraste, 0f, t,
                0f, 0f, 0f, 1f, 0f});
        if (gris) {
            ColorMatrix g = new ColorMatrix();
            g.setSaturation(0f);
            m.postConcat(g);
        }
        editada = filtro(base, m);
        binding.img.setImageBitmap(editada);
        binding.txtInfo.setText(getString(R.string.info, editada.getWidth(), editada.getHeight(), editada.getByteCount() / 1024));
        binding.txtBrillo.setText(getString(R.string.brillo, brillo));
        binding.txtContraste.setText(getString(R.string.contraste, contraste));
    }

    private static Bitmap filtro(Bitmap src, ColorMatrix matriz) {
        Bitmap salida = Bitmap.createBitmap(src.getWidth(), src.getHeight(), Bitmap.Config.ARGB_8888);
        Paint pincel = new Paint();
        pincel.setColorFilter(new ColorMatrixColorFilter(matriz));
        new Canvas(salida).drawBitmap(src, 0f, 0f, pincel);
        return salida;
    }

    private static Bitmap rotar(Bitmap src, float grados) {
        Matrix m = new Matrix();
        m.postRotate(grados);
        return Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), m, true);
    }

    @SuppressWarnings("deprecation")
    private void comparar() {
        if (editada == null) return;
        Bitmap.CompressFormat webp = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP;
        Bitmap.CompressFormat[] formatos = {Bitmap.CompressFormat.JPEG, Bitmap.CompressFormat.PNG, webp};
        String[] nombres = {"JPEG", "PNG", "WebP"};

        StringBuilder informe = new StringBuilder("Calidad " + calidad + " · " + editada.getWidth() + "x" + editada.getHeight() + "\n");
        for (int i = 0; i < formatos.length; i++) {
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            long t0 = SystemClock.elapsedRealtime();
            editada.compress(formatos[i], calidad, salida);
            long ms = SystemClock.elapsedRealtime() - t0;
            informe.append(nombres[i]).append(": ").append(salida.size() / 1024)
                    .append(" KB en ").append(ms).append(" ms\n");
        }
        binding.txtComparar.setText(informe.toString().trim());
        Log.d(TAG, informe.toString());
    }

    private void guardarEnGaleria() {
        if (editada == null) return;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Toast.makeText(this, R.string.requiere_android10, Toast.LENGTH_SHORT).show();
            return;
        }
        String nombre = "UD3_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".jpg";
        ContentValues valores = new ContentValues();
        valores.put(MediaStore.Images.Media.DISPLAY_NAME, nombre);
        valores.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        valores.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/UD3");
        valores.put(MediaStore.Images.Media.IS_PENDING, 1);

        Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, valores);
        if (uri == null) {
            Toast.makeText(this, R.string.error_guardar, Toast.LENGTH_SHORT).show();
            return;
        }
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out == null) throw new IOException("Sin salida");
            editada.compress(Bitmap.CompressFormat.JPEG, calidad, out);
        } catch (IOException e) {
            Log.e(TAG, "No se pudo guardar", e);
            getContentResolver().delete(uri, null, null);
            Toast.makeText(this, R.string.error_guardar, Toast.LENGTH_SHORT).show();
            return;
        }
        valores.clear();
        valores.put(MediaStore.Images.Media.IS_PENDING, 0);
        getContentResolver().update(uri, valores, null, null);
        Toast.makeText(this, R.string.guardada, Toast.LENGTH_SHORT).show();
        Log.d(TAG, "Guardada en Pictures/UD3/" + nombre);
    }

    private abstract static class CambioBarra implements SeekBar.OnSeekBarChangeListener {
        @Override
        public void onStartTrackingTouch(SeekBar seekBar) { }

        @Override
        public void onStopTrackingTouch(SeekBar seekBar) { }
    }
}
