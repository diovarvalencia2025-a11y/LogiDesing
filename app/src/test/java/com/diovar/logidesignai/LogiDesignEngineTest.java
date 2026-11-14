package com.diovar.logidesignai;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Pruebas unitarias completas para el motor de lógica conversacional de LogiDesign AI.
 * Valida el flujo conversacional, extracción de parámetros, filtros y disparador de creación web.
 */
public class LogiDesignEngineTest {

    private LogiDesignEngine engine;

    @Before
    public void setUp() {
        engine = new LogiDesignEngine();
    }

    @Test
    public void testEstadoInicial() {
        assertNotNull(engine);
        assertEquals("", engine.getCurrentNiche());
        assertEquals("", engine.getCurrentNombre());
        assertEquals("", engine.getCurrentTelefono());
        assertEquals("", engine.getCurrentDireccion());
        assertEquals("", engine.getCurrentServicios());
        assertFalse(engine.isWebCreated());
    }

    @Test
    public void testSaludoInicial() {
        String respNull = engine.processMessage(null);
        assertTrue(respNull.contains("Hola Diovar!"));

        String respVacio = engine.processMessage("   ");
        assertTrue(respVacio.contains("Hola Diovar!"));

        String respHola = engine.processMessage("Hola, buenas tardes");
        assertTrue(respHola.toLowerCase().contains("hola") || respHola.toLowerCase().contains("hacer hoy"));
    }

    @Test
    public void testRechazoTemasAjenos() {
        String respChiste = engine.processMessage("Cuéntame un chiste de pepito");
        assertTrue(respChiste.contains("unico proposito") || respChiste.contains("paginas web") || respChiste.contains("páginas web"));

        String respClima = engine.processMessage("¿Qué clima hace hoy en Madrid?");
        assertTrue(respClima.contains("unico proposito") || respClima.contains("paginas web") || respClima.contains("páginas web"));

        String respReceta = engine.processMessage("Dame una receta de pasta carbonara");
        assertTrue(respReceta.contains("unico proposito") || respReceta.contains("paginas web") || respReceta.contains("páginas web"));
    }

    @Test
    public void testDeteccionNicho() {
        String resp = engine.processMessage("Quiero crear una página web para un restaurante");
        assertEquals("restaurantes", engine.getCurrentNiche());
        assertTrue(resp.toLowerCase().contains("nombre"));

        engine.reset();
        engine.processMessage("Necesito una web para mi taller mecánico");
        assertEquals("taller", engine.getCurrentNiche());

        engine.reset();
        engine.processMessage("Quiero diseñar una web para una clínica dental");
        assertEquals("dental", engine.getCurrentNiche());
    }

    @Test
    public void testValidacionNombreNoConfundirConTelefono() {
        engine.setCurrentNiche("taller");
        // El usuario envía un teléfono cuando se le pide el nombre
        String resp = engine.processMessage("642430195");
        assertTrue(resp.toLowerCase().contains("teléfono") || resp.toLowerCase().contains("nombre"));
        assertEquals("", engine.getCurrentNombre());

        // Ahora envía un nombre real
        engine.processMessage("Taller Mecánico El Motor");
        assertEquals("Taller Mecánico El Motor", engine.getCurrentNombre());
    }

    @Test
    public void testExtraccionTelefono() {
        engine.setCurrentNiche("reformas");
        engine.setCurrentNombre("Reformas Integrales Express");

        engine.processMessage("+34 654 987 321");
        assertTrue(engine.getCurrentTelefono().contains("654987321") || engine.getCurrentTelefono().contains("654"));
    }

    @Test
    public void testOmitirDireccionYServicios() {
        engine.setCurrentNiche("veterinaria");
        engine.setCurrentNombre("Clínica San Antón");
        engine.setCurrentTelefono("944123456");

        // Omitir dirección
        engine.processMessage("omitir");
        assertFalse(engine.getCurrentDireccion().isEmpty());

        // Omitir servicios
        String respFinal = engine.processMessage("omitir");
        assertTrue(engine.isWebCreated());
        assertTrue(respFinal.contains("[LOGIDESIGN_WEB_READY:"));
        assertTrue(respFinal.contains("veterinaria|Clínica San Antón|944123456|"));
    }

    @Test
    public void testFlujoCompletoExitoso() {
        // Paso 1: Nicho
        engine.processMessage("Quiero hacer una web para un despacho de abogados");
        assertEquals("abogados", engine.getCurrentNiche());

        // Paso 2: Nombre
        engine.processMessage("Bufete Jurídico Valencia");
        assertEquals("Bufete Jurídico Valencia", engine.getCurrentNombre());

        // Paso 3: Teléfono
        engine.processMessage("600 11 22 33");
        assertEquals("600 11 22 33", engine.getCurrentTelefono());

        // Paso 4: Dirección
        engine.processMessage("Gran Vía 45, Planta 2, Bilbao");
        assertEquals("Gran Vía 45, Planta 2, Bilbao", engine.getCurrentDireccion());

        // Paso 5: Servicios
        String respuestaFinal = engine.processMessage("Derecho Civil, Laboral y Penal");
        assertEquals("Derecho Civil, Laboral y Penal", engine.getCurrentServicios());

        // Verificación de estado final y disparador
        assertTrue(engine.isWebCreated());
        assertTrue(respuestaFinal.contains("[LOGIDESIGN_WEB_READY:abogados|Bufete Jurídico Valencia|600 11 22 33|Gran Vía 45, Planta 2, Bilbao|Derecho Civil, Laboral y Penal]"));
    }

    @Test
    public void testResetLimpiaTodosLosCampos() {
        engine.setCurrentNiche("restaurantes");
        engine.setCurrentNombre("Asador El Roble");
        engine.setCurrentTelefono("611222333");
        engine.setCurrentDireccion("Calle Mayor 10");
        engine.setCurrentServicios("Carnes a la brasa, Menú del día");
        engine.setWebCreated(true);

        engine.reset();

        assertEquals("", engine.getCurrentNiche());
        assertEquals("", engine.getCurrentNombre());
        assertEquals("", engine.getCurrentTelefono());
        assertEquals("", engine.getCurrentDireccion());
        assertEquals("", engine.getCurrentServicios());
        assertFalse(engine.isWebCreated());
    }

    @Test
    public void testCorreccionNombreAlEquivocarse() {
        engine.processMessage("Quiero una web de restaurante");
        org.junit.Assert.assertEquals("restaurantes", engine.getCurrentNiche());

        // El usuario comete un error al enviar el nombre incompleto
        String resp1 = engine.processMessage("vallu");
        org.junit.Assert.assertEquals("vallu", engine.getCurrentNombre());
        org.junit.Assert.assertTrue(resp1.toLowerCase().contains("telefono") || resp1.toLowerCase().contains("whatsapp"));

        // El usuario se da cuenta y corrige el nombre
        String resp2 = engine.processMessage("espera me equivoque el nombre es Sazon Valluno");
        org.junit.Assert.assertEquals("Sazon Valluno", engine.getCurrentNombre());
        org.junit.Assert.assertTrue(resp2.contains("Sazon Valluno"));

        // Luego envia el telefono y continua normalmente
        String resp3 = engine.processMessage("600123456");
        org.junit.Assert.assertEquals("600123456", engine.getCurrentTelefono());
        org.junit.Assert.assertTrue(resp3.toLowerCase().contains("direccion") || resp3.toLowerCase().contains("ciudad"));
    }

    @Test
    public void testCorreccionTelefonoDuranteDireccion() {
        // Iniciar flujo con restaurante
        engine.processMessage("Quiero una web de restaurante");
        engine.processMessage("Bar Central");
        engine.processMessage("611000111");

        // El usuario pide corregir el telefono durante el paso de direccion
        String resp1 = engine.processMessage("espera me equivoque de telefono es 654987321");
        assertEquals("654987321", engine.getCurrentTelefono());
        assertTrue(resp1.toLowerCase().contains("direccion") || resp1.toLowerCase().contains("ciudad"));

        // Luego envia la direccion y continua normalmente
        engine.processMessage("Calle Mayor 15");
        assertEquals("Calle Mayor 15", engine.getCurrentDireccion());
    }

    @Test
    public void testCorreccionNombreDuranteServicios() {
        // Configurar negocio casi completo
        engine.processMessage("Web para clinica dental");
        engine.processMessage("Dental Ortodoncia");
        engine.processMessage("622334455");
        engine.processMessage("Avenida Libertad 8");

        // Corregir nombre en el ultimo paso
        String resp = engine.processMessage("espera me equivoque el nombre es Dental Sonrisas");
        assertEquals("Dental Sonrisas", engine.getCurrentNombre());
        assertTrue(resp.toLowerCase().contains("especialidades") || resp.toLowerCase().contains("servicios"));

        // Completar servicios y verificar web lista
        String respFinal = engine.processMessage("Implantes y blanqueamiento");
        assertTrue(engine.isWebCreated());
        assertTrue(respFinal.contains("Dental Sonrisas"));
    }

    @Test
    public void testCrearOtraWebEnMismoChat() {
        // Crear primera web
        engine.processMessage("Web para taller");
        engine.processMessage("Taller Rapido");
        engine.processMessage("633445566");
        engine.processMessage("omitir");
        engine.processMessage("omitir");
        assertTrue(engine.isWebCreated());
        assertEquals("taller", engine.getCurrentNiche());

        // Pedir nueva web para otro nicho en la misma sesion
        String respNueva = engine.processMessage("Ahora quiero crear otra web para una clinica veterinaria");
        assertFalse(engine.isWebCreated());
        assertEquals("veterinaria", engine.getCurrentNiche());
        assertTrue(respNueva.toLowerCase().contains("nombre"));

        // Completar la segunda web
        engine.processMessage("Veterinaria Peludos");
        assertEquals("Veterinaria Peludos", engine.getCurrentNombre());
        engine.processMessage("644556677");
        engine.processMessage("omitir");
        String respSegunda = engine.processMessage("omitir");
        assertTrue(engine.isWebCreated());
        assertTrue(respSegunda.contains("veterinaria|Veterinaria Peludos|644556677|"));
    }

    @Test
    public void testModificarWebYaCreada() {
        // Crear web inicial
        engine.processMessage("Web para restaurante");
        engine.processMessage("Asador Don Juan");
        engine.processMessage("611222333");
        engine.processMessage("Calle Norte 5");
        engine.processMessage("Menu y asados");
        assertTrue(engine.isWebCreated());

        // Modificar telefono de la web terminada
        String respTel = engine.processMessage("cambia el telefono a 699887766");
        assertEquals("699887766", engine.getCurrentTelefono());
        assertTrue(respTel.contains("699887766"));
        assertTrue(respTel.contains("[LOGIDESIGN_WEB_READY:restaurantes|Asador Don Juan|699887766|"));

        // Modificar nombre de la web terminada
        String respNom = engine.processMessage("cambia el nombre a Asador Don Pedro");
        assertEquals("Asador Don Pedro", engine.getCurrentNombre());
        assertTrue(respNom.contains("Asador Don Pedro"));
        assertTrue(respNom.contains("[LOGIDESIGN_WEB_READY:restaurantes|Asador Don Pedro|699887766|"));
    }

    @Test
    public void testCorreccionTelefonoEnDosPasos() {
        // Iniciar flujo hasta direccion
        engine.processMessage("Web para restaurante");
        engine.processMessage("La Buena Mesa");
        engine.processMessage("600123456");

        // El usuario avisa que se equivoco sin dar el numero aun
        String resp1 = engine.processMessage("me equivoque necesito cambiar el telefono");
        assertTrue(resp1.toLowerCase().contains("telefono") || resp1.toLowerCase().contains("whatsapp"));

        // En el siguiente mensaje envia solo el nuevo numero
        String resp2 = engine.processMessage("677889900");
        assertEquals("677889900", engine.getCurrentTelefono());
        assertTrue(resp2.toLowerCase().contains("direccion") || resp2.toLowerCase().contains("ciudad"));
    }

    @Test
    public void testSaludoEnMedioDelFlujoNoPierdeEstado() {
        // Iniciar web de restaurante
        engine.processMessage("Web para restaurante");
        engine.processMessage("Meson La Encina");
        assertEquals("Meson La Encina", engine.getCurrentNombre());

        // Saludo en mitad de la conversacion
        String resp = engine.processMessage("Hola, buenas tardes");
        assertTrue(resp.toLowerCase().contains("meson la encina") || resp.toLowerCase().contains("telefono") || resp.toLowerCase().contains("restaurante"));
        assertEquals("restaurantes", engine.getCurrentNiche());
        assertEquals("Meson La Encina", engine.getCurrentNombre());
    }

    @Test
    public void testNombreConPrefijoConversacional() {
        engine.processMessage("Quiero una web para una clinica dental");
        assertEquals("dental", engine.getCurrentNiche());

        // El usuario usa frase natural en lugar de solo el nombre
        String resp = engine.processMessage("Se llama Dental Radiante");
        assertEquals("Dental Radiante", engine.getCurrentNombre());
        assertTrue(resp.toLowerCase().contains("telefono") || resp.toLowerCase().contains("whatsapp"));
    }

    @Test
    public void testNombreYTelefonoJuntosEnMismoMensaje() {
        engine.processMessage("Web para taller mecanico");
        assertEquals("taller", engine.getCurrentNiche());

        // El usuario envia nombre y telefono en la misma frase
        String resp = engine.processMessage("Taller Hermanos Gomez, tel: 611222333");
        assertEquals("Taller Hermanos Gomez", engine.getCurrentNombre());
        assertEquals("611222333", engine.getCurrentTelefono());
        assertTrue(resp.toLowerCase().contains("direccion") || resp.toLowerCase().contains("ciudad"));
    }

    @Test
    public void testPreguntaSobreTelefonoNoSeRechaza() {
        engine.processMessage("Web para restaurante");
        engine.processMessage("Bar La Terraza");

        // El usuario pregunta por que se le pide el telefono
        String resp = engine.processMessage("Por que necesitas mi telefono?");
        assertFalse(resp.contains("unico proposito"));
        assertTrue(resp.toLowerCase().contains("llamada") || resp.toLowerCase().contains("whatsapp") || resp.toLowerCase().contains("botones"));
    }

    @Test
    public void testOmitirTelefonoNoSeQuedaEnBucle() {
        engine.processMessage("Web para restaurante");
        engine.processMessage("Bar La Terraza");

        // El usuario no tiene telefono y pide omitir
        String resp = engine.processMessage("no tengo telefono");
        assertFalse(resp.toLowerCase().contains("es indispensable"));
        assertFalse(engine.getCurrentTelefono().isEmpty());
        assertTrue(resp.toLowerCase().contains("direccion") || resp.toLowerCase().contains("ciudad"));
    }

    @Test
    public void testUsuarioNoSabeServiciosAsignaRecomendados() {
        engine.processMessage("Web para veterinaria");
        engine.processMessage("Veterinaria Huellitas");
        engine.processMessage("622334455");
        engine.processMessage("Calle San Juan 10");

        // El usuario duda sobre los servicios
        String resp = engine.processMessage("no se que servicios poner");
        assertTrue(engine.isWebCreated());
        assertTrue(resp.contains("[LOGIDESIGN_WEB_READY:veterinaria|Veterinaria Huellitas|622334455|Calle San Juan 10|"));
    }
}