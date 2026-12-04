package com.logidesignai;

import android.content.Context;
import android.util.Log;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class GestorPlantillas {

    private static final String ETIQUETA = "GestorPlantillas";

    // Cargar archivo HTML desde assets
    public static String cargarPlantilla(Context contexto, String ruta) {
        // Validar datos de entrada
        if (contexto == null || ruta == null || ruta.trim().isEmpty()) {
            return "";
        }

        StringBuilder contenido = new StringBuilder();

        try {
            // Abrir flujo del recurso
            InputStream entrada = contexto.getAssets().open(ruta.trim());
            BufferedReader lector = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8));

            // Leer archivo linea a linea
            String linea;
            while ((linea = lector.readLine()) != null) {
                contenido.append(linea).append("\n");
            }

            // Cerrar lector y flujo
            lector.close();
            entrada.close();
        } catch (Exception e) {
            // Registrar advertencia si falta archivo
            Log.w(ETIQUETA, "No se pudo cargar la plantilla: " + ruta);
            return "";
        }

        return contenido.toString();
    }

    // Obtener plantilla base del nicho
    public static String cargarPlantillaNicho(Context contexto, String carpetaNicho) {
        // Cargar ruta del nicho indicado
        String carpeta = "restaurantes".equals(carpetaNicho) ? "burdina" : carpetaNicho;
        String ruta = "templates/" + carpeta + "/index.html";
        String html = cargarPlantilla(contexto, ruta);

        // Usar la plantilla predeterminada
        if (html.isEmpty()) {
            html = cargarPlantilla(contexto, "templates/burdina/index.html");
        }

        return html;
    }

    // Cargar bloque HTML de servicios
    public static String cargarPlantillaServicios(Context contexto, String carpetaNicho) {
        // Buscar plantilla especifica del servicio
        String ruta = "templates/servicios/servicios_" + carpetaNicho + ".html";
        String html = cargarPlantilla(contexto, ruta);

        // Usar la plantilla de servicios general
        if (html.isEmpty()) {
            html = cargarPlantilla(contexto, "templates/servicios/servicios_restaurantes.html");
        }

        return html;
    }
}
