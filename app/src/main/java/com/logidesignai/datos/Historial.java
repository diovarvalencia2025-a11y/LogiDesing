package com.logidesignai.datos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.logidesignai.MensajeDeChat;
import com.logidesignai.ResumenDeConversacion;

import java.util.ArrayList;
import java.util.List;

public class Historial {

    private final BaseDeDatosLocal ayudanteDeBaseDeDatos;

    public Historial(Context contexto) {
        this.ayudanteDeBaseDeDatos = new BaseDeDatosLocal(contexto);
    }

    // Gestion de conversaciones
    public long crearConversacion(String titulo, String nicho) {
        SQLiteDatabase baseDeDatos = ayudanteDeBaseDeDatos.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_TITULO, (titulo != null && !titulo.isEmpty()) ? titulo : "Nueva conversacion");
        valores.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_FECHA, System.currentTimeMillis());
        valores.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_NICHO, nicho);
        valores.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_WEB_LISTA, 0);

        long id = baseDeDatos.insert(EstructuraDeBaseDeDatos.TablaConversaciones.NOMBRE_TABLA, null, valores);
        baseDeDatos.close();
        return id;
    }

    public void actualizarConversacion(long id, String titulo, String nicho, String nombre, String telefono, String direccion, String servicios, boolean webLista) {
        SQLiteDatabase baseDeDatos = ayudanteDeBaseDeDatos.getWritableDatabase();
        ContentValues valores = new ContentValues();
        if (titulo != null && !titulo.isEmpty()) {
            valores.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_TITULO, titulo);
        }
        if (nicho != null) valores.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_NICHO, nicho);
        if (nombre != null) valores.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_NOMBRE, nombre);
        if (telefono != null) valores.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_TELEFONO, telefono);
        if (direccion != null) valores.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_DIRECCION, direccion);
        if (servicios != null) valores.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_SERVICIOS, servicios);
        valores.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_WEB_LISTA, webLista ? 1 : 0);
        valores.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_FECHA, System.currentTimeMillis());

        baseDeDatos.update(EstructuraDeBaseDeDatos.TablaConversaciones.NOMBRE_TABLA, valores, EstructuraDeBaseDeDatos.TablaConversaciones._ID + " = ?", new String[]{String.valueOf(id)});
        baseDeDatos.close();
    }

    public void actualizarTitulo(long id, String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) return;
        SQLiteDatabase baseDeDatos = ayudanteDeBaseDeDatos.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_TITULO, titulo.trim());
        baseDeDatos.update(EstructuraDeBaseDeDatos.TablaConversaciones.NOMBRE_TABLA, valores, EstructuraDeBaseDeDatos.TablaConversaciones._ID + " = ?", new String[]{String.valueOf(id)});
        baseDeDatos.close();
    }

    public void actualizarFechaDeConversacion(long id) {
        SQLiteDatabase baseDeDatos = ayudanteDeBaseDeDatos.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_FECHA, System.currentTimeMillis());
        baseDeDatos.update(EstructuraDeBaseDeDatos.TablaConversaciones.NOMBRE_TABLA, valores, EstructuraDeBaseDeDatos.TablaConversaciones._ID + " = ?", new String[]{String.valueOf(id)});
        baseDeDatos.close();
    }

    public List<ResumenDeConversacion> obtenerConversaciones(String filtro) {
        List<ResumenDeConversacion> lista = new ArrayList<>();
        SQLiteDatabase baseDeDatos = ayudanteDeBaseDeDatos.getReadableDatabase();

        String condicion = null;
        String[] argumentosDeCondicion = null;
        if (filtro != null && !filtro.trim().isEmpty()) {
            condicion = EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_TITULO + " LIKE ?";
            argumentosDeCondicion = new String[]{"%" + filtro.trim() + "%"};
        }

        String orden = EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_FECHA + " DESC, " + EstructuraDeBaseDeDatos.TablaConversaciones._ID + " DESC";

        Cursor cursor = baseDeDatos.query(
                EstructuraDeBaseDeDatos.TablaConversaciones.NOMBRE_TABLA,
                null,
                condicion,
                argumentosDeCondicion,
                null,
                null,
                orden
        );

        if (cursor != null) {
            int indiceId = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaConversaciones._ID);
            int indiceTitulo = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_TITULO);
            int indiceFecha = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_FECHA);
            int indiceNicho = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_NICHO);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(indiceId);
                String titulo = cursor.getString(indiceTitulo);
                long fecha = cursor.getLong(indiceFecha);
                String nicho = cursor.getString(indiceNicho);

                // Obtener el ultimo mensaje de la conversacion para previsualizar si se desea
                lista.add(new ResumenDeConversacion(id, titulo, fecha, nicho, ""));
            }
            cursor.close();
        }
        baseDeDatos.close();
        return lista;
    }

    public ResumenDeConversacion obtenerConversacion(long id) {
        SQLiteDatabase baseDeDatos = ayudanteDeBaseDeDatos.getReadableDatabase();
        ResumenDeConversacion item = null;

        Cursor cursor = baseDeDatos.query(
                EstructuraDeBaseDeDatos.TablaConversaciones.NOMBRE_TABLA,
                null,
                EstructuraDeBaseDeDatos.TablaConversaciones._ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int indiceTitulo = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_TITULO);
                int indiceFecha = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_FECHA);
                int indiceNicho = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_NICHO);

                String titulo = cursor.getString(indiceTitulo);
                long fecha = cursor.getLong(indiceFecha);
                String nicho = cursor.getString(indiceNicho);

                item = new ResumenDeConversacion(id, titulo, fecha, nicho, "");
            }
            cursor.close();
        }
        baseDeDatos.close();
        return item;
    }

    public void borrarConversacion(long conversacionId) {
        SQLiteDatabase baseDeDatos = ayudanteDeBaseDeDatos.getWritableDatabase();
        baseDeDatos.delete(EstructuraDeBaseDeDatos.TablaMensajes.NOMBRE_TABLA, EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_CONVERSACION_ID + " = ?", new String[]{String.valueOf(conversacionId)});
        baseDeDatos.delete(EstructuraDeBaseDeDatos.TablaConversaciones.NOMBRE_TABLA, EstructuraDeBaseDeDatos.TablaConversaciones._ID + " = ?", new String[]{String.valueOf(conversacionId)});
        baseDeDatos.close();
    }

    // Gestion de mensajes
    public long insertarMensaje(long conversacionId, MensajeDeChat mensaje) {
        if (conversacionId <= 0) {
            String primerTitulo = (mensaje.obtenerTexto() != null && mensaje.obtenerTexto().length() > 30)
                    ? mensaje.obtenerTexto().substring(0, 30) + "..."
                    : mensaje.obtenerTexto();
            conversacionId = crearConversacion(primerTitulo, mensaje.obtenerNicho());
        }

        SQLiteDatabase baseDeDatos = ayudanteDeBaseDeDatos.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_CONVERSACION_ID, conversacionId);
        valores.put(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_TEXTO, mensaje.obtenerTexto());
        valores.put(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_TIPO, mensaje.obtenerTipo());
        valores.put(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_FECHA, System.currentTimeMillis());
        valores.put(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_WEB_LISTA, mensaje.estaListaLaWeb() ? 1 : 0);
        valores.put(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_NICHO, mensaje.obtenerNicho());
        valores.put(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_NOMBRE, mensaje.obtenerNombreDelNegocio());
        valores.put(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_TELEFONO, mensaje.obtenerTelefono());
        valores.put(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_DIRECCION, mensaje.obtenerDireccion());
        valores.put(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_SERVICIOS, mensaje.obtenerServicios());

        long nuevoId = baseDeDatos.insert(EstructuraDeBaseDeDatos.TablaMensajes.NOMBRE_TABLA, null, valores);

        // Actualizar fecha de la conversacion
        ContentValues datosActualizadosDeConversacion = new ContentValues();
        datosActualizadosDeConversacion.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_FECHA, System.currentTimeMillis());
        if (mensaje.estaListaLaWeb()) {
            datosActualizadosDeConversacion.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_WEB_LISTA, 1);
            if (mensaje.obtenerNicho() != null) datosActualizadosDeConversacion.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_NICHO, mensaje.obtenerNicho());
            if (mensaje.obtenerNombreDelNegocio() != null) {
                datosActualizadosDeConversacion.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_NOMBRE, mensaje.obtenerNombreDelNegocio());
                datosActualizadosDeConversacion.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_TITULO, "Web: " + mensaje.obtenerNombreDelNegocio());
            }
            if (mensaje.obtenerTelefono() != null) datosActualizadosDeConversacion.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_TELEFONO, mensaje.obtenerTelefono());
            if (mensaje.obtenerDireccion() != null) datosActualizadosDeConversacion.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_DIRECCION, mensaje.obtenerDireccion());
            if (mensaje.obtenerServicios() != null) datosActualizadosDeConversacion.put(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_SERVICIOS, mensaje.obtenerServicios());
        }
        baseDeDatos.update(EstructuraDeBaseDeDatos.TablaConversaciones.NOMBRE_TABLA, datosActualizadosDeConversacion, EstructuraDeBaseDeDatos.TablaConversaciones._ID + " = ?", new String[]{String.valueOf(conversacionId)});

        baseDeDatos.close();
        return nuevoId;
    }

    public List<MensajeDeChat> obtenerMensajesPorConversacion(long conversacionId) {
        List<MensajeDeChat> lista = new ArrayList<>();
        SQLiteDatabase baseDeDatos = ayudanteDeBaseDeDatos.getReadableDatabase();

        Cursor cursor = baseDeDatos.query(
                EstructuraDeBaseDeDatos.TablaMensajes.NOMBRE_TABLA,
                null,
                EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_CONVERSACION_ID + " = ?",
                new String[]{String.valueOf(conversacionId)},
                null,
                null,
                EstructuraDeBaseDeDatos.TablaMensajes._ID + " ASC"
        );

        if (cursor != null) {
            int indiceId = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaMensajes._ID);
            int indiceTexto = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_TEXTO);
            int indiceTipo = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_TIPO);
            int indiceFecha = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_FECHA);
            int indiceWebLista = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_WEB_LISTA);
            int indiceNicho = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_NICHO);
            int indiceNombre = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_NOMBRE);
            int indiceTelefono = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_TELEFONO);
            int indiceDireccion = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_DIRECCION);
            int indiceServicios = cursor.getColumnIndexOrThrow(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_SERVICIOS);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(indiceId);
                String texto = cursor.getString(indiceTexto);
                int tipo = cursor.getInt(indiceTipo);
                long fecha = cursor.getLong(indiceFecha);
                boolean webLista = cursor.getInt(indiceWebLista) == 1;
                String nicho = cursor.getString(indiceNicho);
                String nombre = cursor.getString(indiceNombre);
                String telefono = cursor.getString(indiceTelefono);
                String direccion = cursor.getString(indiceDireccion);
                String servicios = cursor.getString(indiceServicios);

                MensajeDeChat mensajeGuardado = new MensajeDeChat(conversacionId, texto, tipo);
                mensajeGuardado.asignarId(id);
                mensajeGuardado.asignarMarcaDeTiempo(fecha);
                mensajeGuardado.marcarWebLista(webLista);
                mensajeGuardado.asignarNicho(nicho);
                mensajeGuardado.asignarNombreDelNegocio(nombre);
                mensajeGuardado.asignarTelefono(telefono);
                mensajeGuardado.asignarDireccion(direccion);
                mensajeGuardado.asignarServicios(servicios);

                lista.add(mensajeGuardado);
            }
            cursor.close();
        }
        baseDeDatos.close();
        return lista;
    }

    public long obtenerUltimaConversacionId() {
        SQLiteDatabase baseDeDatos = ayudanteDeBaseDeDatos.getReadableDatabase();
        long id = -1;
        Cursor cursor = baseDeDatos.query(
                EstructuraDeBaseDeDatos.TablaConversaciones.NOMBRE_TABLA,
                new String[]{EstructuraDeBaseDeDatos.TablaConversaciones._ID},
                null,
                null,
                null,
                null,
                EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_FECHA + " DESC, " + EstructuraDeBaseDeDatos.TablaConversaciones._ID + " DESC",
                "1"
        );
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                id = cursor.getLong(0);
            }
            cursor.close();
        }
        baseDeDatos.close();
        return id;
    }

    // Metodos de compatibilidad
    public long insertarMensaje(MensajeDeChat mensaje) {
        long idDeConversacion = mensaje.obtenerIdDeConversacion();
        if (idDeConversacion <= 0) {
            idDeConversacion = obtenerUltimaConversacionId();
            if (idDeConversacion <= 0) {
                String tit = (mensaje.obtenerTexto() != null && mensaje.obtenerTexto().length() > 25)
                        ? mensaje.obtenerTexto().substring(0, 25) + "..."
                        : mensaje.obtenerTexto();
                idDeConversacion = crearConversacion(tit, mensaje.obtenerNicho());
            }
            mensaje.asignarIdDeConversacion(idDeConversacion);
        }
        return insertarMensaje(idDeConversacion, mensaje);
    }

    public List<MensajeDeChat> obtenerHistorial() {
        long idDeUltimaConversacion = obtenerUltimaConversacionId();
        if (idDeUltimaConversacion > 0) {
            return obtenerMensajesPorConversacion(idDeUltimaConversacion);
        }
        return new ArrayList<>();
    }

    public int borrarHistorial() {
        SQLiteDatabase baseDeDatos = ayudanteDeBaseDeDatos.getWritableDatabase();
        int f1 = baseDeDatos.delete(EstructuraDeBaseDeDatos.TablaMensajes.NOMBRE_TABLA, null, null);
        int f2 = baseDeDatos.delete(EstructuraDeBaseDeDatos.TablaConversaciones.NOMBRE_TABLA, null, null);
        baseDeDatos.close();
        return f1 + f2;
    }
}
