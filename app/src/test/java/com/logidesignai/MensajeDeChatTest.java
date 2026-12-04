package com.logidesignai;

import org.junit.Test;

import static org.junit.Assert.*;

public class MensajeDeChatTest {

    @Test
    public void testCreacionMensajeUsuario() {
        MensajeDeChat msg = new MensajeDeChat("Hola, quiero una web", MensajeDeChat.TIPO_USUARIO);
        assertEquals("Hola, quiero una web", msg.obtenerTexto());
        assertEquals(MensajeDeChat.TIPO_USUARIO, msg.obtenerTipo());
        assertTrue(msg.obtenerMarcaDeTiempo() > 0);
        assertFalse(msg.estaListaLaWeb());
    }

    @Test
    public void testCreacionMensajeIAConConversacion() {
        MensajeDeChat msg = new MensajeDeChat(42L, "¡Por supuesto! ¿Para qué tipo de negocio?", MensajeDeChat.TIPO_IA);
        assertEquals(42L, msg.obtenerIdDeConversacion());
        assertEquals("¡Por supuesto! ¿Para qué tipo de negocio?", msg.obtenerTexto());
        assertEquals(MensajeDeChat.TIPO_IA, msg.obtenerTipo());
    }

    @Test
    public void verificarDatosDeWebLista() {
        MensajeDeChat msg = new MensajeDeChat("Tu web está lista", MensajeDeChat.TIPO_IA);
        msg.marcarWebLista(true);
        msg.asignarNicho("restaurantes");
        msg.asignarNombreDelNegocio("Restaurante Bilbao");
        msg.asignarTelefono("+34 600 123 456");
        msg.asignarDireccion("Calle Hurtado de Amézaga 12");
        msg.asignarServicios("Pintxos, Paella, Carnes");

        assertTrue(msg.estaListaLaWeb());
        assertEquals("restaurantes", msg.obtenerNicho());
        assertEquals("Restaurante Bilbao", msg.obtenerNombreDelNegocio());
        assertEquals("+34 600 123 456", msg.obtenerTelefono());
        assertEquals("Calle Hurtado de Amézaga 12", msg.obtenerDireccion());
        assertEquals("Pintxos, Paella, Carnes", msg.obtenerServicios());
    }

    @Test
    public void verificarAsignacionDeIdentificadores() {
        MensajeDeChat msg = new MensajeDeChat("Texto", MensajeDeChat.TIPO_USUARIO);
        msg.asignarId(101L);
        msg.asignarIdDeConversacion(55L);
        long fixedTime = 1729450000000L;
        msg.asignarMarcaDeTiempo(fixedTime);

        assertEquals(101L, msg.obtenerId());
        assertEquals(55L, msg.obtenerIdDeConversacion());
        assertEquals(fixedTime, msg.obtenerMarcaDeTiempo());
    }
}
