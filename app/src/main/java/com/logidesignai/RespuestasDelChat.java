package com.logidesignai;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

final class RespuestasDelChat {
    static final String SALUDO = "¡Hola! Te ayudo a preparar la web de tu negocio. "
            + "¿Qué tipo de negocio tienes? Puedes elegir restaurante, taller, veterinaria, "
            + "reformas, abogados o clínica dental.";

    static final String INSTRUCCIONES = "Habla de tú, con un tono amable y sencillo. "
            + "En las preguntas del formulario, agrega [PEDIR_NICHO] al pedir el tipo de negocio, "
            + "[PEDIR_NOMBRE] al pedir el nombre o [PEDIR_TELEFONO] al pedir el teléfono. "
            + "Usa estas etiquetas solo para las preguntas normales, no para correcciones ni explicaciones. ";

    private static final Pattern ETIQUETA = Pattern.compile("(?i)\\[PEDIR_(NICHO|NOMBRE|TELEFONO)\\]");
    private static final Pattern PREGUNTA_FINAL = Pattern.compile("[^.!?\\r\\n]+[?:]");

    private RespuestasDelChat() {}

    static boolean esSaludoInicial(String texto) {
        return normalizar(texto).replaceAll("[\\p{P}]+", " ").strip().replaceAll("\\s+", " ")
                .matches("(hola( que tal| como estas| buenos dias| buenas tardes| buenas noches)?"
                        + "|buenas|buenos dias|buenas tardes|buenas noches|saludos|hey|hello|hi)");
    }

    static String preguntaVisible(String texto) {
        var etiqueta = ETIQUETA.matcher(texto);
        if (etiqueta.find()) {
            switch (etiqueta.group(1).toUpperCase(Locale.ROOT)) {
                case "NICHO": return SALUDO;
                case "NOMBRE": return "¡Vamos con tu web! ¿Cómo se llama tu negocio?";
                default: return preguntaTelefono(texto);
            }
        }

        var preguntas = PREGUNTA_FINAL.matcher(normalizar(texto));
        String pregunta = "";
        while (preguntas.find()) {
            String candidata = preguntas.group();
            if (!candidata.contains("omitir") && !candidata.contains("ejemplo")) pregunta = candidata;
        }
        if (pregunta.matches(".*\\b(nuevo|nueva|correcto|correcta)\\b.*")) {
            return OmisionesWeb.textoVisible(texto);
        }
        if (pregunta.matches(".*\\b(nicho|sector|tipo de negocio|giro)\\b.*")) return SALUDO;
        if (pregunta.matches(".*\\b(nombre|como se llama)\\b.*")) {
            return "¡Vamos con tu web! ¿Cómo se llama tu negocio?";
        }
        if (pregunta.matches(".*\\b(telefono|whatsapp)\\b.*")) {
            return preguntaTelefono(texto);
        }
        OmisionesWeb.Campo campo = OmisionesWeb.campoSolicitado(texto);
        if (campo == OmisionesWeb.Campo.DIRECCION) {
            return "¿Cuál es la dirección de tu negocio? Si prefieres saltar este paso, pulsa Omitir.";
        }
        if (campo == OmisionesWeb.Campo.SERVICIOS) {
            return "¿Cuáles son tus especialidades o servicios? Si prefieres saltar este paso, pulsa Omitir.";
        }
        return OmisionesWeb.textoVisible(texto);
    }

    private static String preguntaTelefono(String texto) {
        String pregunta = "¿Qué número de teléfono o WhatsApp quieres mostrar en tu web?";
        return normalizar(texto).contains("omitir") ? pregunta + " También puedes escribir «omitir»." : pregunta;
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }
}
