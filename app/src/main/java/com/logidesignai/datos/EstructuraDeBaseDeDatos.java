package com.logidesignai.datos;

import android.provider.BaseColumns;

public final class EstructuraDeBaseDeDatos {

    private EstructuraDeBaseDeDatos() {}

    // Tabla 1: Conversaciones (Sesiones de chat independientes)
    public static class TablaConversaciones implements BaseColumns {
        public static final String NOMBRE_TABLA = "Conversaciones";
        public static final String COLUMNA_TITULO = "titulo";
        public static final String COLUMNA_FECHA = "fecha";
        public static final String COLUMNA_NICHO = "nicho";
        public static final String COLUMNA_NOMBRE = "nombre";
        public static final String COLUMNA_TELEFONO = "telefono";
        public static final String COLUMNA_DIRECCION = "direccion";
        public static final String COLUMNA_SERVICIOS = "servicios";
        public static final String COLUMNA_WEB_LISTA = "is_web_ready";
    }

    // Tabla 2: Mensajes (Burbujas asociadas a una conversacion especifica)
    public static class TablaMensajes implements BaseColumns {
        public static final String NOMBRE_TABLA = "Mensajes";
        public static final String COLUMNA_CONVERSACION_ID = "conversacion_id";
        public static final String COLUMNA_TEXTO = "texto";
        public static final String COLUMNA_TIPO = "tipo";
        public static final String COLUMNA_FECHA = "fecha";
        public static final String COLUMNA_WEB_LISTA = "is_web_ready";
        public static final String COLUMNA_NICHO = "nicho";
        public static final String COLUMNA_NOMBRE = "nombre";
        public static final String COLUMNA_TELEFONO = "telefono";
        public static final String COLUMNA_DIRECCION = "direccion";
        public static final String COLUMNA_SERVICIOS = "servicios";
    }

    // Compatibilidad con la tabla anterior
    public static class TablaHistorial implements BaseColumns {
        public static final String NOMBRE_TABLA = "Historial";
        public static final String COLUMNA_TEXTO = "texto";
        public static final String COLUMNA_TIPO = "tipo";
        public static final String COLUMNA_FECHA = "fecha";
    }

    public static final String SQL_CREAR_CONVERSACIONES =
            "CREATE TABLE " + TablaConversaciones.NOMBRE_TABLA + " (" +
                    TablaConversaciones._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    TablaConversaciones.COLUMNA_TITULO + " TEXT NOT NULL, " +
                    TablaConversaciones.COLUMNA_FECHA + " INTEGER NOT NULL, " +
                    TablaConversaciones.COLUMNA_NICHO + " TEXT, " +
                    TablaConversaciones.COLUMNA_NOMBRE + " TEXT, " +
                    TablaConversaciones.COLUMNA_TELEFONO + " TEXT, " +
                    TablaConversaciones.COLUMNA_DIRECCION + " TEXT, " +
                    TablaConversaciones.COLUMNA_SERVICIOS + " TEXT, " +
                    TablaConversaciones.COLUMNA_WEB_LISTA + " INTEGER DEFAULT 0)";

    public static final String SQL_CREAR_MENSAJES =
            "CREATE TABLE " + TablaMensajes.NOMBRE_TABLA + " (" +
                    TablaMensajes._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    TablaMensajes.COLUMNA_CONVERSACION_ID + " INTEGER NOT NULL, " +
                    TablaMensajes.COLUMNA_TEXTO + " TEXT NOT NULL, " +
                    TablaMensajes.COLUMNA_TIPO + " INTEGER NOT NULL, " +
                    TablaMensajes.COLUMNA_FECHA + " INTEGER NOT NULL, " +
                    TablaMensajes.COLUMNA_WEB_LISTA + " INTEGER DEFAULT 0, " +
                    TablaMensajes.COLUMNA_NICHO + " TEXT, " +
                    TablaMensajes.COLUMNA_NOMBRE + " TEXT, " +
                    TablaMensajes.COLUMNA_TELEFONO + " TEXT, " +
                    TablaMensajes.COLUMNA_DIRECCION + " TEXT, " +
                    TablaMensajes.COLUMNA_SERVICIOS + " TEXT)";

    public static final String SQL_CREAR_TABLAS = SQL_CREAR_CONVERSACIONES + "; " + SQL_CREAR_MENSAJES;

    public static final String SQL_ELIMINAR_TABLAS =
            "DROP TABLE IF EXISTS " + TablaMensajes.NOMBRE_TABLA + "; " +
            "DROP TABLE IF EXISTS " + TablaConversaciones.NOMBRE_TABLA + "; " +
            "DROP TABLE IF EXISTS " + TablaHistorial.NOMBRE_TABLA;
}
