package com.logidesignai;

import java.text.Normalizer;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class OmisionesWeb {

    static final String INSTRUCCIONES =
            "Al pedir la direccion agrega [PEDIR_DIRECCION]; al pedir los servicios agrega [PEDIR_SERVICIOS]. "
            + "Indica que el usuario puede escribir omitir en ambos pasos. "
            + "Si la aplicacion proporciona un valor predeterminado, guardalo como dato del negocio y continua. ";

    enum Campo {
        DIRECCION, SERVICIOS
    }

    private static final Pattern PREGUNTAS = Pattern.compile("[^!?\\r\\n]+\\?");
    private static final Pattern PREGUNTA_LINEA = Pattern.compile(
            "(?m)^\\s*(?:[0-9]+[.)]\\s*)?(?:por favor[, ]+)?"
            + "(?:indica|indicame|dime|proporciona|proporcioname|comparte|escribe|necesito)\\b[^\\r\\n]*");
    private static final Pattern DIRECCION = Pattern.compile(
            "\\b(direccion|ubicacion|domicilio|ciudad|localidad|donde)\\b");
    private static final Pattern SERVICIOS = Pattern.compile(
            "\\b(servicios?|especialidades?|productos?|ofreces|ofrece|ofrecen|ofrecidos|ofrecidas)\\b");

    private OmisionesWeb() {}

    static Campo campoSolicitado(String texto) {
        String normalizado = normalizar(texto);
        if (normalizado.contains("[pedir_direccion]")) return Campo.DIRECCION;
        if (normalizado.contains("[pedir_servicios]")) return Campo.SERVICIOS;
        if (normalizado.isEmpty() || normalizado.contains("[logidesign_web_ready:")) return null;

        Matcher preguntas = PREGUNTAS.matcher(normalizado);
        String pregunta = null;
        while (preguntas.find()) pregunta = preguntas.group();
        if (pregunta != null) {
            Campo campo = identificarCampo(pregunta);
            if (campo != null || !pregunta.contains("omitir")) return campo;
            preguntas.reset();
            while (preguntas.find()) {
                Campo anterior = identificarCampo(preguntas.group());
                if (anterior != null) campo = anterior;
            }
            if (campo != null) return campo;
        }

        Matcher lineas = PREGUNTA_LINEA.matcher(normalizado);
        while (lineas.find()) pregunta = lineas.group();
        return pregunta == null ? null : identificarCampo(pregunta);
    }

    private static Campo identificarCampo(String pregunta) {
        if (DIRECCION.matcher(pregunta).find()) return Campo.DIRECCION;
        return SERVICIOS.matcher(pregunta).find() ? Campo.SERVICIOS : null;
    }

    static String textoVisible(String texto) {
        Campo campo = campoSolicitado(texto);
        String limpio = texto.replaceAll("(?i)\\[PEDIR_(DIRECCION|SERVICIOS)\\]", "").trim();
        if (campo != null) {
            String pregunta = campo == Campo.DIRECCION
                    ? "¿Cuál es la dirección de tu negocio?"
                    : "¿Cuáles son tus especialidades o servicios?";
            // Mantiene reconocible el paso al reabrir el historial.
            if (campoSolicitado(limpio) != campo) limpio += "\n\n" + pregunta;
            if (!normalizar(limpio).contains("omitir")) {
                limpio += "\n\nPuedes escribir «omitir» para usar el valor predeterminado.";
            }
        }
        return limpio;
    }

    static Campo campoPendiente(List<MensajeDeChat> mensajes) {
        if (mensajes.isEmpty()) return null;
        MensajeDeChat ultimo = mensajes.get(mensajes.size() - 1);
        return ultimo.obtenerTipo() == MensajeDeChat.TIPO_IA && !ultimo.estaListaLaWeb()
                ? campoSolicitado(ultimo.obtenerTexto()) : null;
    }

    static EnumSet<Campo> camposOmitidos(List<MensajeDeChat> mensajes, MensajeDeChat respuesta) {
        EnumSet<Campo> omitidos = EnumSet.noneOf(Campo.class);
        Campo pendiente = null;
        for (MensajeDeChat mensaje : mensajes) {
            if (mensaje == respuesta) break;
            if (mensaje.estaListaLaWeb()) {
                omitidos.clear();
                pendiente = null;
            } else if (mensaje.obtenerTipo() == MensajeDeChat.TIPO_IA) {
                pendiente = campoSolicitado(mensaje.obtenerTexto());
            } else if (pendiente != null) {
                if (esValorOmitido(mensaje.obtenerTexto())) omitidos.add(pendiente);
                else omitidos.remove(pendiente);
                pendiente = null;
            }
        }
        return omitidos;
    }

    static boolean esValorOmitido(String valor) {
        String texto = normalizar(valor).trim().replaceAll("^[\\p{P}\\s]+|[\\p{P}\\s]+$", "");
        return texto.matches("omitir(?: este paso)?|omite|omito|omitid[oa]s?|no (?:se )?(?:ha )?(?:especificado|indicado|proporcionado|facilitado|definido)|sin (?:datos|especificar|informacion)|n/?a|null|ningun[oa]|no aplica");
    }

    static String valorPredeterminado(MotorLogiDesign motor, Campo campo, String nicho) {
        String detectado = motor.detectarNichoTexto(normalizar(nicho));
        String sector = detectado.isEmpty() ? nicho : detectado;
        return campo == Campo.DIRECCION
                ? motor.obtenerDireccionPorDefecto(sector)
                : motor.obtenerServiciosPorDefecto(sector);
    }

    private static String normalizar(String texto) {
        return texto == null ? "" : Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }
}
