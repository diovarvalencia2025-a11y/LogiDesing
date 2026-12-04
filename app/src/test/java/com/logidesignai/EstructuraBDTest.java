package com.logidesignai;

import org.junit.Test;
import com.logidesignai.datos.EstructuraDeBaseDeDatos;

import static org.junit.Assert.*;

public class EstructuraBDTest {

    @Test
    public void testNombresDeTablas() {
        assertEquals("Conversaciones", EstructuraDeBaseDeDatos.TablaConversaciones.NOMBRE_TABLA);
        assertEquals("Mensajes", EstructuraDeBaseDeDatos.TablaMensajes.NOMBRE_TABLA);
        assertEquals("Historial", EstructuraDeBaseDeDatos.TablaHistorial.NOMBRE_TABLA);
    }

    @Test
    public void testColumnasConversacion() {
        assertEquals("titulo", EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_TITULO);
        assertEquals("fecha", EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_FECHA);
        assertEquals("nicho", EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_NICHO);
        assertEquals("nombre", EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_NOMBRE);
        assertEquals("telefono", EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_TELEFONO);
        assertEquals("direccion", EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_DIRECCION);
        assertEquals("servicios", EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_SERVICIOS);
        assertEquals("is_web_ready", EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_WEB_LISTA);
    }

    @Test
    public void testColumnasMensajes() {
        assertEquals("conversacion_id", EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_CONVERSACION_ID);
        assertEquals("texto", EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_TEXTO);
        assertEquals("tipo", EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_TIPO);
        assertEquals("fecha", EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_FECHA);
        assertEquals("is_web_ready", EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_WEB_LISTA);
        assertEquals("nicho", EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_NICHO);
        assertEquals("nombre", EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_NOMBRE);
        assertEquals("telefono", EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_TELEFONO);
        assertEquals("direccion", EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_DIRECCION);
        assertEquals("servicios", EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_SERVICIOS);
    }

    @Test
    public void testSentenciasSQLCreacionTablas() {
        String sqlConv = EstructuraDeBaseDeDatos.SQL_CREAR_CONVERSACIONES;
        assertNotNull(sqlConv);
        assertTrue(sqlConv.contains("CREATE TABLE " + EstructuraDeBaseDeDatos.TablaConversaciones.NOMBRE_TABLA));
        assertTrue(sqlConv.contains("INTEGER PRIMARY KEY AUTOINCREMENT"));
        assertTrue(sqlConv.contains(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_TITULO));
        assertTrue(sqlConv.contains(EstructuraDeBaseDeDatos.TablaConversaciones.COLUMNA_FECHA));

        String sqlMsg = EstructuraDeBaseDeDatos.SQL_CREAR_MENSAJES;
        assertNotNull(sqlMsg);
        assertTrue(sqlMsg.contains("CREATE TABLE " + EstructuraDeBaseDeDatos.TablaMensajes.NOMBRE_TABLA));
        assertTrue(sqlMsg.contains(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_CONVERSACION_ID));
        assertTrue(sqlMsg.contains(EstructuraDeBaseDeDatos.TablaMensajes.COLUMNA_TEXTO));
    }
}
