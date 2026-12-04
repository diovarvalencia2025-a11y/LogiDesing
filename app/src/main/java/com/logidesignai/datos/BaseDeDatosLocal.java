package com.logidesignai.datos;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BaseDeDatosLocal extends SQLiteOpenHelper {

    public static final int VERSION_DE_BASE_DE_DATOS = 2;
    public static final String NOMBRE_DE_BASE_DE_DATOS = "BD_LogiDesignAI.db";

    public BaseDeDatosLocal(Context contexto) {
        super(contexto, NOMBRE_DE_BASE_DE_DATOS, null, VERSION_DE_BASE_DE_DATOS);
    }

    @Override
    public void onCreate(SQLiteDatabase baseDeDatos) {
        baseDeDatos.execSQL(EstructuraDeBaseDeDatos.SQL_CREAR_CONVERSACIONES);
        baseDeDatos.execSQL(EstructuraDeBaseDeDatos.SQL_CREAR_MENSAJES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase baseDeDatos, int versionAnterior, int versionNueva) {
        baseDeDatos.execSQL("DROP TABLE IF EXISTS " + EstructuraDeBaseDeDatos.TablaMensajes.NOMBRE_TABLA);
        baseDeDatos.execSQL("DROP TABLE IF EXISTS " + EstructuraDeBaseDeDatos.TablaConversaciones.NOMBRE_TABLA);
        baseDeDatos.execSQL("DROP TABLE IF EXISTS " + EstructuraDeBaseDeDatos.TablaHistorial.NOMBRE_TABLA);
        onCreate(baseDeDatos);
    }

    @Override
    public void onDowngrade(SQLiteDatabase baseDeDatos, int versionAnterior, int versionNueva) {
        onUpgrade(baseDeDatos, versionAnterior, versionNueva);
    }
}
