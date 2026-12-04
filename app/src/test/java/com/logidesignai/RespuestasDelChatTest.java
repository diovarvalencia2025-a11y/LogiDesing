package com.logidesignai;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RespuestasDelChatTest {
    @Test
    public void distingueSaludoDeMensajeConDatos() {
        assertTrue(RespuestasDelChat.esSaludoInicial("¡Hola! ¿Qué tal?"));
        assertFalse(RespuestasDelChat.esSaludoInicial("Hola, quiero una web para mi restaurante"));
    }

    @Test
    public void unificaPreguntaDeNombreDelMotorLocalYRemoto() {
        assertEquals(RespuestasDelChat.preguntaVisible("¿Cuál es el nombre de tu negocio? [PEDIR_NOMBRE]"),
                RespuestasDelChat.preguntaVisible("1. Cual es el nombre de tu negocio o marca?\n(Por ejemplo: 'Talleres Gomez')"));
    }

    @Test
    public void conservaCampoOmitibleEnLaPreguntaUnificada() {
        String pregunta = RespuestasDelChat.preguntaVisible("Indica la dirección. [PEDIR_DIRECCION]");
        assertTrue(pregunta.contains("Omitir"));
        assertEquals(OmisionesWeb.Campo.DIRECCION, OmisionesWeb.campoSolicitado(pregunta));
    }
}
