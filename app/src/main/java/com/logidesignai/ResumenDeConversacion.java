package com.logidesignai;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ResumenDeConversacion {

    private long id;
    private String titulo;
    private long marcaDeTiempo;
    private String nicho;
    private String ultimoMensaje;

    public ResumenDeConversacion(long id, String titulo, long marcaDeTiempo, String nicho, String ultimoMensaje) {
        this.id = id;
        this.titulo = titulo;
        this.marcaDeTiempo = marcaDeTiempo;
        this.nicho = nicho;
        this.ultimoMensaje = ultimoMensaje;
    }

    public long obtenerId() {
        return id;
    }

    public void asignarId(long id) {
        this.id = id;
    }

    public String obtenerTitulo() {
        return titulo != null && !titulo.isEmpty() ? titulo : "Nueva conversacion";
    }

    public void asignarTitulo(String titulo) {
        this.titulo = titulo;
    }

    public long obtenerMarcaDeTiempo() {
        return marcaDeTiempo;
    }

    public void asignarMarcaDeTiempo(long marcaDeTiempo) {
        this.marcaDeTiempo = marcaDeTiempo;
    }

    public String obtenerNicho() {
        return nicho;
    }

    public void asignarNicho(String nicho) {
        this.nicho = nicho;
    }

    public String obtenerUltimoMensaje() {
        return ultimoMensaje;
    }

    public void asignarUltimoMensaje(String ultimoMensaje) {
        this.ultimoMensaje = ultimoMensaje;
    }

    public String formatearTiempoRelativo() {
        if (marcaDeTiempo <= 0) return "";

        long ahora = System.currentTimeMillis();
        long diferencia = ahora - marcaDeTiempo;
        if (diferencia < 0) diferencia = 0;

        long minutos = diferencia / (60 * 1000);
        long horas = diferencia / (60 * 60 * 1000);
        long dias = diferencia / (24 * 60 * 60 * 1000);

        if (minutos < 1) {
            return "Ahora";
        } else if (minutos < 60) {
            return "Hace " + minutos + " min";
        } else if (horas < 24) {
            return "Hace " + horas + (horas == 1 ? " hora" : " horas");
        } else if (dias == 1) {
            return "Ayer";
        } else if (dias < 7) {
            return "Hace " + dias + " dias";
        } else {
            SimpleDateFormat formatoDeFecha = new SimpleDateFormat("d MMM yyyy", new Locale("es", "ES"));
            return formatoDeFecha.format(new Date(marcaDeTiempo));
        }
    }
}
