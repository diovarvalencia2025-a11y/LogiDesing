package com.logidesignai;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Pruebas unitarias completas para el motor de lógica conversacional de LogiDesign AI.
 * Valida el flujo conversacional, extracción de parámetros, filtros y disparador de creación web.
 */
public class MotorLogiDesignTest {

    private MotorLogiDesign engine;

    @Before
    public void prepararMotor() {
        engine = new MotorLogiDesign();
    }

    @Test
    public void testEstadoInicial() {
        assertNotNull(engine);
        assertEquals("", engine.obtenerNichoActual());
        assertEquals("", engine.obtenerNombreActual());
        assertEquals("", engine.obtenerTelefonoActual());
        assertEquals("", engine.obtenerDireccionActual());
        assertEquals("", engine.obtenerServiciosActuales());
        assertFalse(engine.seHaCreadoLaWeb());
    }

    @Test
    public void testSaludoInicial() {
        String respNull = engine.procesarMensaje(null);
        assertTrue(respNull.contains("Hola Diovar!"));

        String respVacio = engine.procesarMensaje("   ");
        assertTrue(respVacio.contains("Hola Diovar!"));

        String respHola = engine.procesarMensaje("Hola, buenas tardes");
        assertTrue(respHola.toLowerCase().contains("hola") || respHola.toLowerCase().contains("hacer hoy"));
    }

    @Test
    public void testRechazoTemasAjenos() {
        String respChiste = engine.procesarMensaje("Cuéntame un chiste de pepito");
        assertTrue(respChiste.contains("unico proposito") || respChiste.contains("paginas web") || respChiste.contains("páginas web"));

        String respClima = engine.procesarMensaje("¿Qué clima hace hoy en Madrid?");
        assertTrue(respClima.contains("unico proposito") || respClima.contains("paginas web") || respClima.contains("páginas web"));

        String respReceta = engine.procesarMensaje("Dame una receta de pasta carbonara");
        assertTrue(respReceta.contains("unico proposito") || respReceta.contains("paginas web") || respReceta.contains("páginas web"));
    }

    @Test
    public void testDeteccionNicho() {
        String resp = engine.procesarMensaje("Quiero crear una página web para un restaurante");
        assertEquals("restaurantes", engine.obtenerNichoActual());
        assertTrue(resp.toLowerCase().contains("nombre"));

        engine.reiniciar();
        engine.procesarMensaje("Necesito una web para mi taller mecánico");
        assertEquals("taller", engine.obtenerNichoActual());

        engine.reiniciar();
        engine.procesarMensaje("Quiero diseñar una web para una clínica dental");
        assertEquals("dental", engine.obtenerNichoActual());
    }

    @Test
    public void testValidacionNombreNoConfundirConTelefono() {
        engine.asignarNichoActual("taller");
        // El usuario envía un teléfono cuando se le pide el nombre
        String resp = engine.procesarMensaje("642430195");
        assertTrue(resp.toLowerCase().contains("teléfono") || resp.toLowerCase().contains("nombre"));
        assertEquals("", engine.obtenerNombreActual());

        // Ahora envía un nombre real
        engine.procesarMensaje("Taller Mecánico El Motor");
        assertEquals("Taller Mecánico El Motor", engine.obtenerNombreActual());
    }

    @Test
    public void testExtraccionTelefono() {
        engine.asignarNichoActual("reformas");
        engine.asignarNombreActual("Reformas Integrales Express");

        engine.procesarMensaje("+34 654 987 321");
        assertTrue(engine.obtenerTelefonoActual().contains("654987321") || engine.obtenerTelefonoActual().contains("654"));
    }

    @Test
    public void testOmitirDireccionYServicios() {
        engine.asignarNichoActual("veterinaria");
        engine.asignarNombreActual("Clínica San Antón");
        engine.asignarTelefonoActual("944123456");

        // Omitir dirección
        engine.procesarMensaje("omitir");
        assertFalse(engine.obtenerDireccionActual().isEmpty());

        // Omitir servicios
        String respFinal = engine.procesarMensaje("omitir");
        assertTrue(engine.seHaCreadoLaWeb());
        assertTrue(respFinal.contains("[LOGIDESIGN_WEB_READY:"));
        assertTrue(respFinal.contains("veterinaria|Clínica San Antón|944123456|"));
    }

    @Test
    public void testFlujoCompletoExitoso() {
        // Paso 1: Nicho
        engine.procesarMensaje("Quiero hacer una web para un despacho de abogados");
        assertEquals("abogados", engine.obtenerNichoActual());

        // Paso 2: Nombre
        engine.procesarMensaje("Bufete Jurídico Valencia");
        assertEquals("Bufete Jurídico Valencia", engine.obtenerNombreActual());

        // Paso 3: Teléfono
        engine.procesarMensaje("600 11 22 33");
        assertEquals("600 11 22 33", engine.obtenerTelefonoActual());

        // Paso 4: Dirección
        engine.procesarMensaje("Gran Vía 45, Planta 2, Bilbao");
        assertEquals("Gran Vía 45, Planta 2, Bilbao", engine.obtenerDireccionActual());

        // Paso 5: Servicios
        String respuestaFinal = engine.procesarMensaje("Derecho Civil, Laboral y Penal");
        assertEquals("Derecho Civil, Laboral y Penal", engine.obtenerServiciosActuales());

        // Verificación de estado final y disparador
        assertTrue(engine.seHaCreadoLaWeb());
        assertTrue(respuestaFinal.contains("[LOGIDESIGN_WEB_READY:abogados|Bufete Jurídico Valencia|600 11 22 33|Gran Vía 45, Planta 2, Bilbao|Derecho Civil, Laboral y Penal]"));
    }

    @Test
    public void verificarQueReiniciarLimpiaLosCampos() {
        engine.asignarNichoActual("restaurantes");
        engine.asignarNombreActual("Asador El Roble");
        engine.asignarTelefonoActual("611222333");
        engine.asignarDireccionActual("Calle Mayor 10");
        engine.asignarServiciosActuales("Carnes a la brasa, Menú del día");
        engine.marcarWebCreada(true);

        engine.reiniciar();

        assertEquals("", engine.obtenerNichoActual());
        assertEquals("", engine.obtenerNombreActual());
        assertEquals("", engine.obtenerTelefonoActual());
        assertEquals("", engine.obtenerDireccionActual());
        assertEquals("", engine.obtenerServiciosActuales());
        assertFalse(engine.seHaCreadoLaWeb());
    }

    @Test
    public void testCorreccionNombreAlEquivocarse() {
        engine.procesarMensaje("Quiero una web de restaurante");
        org.junit.Assert.assertEquals("restaurantes", engine.obtenerNichoActual());

        // El usuario comete un error al enviar el nombre incompleto
        String resp1 = engine.procesarMensaje("vallu");
        org.junit.Assert.assertEquals("vallu", engine.obtenerNombreActual());
        org.junit.Assert.assertTrue(resp1.toLowerCase().contains("telefono") || resp1.toLowerCase().contains("whatsapp"));

        // El usuario se da cuenta y corrige el nombre
        String resp2 = engine.procesarMensaje("espera me equivoque el nombre es Sazon Valluno");
        org.junit.Assert.assertEquals("Sazon Valluno", engine.obtenerNombreActual());
        org.junit.Assert.assertTrue(resp2.contains("Sazon Valluno"));

        // Luego envia el telefono y continua normalmente
        String resp3 = engine.procesarMensaje("600123456");
        org.junit.Assert.assertEquals("600123456", engine.obtenerTelefonoActual());
        org.junit.Assert.assertTrue(resp3.toLowerCase().contains("direccion") || resp3.toLowerCase().contains("ciudad"));
    }

    @Test
    public void testCorreccionTelefonoDuranteDireccion() {
        // Iniciar flujo con restaurante
        engine.procesarMensaje("Quiero una web de restaurante");
        engine.procesarMensaje("Bar Central");
        engine.procesarMensaje("611000111");

        // El usuario pide corregir el telefono durante el paso de direccion
        String resp1 = engine.procesarMensaje("espera me equivoque de telefono es 654987321");
        assertEquals("654987321", engine.obtenerTelefonoActual());
        assertTrue(resp1.toLowerCase().contains("direccion") || resp1.toLowerCase().contains("ciudad"));

        // Luego envia la direccion y continua normalmente
        engine.procesarMensaje("Calle Mayor 15");
        assertEquals("Calle Mayor 15", engine.obtenerDireccionActual());
    }

    @Test
    public void testCorreccionNombreDuranteServicios() {
        // Configurar negocio casi completo
        engine.procesarMensaje("Web para clinica dental");
        engine.procesarMensaje("Dental Ortodoncia");
        engine.procesarMensaje("622334455");
        engine.procesarMensaje("Avenida Libertad 8");

        // Corregir nombre en el ultimo paso
        String resp = engine.procesarMensaje("espera me equivoque el nombre es Dental Sonrisas");
        assertEquals("Dental Sonrisas", engine.obtenerNombreActual());
        assertTrue(resp.toLowerCase().contains("especialidades") || resp.toLowerCase().contains("servicios"));

        // Completar servicios y verificar web lista
        String respFinal = engine.procesarMensaje("Implantes y blanqueamiento");
        assertTrue(engine.seHaCreadoLaWeb());
        assertTrue(respFinal.contains("Dental Sonrisas"));
    }

    @Test
    public void testCrearOtraWebEnMismoChat() {
        // Crear primera web
        engine.procesarMensaje("Web para taller");
        engine.procesarMensaje("Taller Rapido");
        engine.procesarMensaje("633445566");
        engine.procesarMensaje("omitir");
        engine.procesarMensaje("omitir");
        assertTrue(engine.seHaCreadoLaWeb());
        assertEquals("taller", engine.obtenerNichoActual());

        // Pedir nueva web para otro nicho en la misma sesion
        String respNueva = engine.procesarMensaje("Ahora quiero crear otra web para una clinica veterinaria");
        assertFalse(engine.seHaCreadoLaWeb());
        assertEquals("veterinaria", engine.obtenerNichoActual());
        assertTrue(respNueva.toLowerCase().contains("nombre"));

        // Completar la segunda web
        engine.procesarMensaje("Veterinaria Peludos");
        assertEquals("Veterinaria Peludos", engine.obtenerNombreActual());
        engine.procesarMensaje("644556677");
        engine.procesarMensaje("omitir");
        String respSegunda = engine.procesarMensaje("omitir");
        assertTrue(engine.seHaCreadoLaWeb());
        assertTrue(respSegunda.contains("veterinaria|Veterinaria Peludos|644556677|"));
    }

    @Test
    public void testModificarWebYaCreada() {
        // Crear web inicial
        engine.procesarMensaje("Web para restaurante");
        engine.procesarMensaje("Asador Don Juan");
        engine.procesarMensaje("611222333");
        engine.procesarMensaje("Calle Norte 5");
        engine.procesarMensaje("Menu y asados");
        assertTrue(engine.seHaCreadoLaWeb());

        // Modificar telefono de la web terminada
        String respTel = engine.procesarMensaje("cambia el telefono a 699887766");
        assertEquals("699887766", engine.obtenerTelefonoActual());
        assertTrue(respTel.contains("699887766"));
        assertTrue(respTel.contains("[LOGIDESIGN_WEB_READY:restaurantes|Asador Don Juan|699887766|"));

        // Modificar nombre de la web terminada
        String respNom = engine.procesarMensaje("cambia el nombre a Asador Don Pedro");
        assertEquals("Asador Don Pedro", engine.obtenerNombreActual());
        assertTrue(respNom.contains("Asador Don Pedro"));
        assertTrue(respNom.contains("[LOGIDESIGN_WEB_READY:restaurantes|Asador Don Pedro|699887766|"));
    }

    @Test
    public void testCorreccionTelefonoEnDosPasos() {
        // Iniciar flujo hasta direccion
        engine.procesarMensaje("Web para restaurante");
        engine.procesarMensaje("La Buena Mesa");
        engine.procesarMensaje("600123456");

        // El usuario avisa que se equivoco sin dar el numero aun
        String resp1 = engine.procesarMensaje("me equivoque necesito cambiar el telefono");
        assertTrue(resp1.toLowerCase().contains("telefono") || resp1.toLowerCase().contains("whatsapp"));

        // En el siguiente mensaje envia solo el nuevo numero
        String resp2 = engine.procesarMensaje("677889900");
        assertEquals("677889900", engine.obtenerTelefonoActual());
        assertTrue(resp2.toLowerCase().contains("direccion") || resp2.toLowerCase().contains("ciudad"));
    }

    @Test
    public void testSaludoEnMedioDelFlujoNoPierdeEstado() {
        // Iniciar web de restaurante
        engine.procesarMensaje("Web para restaurante");
        engine.procesarMensaje("Meson La Encina");
        assertEquals("Meson La Encina", engine.obtenerNombreActual());

        // Saludo en mitad de la conversacion
        String resp = engine.procesarMensaje("Hola, buenas tardes");
        assertTrue(resp.toLowerCase().contains("meson la encina") || resp.toLowerCase().contains("telefono") || resp.toLowerCase().contains("restaurante"));
        assertEquals("restaurantes", engine.obtenerNichoActual());
        assertEquals("Meson La Encina", engine.obtenerNombreActual());
    }

    @Test
    public void testNombreConPrefijoConversacional() {
        engine.procesarMensaje("Quiero una web para una clinica dental");
        assertEquals("dental", engine.obtenerNichoActual());

        // El usuario usa frase natural en lugar de solo el nombre
        String resp = engine.procesarMensaje("Se llama Dental Radiante");
        assertEquals("Dental Radiante", engine.obtenerNombreActual());
        assertTrue(resp.toLowerCase().contains("telefono") || resp.toLowerCase().contains("whatsapp"));
    }

    @Test
    public void testNombreYTelefonoJuntosEnMismoMensaje() {
        engine.procesarMensaje("Web para taller mecanico");
        assertEquals("taller", engine.obtenerNichoActual());

        // El usuario envia nombre y telefono en la misma frase
        String resp = engine.procesarMensaje("Taller Hermanos Gomez, tel: 611222333");
        assertEquals("Taller Hermanos Gomez", engine.obtenerNombreActual());
        assertEquals("611222333", engine.obtenerTelefonoActual());
        assertTrue(resp.toLowerCase().contains("direccion") || resp.toLowerCase().contains("ciudad"));
    }

    @Test
    public void testPreguntaSobreTelefonoNoSeRechaza() {
        engine.procesarMensaje("Web para restaurante");
        engine.procesarMensaje("Bar La Terraza");

        // El usuario pregunta por que se le pide el telefono
        String resp = engine.procesarMensaje("Por que necesitas mi telefono?");
        assertFalse(resp.contains("unico proposito"));
        assertTrue(resp.toLowerCase().contains("llamada") || resp.toLowerCase().contains("whatsapp") || resp.toLowerCase().contains("botones"));
    }

    @Test
    public void testOmitirTelefonoNoSeQuedaEnBucle() {
        engine.procesarMensaje("Web para restaurante");
        engine.procesarMensaje("Bar La Terraza");

        // El usuario no tiene telefono y pide omitir
        String resp = engine.procesarMensaje("no tengo telefono");
        assertFalse(resp.toLowerCase().contains("es indispensable"));
        assertFalse(engine.obtenerTelefonoActual().isEmpty());
        assertTrue(resp.toLowerCase().contains("direccion") || resp.toLowerCase().contains("ciudad"));
    }

    @Test
    public void testUsuarioNoSabeServiciosAsignaRecomendados() {
        engine.procesarMensaje("Web para veterinaria");
        engine.procesarMensaje("Veterinaria Huellitas");
        engine.procesarMensaje("622334455");
        engine.procesarMensaje("Calle San Juan 10");

        // El usuario duda sobre los servicios
        String resp = engine.procesarMensaje("no se que servicios poner");
        assertTrue(engine.seHaCreadoLaWeb());
        assertTrue(resp.contains("[LOGIDESIGN_WEB_READY:veterinaria|Veterinaria Huellitas|622334455|Calle San Juan 10|"));
    }
}