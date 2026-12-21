package es.prometeo.pmdm.ud3.p2;

// Una canción de la lista: su título y su archivo de res/raw
public class Pista {

    final String titulo;   // el nombre que se ve en pantalla
    final int resId;       // el archivo: R.raw.pista1, R.raw.pista2...

    Pista(String titulo, int resId) {
        this.titulo = titulo;
        this.resId = resId;
    }
}