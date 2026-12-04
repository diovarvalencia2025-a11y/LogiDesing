package com.logidesignai;

import android.content.Context;

public class LectorDeRecursos {

    // Metodo de compatibilidad para leer assets
    public static String leerRecurso(Context contexto, String rutaDelArchivo) {
        // Delegar en el gestor de plantillas
        return GestorPlantillas.cargarPlantilla(contexto, rutaDelArchivo);
    }
}
