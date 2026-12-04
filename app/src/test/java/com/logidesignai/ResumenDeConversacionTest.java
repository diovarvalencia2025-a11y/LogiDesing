package com.logidesignai;

import org.junit.Test;

import static org.junit.Assert.*;

public class ResumenDeConversacionTest {

    @Test
    public void verificarDatosDeConversacion() {
        long now = System.currentTimeMillis();
        ResumenDeConversacion item = new ResumenDeConversacion(10L, "Web para Taller", now, "taller", "Último mensaje recibido");

        assertEquals(10L, item.obtenerId());
        assertEquals("Web para Taller", item.obtenerTitulo());
        assertEquals(now, item.obtenerMarcaDeTiempo());
        assertEquals("taller", item.obtenerNicho());
        assertEquals("Último mensaje recibido", item.obtenerUltimoMensaje());
    }

    @Test
    public void testTiempoRelativoAhora() {
        long now = System.currentTimeMillis();
        ResumenDeConversacion item = new ResumenDeConversacion(1L, "Conversación", now - 10000, "restaurantes", "Hola"); // 10 segundos atrás
        assertEquals("Ahora", item.formatearTiempoRelativo());
    }

    @Test
    public void testTiempoRelativoMinutos() {
        long now = System.currentTimeMillis();
        ResumenDeConversacion item = new ResumenDeConversacion(2L, "Conversación", now - (15 * 60 * 1000), "reformas", "Mensaje"); // 15 minutos atrás
        assertEquals("Hace 15 min", item.formatearTiempoRelativo());
    }

    @Test
    public void testTiempoRelativoHoras() {
        long now = System.currentTimeMillis();
        ResumenDeConversacion item1 = new ResumenDeConversacion(3L, "Conversación", now - (60 * 60 * 1000), "abogados", "Mensaje"); // 1 hora atrás
        assertEquals("Hace 1 hora", item1.formatearTiempoRelativo());

        ResumenDeConversacion item3 = new ResumenDeConversacion(4L, "Conversación", now - (3 * 60 * 60 * 1000), "abogados", "Mensaje"); // 3 horas atrás
        assertEquals("Hace 3 horas", item3.formatearTiempoRelativo());
    }

    @Test
    public void testTiempoRelativoDias() {
        long now = System.currentTimeMillis();
        ResumenDeConversacion itemAyer = new ResumenDeConversacion(5L, "Conversación", now - (24 * 60 * 60 * 1000), "veterinaria", "Mensaje");
        assertEquals("Ayer", itemAyer.formatearTiempoRelativo());

        ResumenDeConversacion itemDias = new ResumenDeConversacion(6L, "Conversación", now - (4 * 24 * 60 * 60 * 1000), "veterinaria", "Mensaje");
        assertTrue(itemDias.formatearTiempoRelativo().equals("Hace 4 días") || itemDias.formatearTiempoRelativo().equals("Hace 4 dias"));
    }

    @Test
    public void verificarMarcaDeTiempoInvalida() {
        ResumenDeConversacion itemCero = new ResumenDeConversacion(7L, "Conversación", 0, "dental", "Mensaje");
        assertEquals("", itemCero.formatearTiempoRelativo());
    }
}
