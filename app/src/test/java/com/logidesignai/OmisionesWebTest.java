package com.logidesignai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;

public class OmisionesWebTest {

    @Test
    public void detectaPreguntasOpcionalesSinDependerDelMotor() {
        assertEquals(OmisionesWeb.Campo.DIRECCION,
                OmisionesWeb.campoSolicitado("3. ¿Cuál es la dirección física o ciudad de tu negocio?"));
        assertEquals(OmisionesWeb.Campo.SERVICIOS,
                OmisionesWeb.campoSolicitado("Cuéntame un poco más. [PEDIR_SERVICIOS]"));
        assertEquals(OmisionesWeb.Campo.DIRECCION,
                OmisionesWeb.campoSolicitado("Indícame la ubicación de tu negocio."));
        assertNull(OmisionesWeb.campoSolicitado("¿Cuál es el nombre de tu negocio?"));
        String texto = OmisionesWeb.textoVisible("Puedes omitir este dato. [PEDIR_SERVICIOS]");
        assertFalse(texto.contains("[PEDIR_SERVICIOS]"));
        assertEquals(OmisionesWeb.Campo.SERVICIOS, OmisionesWeb.campoSolicitado(texto));
    }

    @Test
    public void reconoceOmisionesSinConfundirTextoReal() {
        assertTrue(OmisionesWeb.esValorOmitido("«Omitido»"));
        assertTrue(OmisionesWeb.esValorOmitido("No especificado."));
        assertFalse(OmisionesWeb.esValorOmitido("Calle Sin Nombre, 18"));
        assertFalse(OmisionesWeb.esValorOmitido("Cocina sin gluten"));
    }

    @Test
    public void rescataLaOmisionDelChatAunqueElModeloDevuelvaOtroValor() {
        MensajeDeChat respuesta = ia("...");
        List<MensajeDeChat> mensajes = List.of(
                ia("¿Cuál es la dirección de tu negocio?"),
                usuario("omitir"),
                ia("¿Cuáles son tus servicios?"),
                usuario("Menú de temporada"),
                respuesta);
        assertEquals(java.util.EnumSet.of(OmisionesWeb.Campo.DIRECCION),
                OmisionesWeb.camposOmitidos(mensajes, respuesta));
        assertEquals("Atencion presencial en local", OmisionesWeb.valorPredeterminado(
                new MotorLogiDesign(), OmisionesWeb.Campo.DIRECCION, "Restaurante & Gastronomía"));
    }

    @Test
    public void noArrastraOmisionesDeLaWebYaFinalizada() {
        MensajeDeChat lista = ia("Tu web está lista");
        lista.marcarWebLista(true);
        MensajeDeChat respuesta = ia("...");
        assertTrue(OmisionesWeb.camposOmitidos(List.of(
                ia("¿Cuáles son tus servicios?"), usuario("omitir"), lista, respuesta), respuesta).isEmpty());
    }

    private MensajeDeChat ia(String texto) {
        return new MensajeDeChat(texto, MensajeDeChat.TIPO_IA);
    }

    private MensajeDeChat usuario(String texto) {
        return new MensajeDeChat(texto, MensajeDeChat.TIPO_USUARIO);
    }
}
