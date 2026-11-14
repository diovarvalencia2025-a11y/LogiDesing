package com.diovar.logidesignai;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class LogiDesignEngine {

    private String currentNiche = "";
    private String currentNombre = "";
    private String currentTelefono = "";
    private String currentDireccion = "";
    private String currentServicios = "";
    private boolean isWebCreated = false;

    // Palabras clave para clasificar servicios y tematicas
    private static final String[] KEYWORDS_SERVICIOS = {
            "menu", "asado", "tapa", "pizza", "chapa", "freno", "aceite", "neumatico",
            "reforma", "pintura", "fontaneria", "juicio", "divorcio", "herencia", "laboral",
            "vacuna", "ecografia", "ortodoncia", "implante", "limpieza", "revision", "cirugia",
            "albanileria", "electricidad", "desparasitacion"
    };

    private static final String[] KEYWORDS_AJENAS = {
            "chiste", "broma", "clima", "temperatura", "receta", "cocinar",
            "tarea", "matematicas", "ecuacion", "cancion", "pelicula", "noticia",
            "futbol", "juego", "poema", "un cuento", "traduce",
            "algoritmo", "dossier", "dosier", "leer pdf", "lee el pdf", "buscar en la web", "busca en google"
    };

    private String pendingCorrection = "";

    public LogiDesignEngine() {
        reset();
    }

    public void reset() {
        this.currentNiche = "";
        this.currentNombre = "";
        this.currentTelefono = "";
        this.currentDireccion = "";
        this.currentServicios = "";
        this.isWebCreated = false;
        this.pendingCorrection = "";
    }

    // Getters y Setters
    public String getCurrentNiche() { return currentNiche; }
    public void setCurrentNiche(String niche) { this.currentNiche = niche != null ? niche : ""; }

    public String getCurrentNombre() { return currentNombre; }
    public void setCurrentNombre(String nombre) { this.currentNombre = nombre != null ? nombre : ""; }

    public String getCurrentTelefono() { return currentTelefono; }
    public void setCurrentTelefono(String telefono) { this.currentTelefono = telefono != null ? telefono : ""; }

    public String getCurrentDireccion() { return currentDireccion; }
    public void setCurrentDireccion(String direccion) { this.currentDireccion = direccion != null ? direccion : ""; }

    public String getCurrentServicios() { return currentServicios; }
    public void setCurrentServicios(String servicios) { this.currentServicios = servicios != null ? servicios : ""; }

    public boolean isWebCreated() { return isWebCreated; }
    public void setWebCreated(boolean webCreated) { this.isWebCreated = webCreated; }

    public String processMessage(String userPrompt) {
        if (userPrompt == null || userPrompt.trim().isEmpty()) {
            return "Hola Diovar! Que quieres hacer hoy?";
        }

        String lower = userPrompt.toLowerCase().trim();

        // Comprobar saludo
        if (esSaludoPuro(lower)) {
            if (!currentNiche.isEmpty() && !isWebCreated) {
                return "Hola de nuevo, Diovar. Seguimos preparando la web para tu " + getNombreNichoAmigable(currentNiche) + ".\n\n" +
                        obtenerMensajePasoActual();
            }
            return "Hola Diovar, que quieres hacer hoy? Elige el sector de tu negocio:\n\n" +
                    "- Restaurante / Bar / Asador\n" +
                    "- Taller Mecanico\n" +
                    "- Veterinaria\n" +
                    "- Reformas & Obras\n" +
                    "- Abogados & Legal\n" +
                    "- Clinica Dental";
        }

        // Comprobar agradecimiento
        if (esAgradecimiento(lower)) {
            if (isWebCreated) {
                return "De nada. Si necesitas cambiar algun dato o crear otra web, dimelo.";
            }
            return "De nada. Dime que sector o negocio quieres crear.";
        }

        // Filtrar peticiones ajenas a paginas web
        if (esPeticionAjenaAWeb(lower)) {
            return "Entendido, Diovar. Mi funcion es crear paginas web para negocios locales.\n\nQuieres que empecemos con la web de tu negocio?";
        }

        // Gestion cuando la web ya fue creada en esta sesion
        if (isWebCreated) {
            String nuevoNicho = detectarNichoTexto(lower);

            boolean pideNueva = lower.contains("otra web") || lower.contains("nueva web")
                    || lower.contains("otra pagina") || lower.contains("nueva pagina")
                    || lower.contains("otro negocio") || lower.contains("nuevo negocio")
                    || lower.contains("crear otra") || lower.contains("empezar de nuevo");

            // Si solicita una nueva web o menciona un sector nuevo
            if (pideNueva || (!nuevoNicho.isEmpty() && !nuevoNicho.equals(currentNiche))) {
                reset();
                if (!nuevoNicho.isEmpty()) {
                    currentNiche = nuevoNicho;
                    return "Excelente! Vamos a disenar la pagina web profesional para tu " + getNombreNichoAmigable(currentNiche) + ".\n\n" +
                            "1. Cual es el nombre de tu negocio o marca?\n" +
                            "(Por ejemplo: 'Restaurante El Rincon', 'Talleres Gomez')";
                }
                return "Con mucho gusto! Vamos a crear una nueva pagina web desde cero.\n\n" +
                        "De que tipo de negocio te gustaria disenar la nueva web?\n\n" +
                        "- Restaurantes / Bares\n" +
                        "- Taller Mecanico\n" +
                        "- Veterinaria\n" +
                        "- Reformas & Obras\n" +
                        "- Abogados & Legal\n" +
                        "- Clinica Dental";
            }

            // Atender correccion pendiente previa
            if ("telefono".equals(pendingCorrection)) {
                String nuevoTel = extraerTelefono(userPrompt);
                if (nuevoTel != null) {
                    currentTelefono = nuevoTel;
                    pendingCorrection = "";
                    validarDatos();
                    return "Telefono actualizado a " + currentTelefono + " con exito!\n\n" +
                            "Tu web actualizada para " + getNombreNichoAmigable(currentNiche) + " esta lista:\n" +
                            "[LOGIDESIGN_WEB_READY:" + currentNiche + "|" + currentNombre + "|" + currentTelefono + "|" + currentDireccion + "|" + currentServicios + "]";
                }
            } else if ("nombre".equals(pendingCorrection)) {
                String nuevoNom = limpiarTexto(limpiarPrefijo(userPrompt));
                if (!nuevoNom.isEmpty()) {
                    currentNombre = nuevoNom;
                    pendingCorrection = "";
                    validarDatos();
                    return "Nombre actualizado a " + currentNombre + " con exito!\n\n" +
                            "Tu web actualizada para " + getNombreNichoAmigable(currentNiche) + " esta lista:\n" +
                            "[LOGIDESIGN_WEB_READY:" + currentNiche + "|" + currentNombre + "|" + currentTelefono + "|" + currentDireccion + "|" + currentServicios + "]";
                }
            } else if ("direccion".equals(pendingCorrection)) {
                String nuevaDir = limpiarTexto(limpiarPrefijo(userPrompt));
                if (!nuevaDir.isEmpty()) {
                    currentDireccion = nuevaDir;
                    pendingCorrection = "";
                    validarDatos();
                    return "Direccion actualizada a " + currentDireccion + " con exito!\n\n" +
                            "Tu web actualizada para " + getNombreNichoAmigable(currentNiche) + " esta lista:\n" +
                            "[LOGIDESIGN_WEB_READY:" + currentNiche + "|" + currentNombre + "|" + currentTelefono + "|" + currentDireccion + "|" + currentServicios + "]";
                }
            }

            // Permitir corregir telefono en la web ya terminada
            if (esIntencionCorregirTelefono(userPrompt, lower)) {
                String nuevoTel = extraerTelefono(userPrompt);
                if (nuevoTel != null) {
                    currentTelefono = nuevoTel;
                    pendingCorrection = "";
                    validarDatos();
                    return "Telefono actualizado a " + currentTelefono + " con exito!\n\n" +
                            "Tu web actualizada para " + getNombreNichoAmigable(currentNiche) + " esta lista:\n" +
                            "[LOGIDESIGN_WEB_READY:" + currentNiche + "|" + currentNombre + "|" + currentTelefono + "|" + currentDireccion + "|" + currentServicios + "]";
                } else {
                    pendingCorrection = "telefono";
                    return "Claro, no te preocupes. Indicame el nuevo numero de telefono o WhatsApp de contacto:";
                }
            }

            // Permitir corregir nombre en la web ya terminada
            if (esIntencionCorregirNombre(userPrompt, lower)) {
                String nuevoNom = extraerNombreDeCorreccion(userPrompt);
                if (!nuevoNom.isEmpty()) {
                    currentNombre = nuevoNom;
                    pendingCorrection = "";
                    validarDatos();
                    return "Nombre actualizado a " + currentNombre + " con exito!\n\n" +
                            "Tu web actualizada para " + getNombreNichoAmigable(currentNiche) + " esta lista:\n" +
                            "[LOGIDESIGN_WEB_READY:" + currentNiche + "|" + currentNombre + "|" + currentTelefono + "|" + currentDireccion + "|" + currentServicios + "]";
                } else {
                    pendingCorrection = "nombre";
                    return "Claro, no te preocupes. Indicame el nombre comercial correcto para tu negocio:";
                }
            }

            // Permitir corregir direccion en la web ya terminada
            if (esIntencionCorregirDireccion(userPrompt, lower)) {
                String nuevaDir = extraerDireccionDeCorreccion(userPrompt);
                if (!nuevaDir.isEmpty()) {
                    currentDireccion = nuevaDir;
                    pendingCorrection = "";
                    validarDatos();
                    return "Direccion actualizada a " + currentDireccion + " con exito!\n\n" +
                            "Tu web actualizada para " + getNombreNichoAmigable(currentNiche) + " esta lista:\n" +
                            "[LOGIDESIGN_WEB_READY:" + currentNiche + "|" + currentNombre + "|" + currentTelefono + "|" + currentDireccion + "|" + currentServicios + "]";
                } else {
                    pendingCorrection = "direccion";
                    return "Claro, no te preocupes. Indicame la direccion fisica o ciudad correcta:";
                }
            }
        }

        String nichoDetectado = detectarNichoTexto(lower);

        // Procesar datos si el mensaje contiene multiples lineas
        if (userPrompt.contains("\n")) {
            procesarLineas(userPrompt);
            if (currentNiche.isEmpty()) {
                String nichoDeducido = detectarNichoTexto((currentNombre + " " + currentServicios + " " + userPrompt).toLowerCase());
                if (!nichoDeducido.isEmpty()) {
                    currentNiche = nichoDeducido;
                } else if (!nichoDetectado.isEmpty()) {
                    currentNiche = nichoDetectado;
                } else {
                    currentNiche = "restaurantes";
                }
            }
            if (!currentNombre.isEmpty() && !currentTelefono.isEmpty()) {
                validarDatos();
                isWebCreated = true;
                return "Excelente! He recibido y verificado los 4 parametros clave de tu negocio:\n\n" +
                        "- Nombre: " + currentNombre + "\n" +
                        "- Telefono / WhatsApp: " + currentTelefono + "\n" +
                        "- Direccion: " + currentDireccion + "\n" +
                        "- Especialidades: " + currentServicios + "\n\n" +
                        "Tu pagina web para " + getNombreNichoAmigable(currentNiche) + " ha sido configurada con exito. Pulsa el boton abajo para visualizarla y probarla:\n" +
                        "[LOGIDESIGN_WEB_READY:" + currentNiche + "|" + currentNombre + "|" + currentTelefono + "|" + currentDireccion + "|" + currentServicios + "]";
            }
        }

        // Detectar si el usuario especifica el sector
        if (!nichoDetectado.isEmpty() && currentNiche.isEmpty()) {
            currentNiche = nichoDetectado;
            return "Excelente eleccion! Vamos a disenar la pagina web profesional para tu " + getNombreNichoAmigable(currentNiche) + ".\n\n" +
                    "1. Cual es el nombre de tu negocio o marca?\n" +
                    "(Por ejemplo: 'Restaurante El Rincon', 'Talleres Gomez')";
        }

        if (esPeticionCrearWeb(lower) && nichoDetectado.isEmpty() && currentNiche.isEmpty()) {
            return "De acuerdo. Me dedico a crear paginas web para negocios locales.\n\n" +
                    "De que sector o negocio es la web? (Restaurantes, Taller Mecanico, Veterinaria, Reformas, Abogados o Clinica Dental)";
        }

        if (currentNiche.isEmpty()) {
            return "Hola Diovar. Para empezar, dime sobre que negocio quieres hacer la pagina web:\n\n" +
                    "- Restaurante / Bar / Asador\n" +
                    "- Taller Mecanico\n" +
                    "- Veterinaria\n" +
                    "- Reformas & Obras\n" +
                    "- Abogados & Legal\n" +
                    "- Clinica Dental";
        }

        // Paso 1: Obtener nombre comercial
        if (currentNombre.isEmpty()) {
            if (esPeticionAyuda(lower)) {
                return "Te ayudo con gusto! Para comenzar a disenar la web de tu " + getNombreNichoAmigable(currentNiche) + ", solo dime como se llama tu negocio o empresa (por ejemplo: 'Restaurante El Rincon', 'Talleres Gomez'):";
            }

            if (esDireccionTexto(userPrompt) && currentDireccion.isEmpty()) {
                currentDireccion = limpiarTexto(limpiarPrefijo(userPrompt));
                return "Direccion anotada! Ahora, por favor indicame el nombre comercial o marca de tu negocio:";
            }

            if ((userPrompt.contains(",") || userPrompt.contains(" y ")) && currentServicios.isEmpty()
                    && !esNombreNegocioValido(userPrompt) && extraerTelefono(userPrompt) == null) {
                currentServicios = limpiarTexto(limpiarPrefijo(userPrompt));
                return "Servicios anotados! Ahora, por favor indicame el nombre comercial o marca de tu negocio:";
            }

            // Si envia nombre y telefono juntos en el mismo mensaje
            String telDetectado = extraerTelefono(userPrompt);
            if (telDetectado != null) {
                String soloNombre = userPrompt.replace(telDetectado, "")
                        .replaceAll("(?i)\\b(telefono|tel|whatsapp|numero|contacto)\\b[:,-]?", "")
                        .trim();
                soloNombre = soloNombre.replaceFirst("(?i)^(mi\\s+(negocio|empresa|local|marca)\\s+(se\\s+llama|es)\\s*)", "")
                        .replaceFirst("(?i)^(se\\s+llama|el\\s+nombre\\s+es|ponle|es|y)\\s*", "")
                        .replaceAll("[,\\-:]+$", "").trim();
                soloNombre = limpiarPrefijo(soloNombre);
                if (esNombreNegocioValido(soloNombre)) {
                    currentNombre = limpiarTexto(soloNombre);
                    currentTelefono = telDetectado;
                    return "Nombre (" + currentNombre + ") y telefono (" + currentTelefono + ") registrados!\n\n" +
                            "3. Cual es la direccion fisica o ciudad de tu negocio?\n" +
                            "(Si trabajas a domicilio o prefieres no incluirla, escribe 'omitir').";
                }
                if (currentTelefono.isEmpty() && userPrompt.replaceAll("[0-9\\s+\\-().]", "").length() < 3) {
                    currentTelefono = telDetectado;
                    return "Telefono registrado! Ahora, por favor indicame el nombre comercial o marca de tu negocio:";
                }
                return "Eso parece un numero de telefono. Para tu " + getNombreNichoAmigable(currentNiche) + ", por favor indicame primero el nombre comercial o marca de tu negocio:";
            }

            String[] sectores = {"restaurante", "restaurantes", "bar", "taller", "talleres", "abogado", "abogados", "reforma", "reformas", "veterinaria", "dental", "dentista"};
            boolean soloSector = lower.equals(currentNiche);
            for (String sec : sectores) {
                if (lower.equals(sec)) {
                    soloSector = true;
                    break;
                }
            }
            if (soloSector) {
                return "Ese es el tipo de negocio. Como se llama tu local o empresa? (Por ejemplo: 'Restaurante El Rincon', 'Talleres Gomez'):";
            }

            // Limpiar frases conversacionales como "se llama X", "el nombre es X", "ponle X"
            String candidatoNombre = userPrompt.trim()
                    .replaceFirst("(?i)^(mi\\s+(negocio|empresa|local|marca)\\s+(se\\s+llama|es)\\s*)", "")
                    .replaceFirst("(?i)^(se\\s+llama|el\\s+nombre\\s+es|ponle|quiero\\s+llamarl[oa])\\s*", "");
            candidatoNombre = limpiarPrefijo(candidatoNombre);

            if (esNombreNegocioValido(candidatoNombre)) {
                currentNombre = limpiarTexto(candidatoNombre);
                if (!currentTelefono.isEmpty()) {
                    if (currentDireccion.isEmpty()) {
                        return "Nombre registrado, " + currentNombre + "!\n\n" +
                                "3. Cual es la direccion fisica o ciudad de tu negocio?\n" +
                                "(Si trabajas a domicilio o prefieres no incluirla, escribe 'omitir').";
                    } else if (currentServicios.isEmpty()) {
                        return "Nombre registrado, " + currentNombre + "!\n\n" +
                                "4. Cuales son tus especialidades o servicios principales?\n" +
                                "(O escribe 'omitir' para usar las recomendadas de " + getNombreNichoAmigable(currentNiche) + ").";
                    } else {
                        validarDatos();
                        isWebCreated = true;
                        return "Excelente! He configurado la pagina web profesional para tu negocio:\n\n" +
                                "- Nombre: " + currentNombre + "\n" +
                                "- Telefono / WhatsApp: " + currentTelefono + "\n" +
                                "- Direccion: " + currentDireccion + "\n" +
                                "- Especialidades: " + currentServicios + "\n\n" +
                                "Tu pagina web para " + getNombreNichoAmigable(currentNiche) + " ha sido creada con exito. Pulsa el boton abajo para visualizarla y probarla:\n" +
                                "[LOGIDESIGN_WEB_READY:" + currentNiche + "|" + currentNombre + "|" + currentTelefono + "|" + currentDireccion + "|" + currentServicios + "]";
                    }
                }
                return "Genial, " + currentNombre + "!\n\n" +
                        "2. A que numero de telefono o WhatsApp podran contactarte tus clientes?\n" +
                        "";
            } else {
                return "Para tu " + getNombreNichoAmigable(currentNiche) + ", por favor indicame el nombre comercial o marca de tu negocio (ejemplo: 'Clinica Dental Basauri'):";
            }
        }

        // Paso 2: Obtener telefono o WhatsApp
        if (currentTelefono.isEmpty()) {
            if (esPreguntaSobreTelefono(lower)) {
                return "El telefono es indispensable para configurar los botones de llamada rapida y contacto por WhatsApp en tu pagina web.\n\n" +
                        "A que numero de contacto te gustaria asociarlo? (O escribe 'omitir' para usar uno provisional).";
            }

            if (esComandoOmitir(userPrompt)) {
                currentTelefono = "+34 600 000 000";
                return "Entendido! Asignaremos un telefono provisional (+34 600 000 000) que podras modificar en cualquier momento.\n\n" +
                        "3. Cual es la direccion fisica o ciudad de tu negocio?\n" +
                        "(Si trabajas a domicilio o prefieres no incluirla, escribe 'omitir').";
            }

            if (esIntencionCorregirNombre(userPrompt, lower)) {
                String nuevoNombre = extraerNombreDeCorreccion(userPrompt);
                if (!nuevoNombre.isEmpty()) {
                    currentNombre = nuevoNombre;
                    return "Nombre corregido a " + currentNombre + "!\n\n" +
                            "2. Ahora si, a que numero de telefono o WhatsApp podran contactarte tus clientes?\n" +
                            "";
                } else {
                    currentNombre = "";
                    return "Entendido, no te preocupes. Cual es el nombre comercial o marca correcto de tu negocio?";
                }
            }

            String tel = extraerTelefono(userPrompt);
            if (tel != null) {
                currentTelefono = tel;
                if (!currentDireccion.isEmpty() && !currentServicios.isEmpty()) {
                    validarDatos();
                    isWebCreated = true;
                    return "Excelente! He configurado la pagina web profesional para tu negocio:\n\n" +
                            "- Nombre: " + currentNombre + "\n" +
                            "- Telefono / WhatsApp: " + currentTelefono + "\n" +
                            "- Direccion: " + currentDireccion + "\n" +
                            "- Especialidades: " + currentServicios + "\n\n" +
                            "Tu pagina web para " + getNombreNichoAmigable(currentNiche) + " ha sido creada con exito. Pulsa el boton abajo para visualizarla y probarla:\n" +
                            "[LOGIDESIGN_WEB_READY:" + currentNiche + "|" + currentNombre + "|" + currentTelefono + "|" + currentDireccion + "|" + currentServicios + "]";
                }
                return "Telefono registrado con exito! (" + currentTelefono + ")\n\n" +
                        "3. Cual es la direccion fisica o ciudad de tu negocio?\n" +
                        "(Si trabajas a domicilio o prefieres no incluirla, escribe 'omitir').";
            } else {
                return "Para que los clientes puedan llamarte o escribirte por WhatsApp, el telefono es indispensable.\n\n" +
                        "Por favor, facilitame un numero de contacto valido para " + currentNombre + " (ejemplo: 600 123 456) o escribe 'omitir' para usar uno provisional:";
            }
        }

        // Paso 3: Obtener direccion o ciudad
        if (currentDireccion.isEmpty()) {
            if (esPreguntaSobreDireccion(lower)) {
                return "La direccion sirve para mostrar la ubicacion de tu local o definir tu zona de servicio.\n\n" +
                        "Cual es la direccion fisica o ciudad de tu negocio? (O escribe 'omitir' si trabajas a domicilio).";
            }

            // Atender correccion de telefono pendiente
            if ("telefono".equals(pendingCorrection)) {
                String tel = extraerTelefono(userPrompt);
                if (tel != null) {
                    currentTelefono = tel;
                    pendingCorrection = "";
                    return "Telefono corregido a " + currentTelefono + "!\n\n" +
                            "3. Ahora si, cual es la direccion fisica o ciudad de tu negocio?\n" +
                            "(Si trabajas a domicilio o prefieres no incluirla, escribe 'omitir').";
                }
            }

            // Comprobar si desea corregir el telefono durante el paso de direccion
            if (esIntencionCorregirTelefono(userPrompt, lower)) {
                String nuevoTel = extraerTelefono(userPrompt);
                if (nuevoTel != null) {
                    currentTelefono = nuevoTel;
                    pendingCorrection = "";
                    return "Telefono corregido a " + currentTelefono + "!\n\n" +
                            "3. Ahora si, cual es la direccion fisica o ciudad de tu negocio?\n" +
                            "(Si trabajas a domicilio o prefieres no incluirla, escribe 'omitir').";
                } else {
                    pendingCorrection = "telefono";
                    return "Entendido, no te preocupes. Cual es el numero de telefono o WhatsApp correcto?";
                }
            }

            // Comprobar si desea corregir el nombre durante el paso de direccion
            if (esIntencionExplicitaCorregirNombre(userPrompt, lower)) {
                String nuevoNombre = extraerNombreDeCorreccion(userPrompt);
                if (!nuevoNombre.isEmpty()) {
                    currentNombre = nuevoNombre;
                    return "Nombre corregido a " + currentNombre + "!\n\n" +
                            "3. Cual es la direccion fisica o ciudad de tu negocio?\n" +
                            "(Si trabajas a domicilio o prefieres no incluirla, escribe 'omitir').";
                } else {
                    currentNombre = "";
                    return "Entendido. Cual es el nombre comercial o marca correcto?";
                }
            }

            if (esComandoOmitir(userPrompt)) {
                currentDireccion = getDireccionPorDefecto(currentNiche);
            } else {
                String tel = extraerTelefono(userPrompt);
                if (tel != null && userPrompt.replaceAll("[0-9\\s+\\-().]", "").length() < 3) {
                    currentTelefono = tel;
                    return "Telefono actualizado a " + currentTelefono + "!\n\n" +
                            "3. Ahora si, cual es la direccion fisica o ciudad de tu negocio?\n" +
                            "(O escribe 'omitir').";
                } else if (userPrompt.trim().equalsIgnoreCase(currentNombre) || userPrompt.trim().equalsIgnoreCase(currentTelefono)) {
                    currentDireccion = getDireccionPorDefecto(currentNiche);
                } else {
                    currentDireccion = limpiarTexto(limpiarPrefijo(userPrompt));
                }
            }

            return "Direccion anotada!\n\n" +
                    "4. Cuales son tus especialidades o servicios principales?\n" +
                    "(Por ejemplo: 'Menu diario, asados' o escribe 'omitir' para usar las especialidades recomendadas de " + getNombreNichoAmigable(currentNiche) + ").";
        }

        // Paso 4: Obtener especialidades o servicios
        if (currentServicios.isEmpty()) {
            if (lower.contains("no se") || lower.contains("que servicios") || lower.contains("cuales") || lower.contains("recomiendas")) {
                currentServicios = getServiciosPorDefecto(currentNiche);
                validarDatos();
                isWebCreated = true;
                return "No te preocupes! He seleccionado las especialidades profesionales recomendadas para tu sector:\n\n" +
                        "- " + currentServicios + "\n\n" +
                        "Tu pagina web para " + getNombreNichoAmigable(currentNiche) + " ha sido creada con exito. Pulsa el boton abajo para visualizarla y probarla:\n" +
                        "[LOGIDESIGN_WEB_READY:" + currentNiche + "|" + currentNombre + "|" + currentTelefono + "|" + currentDireccion + "|" + currentServicios + "]";
            }

            // Atender correccion pendiente previa
            if ("telefono".equals(pendingCorrection)) {
                String tel = extraerTelefono(userPrompt);
                if (tel != null) {
                    currentTelefono = tel;
                    pendingCorrection = "";
                    return "Telefono corregido a " + currentTelefono + "!\n\n" +
                            "4. Cuales son tus especialidades o servicios principales?\n" +
                            "(O escribe 'omitir').";
                }
            } else if ("direccion".equals(pendingCorrection)) {
                String dir = limpiarTexto(limpiarPrefijo(userPrompt));
                if (!dir.isEmpty()) {
                    currentDireccion = dir;
                    pendingCorrection = "";
                    return "Direccion corregida a " + currentDireccion + "!\n\n" +
                            "4. Cuales son tus especialidades o servicios principales?\n" +
                            "(O escribe 'omitir').";
                }
            }

            // Comprobar si desea corregir el telefono durante servicios
            if (esIntencionCorregirTelefono(userPrompt, lower)) {
                String nuevoTel = extraerTelefono(userPrompt);
                if (nuevoTel != null) {
                    currentTelefono = nuevoTel;
                    pendingCorrection = "";
                    return "Telefono corregido a " + currentTelefono + "!\n\n" +
                            "4. Cuales son tus especialidades o servicios principales?\n" +
                            "(O escribe 'omitir').";
                } else {
                    pendingCorrection = "telefono";
                    return "Entendido. Cual es el numero de telefono o WhatsApp correcto?";
                }
            }

            // Comprobar si desea corregir la direccion durante servicios
            if (esIntencionCorregirDireccion(userPrompt, lower)) {
                String nuevaDir = extraerDireccionDeCorreccion(userPrompt);
                if (!nuevaDir.isEmpty()) {
                    currentDireccion = nuevaDir;
                    pendingCorrection = "";
                    return "Direccion corregida a " + currentDireccion + "!\n\n" +
                            "4. Cuales son tus especialidades o servicios principales?\n" +
                            "(O escribe 'omitir').";
                } else {
                    pendingCorrection = "direccion";
                    return "Entendido. Cual es la direccion fisica o ciudad correcta?";
                }
            }

            // Comprobar si desea corregir el nombre durante servicios
            if (esIntencionExplicitaCorregirNombre(userPrompt, lower)) {
                String nuevoNombre = extraerNombreDeCorreccion(userPrompt);
                if (!nuevoNombre.isEmpty()) {
                    currentNombre = nuevoNombre;
                    return "Nombre corregido a " + currentNombre + "!\n\n" +
                            "4. Cuales son tus especialidades o servicios principales?\n" +
                            "(O escribe 'omitir').";
                } else {
                    currentNombre = "";
                    return "Entendido. Cual es el nombre comercial o marca correcto?";
                }
            }

            if (esComandoOmitir(userPrompt)) {
                currentServicios = getServiciosPorDefecto(currentNiche);
            } else {
                if (userPrompt.trim().equalsIgnoreCase(currentNombre) || userPrompt.trim().equalsIgnoreCase(currentTelefono)) {
                    currentServicios = getServiciosPorDefecto(currentNiche);
                } else {
                    currentServicios = limpiarTexto(limpiarPrefijo(userPrompt));
                }
            }
        }

        // Finalizar creacion de la web
        validarDatos();
        isWebCreated = true;

        return "Excelente! He configurado la pagina web profesional para tu negocio:\n\n" +
                "- Nombre: " + currentNombre + "\n" +
                "- Telefono / WhatsApp: " + currentTelefono + "\n" +
                "- Direccion: " + currentDireccion + "\n" +
                "- Especialidades: " + currentServicios + "\n\n" +
                "Tu pagina web para " + getNombreNichoAmigable(currentNiche) + " ha sido creada con exito. Pulsa el boton abajo para visualizarla y probarla:\n" +
                "[LOGIDESIGN_WEB_READY:" + currentNiche + "|" + currentNombre + "|" + currentTelefono + "|" + currentDireccion + "|" + currentServicios + "]";
    }

    public void procesarLineas(String text) {
        if (text == null || text.trim().isEmpty()) return;

        String[] lineas = text.split("\n");
        List<String> limpias = new ArrayList<>();
        for (String l : lineas) {
            String t = l.trim();
            if (!t.isEmpty()) limpias.add(t);
        }
        if (limpias.isEmpty()) return;

        // Comprobar formato ordenado de 4 lineas
        if (limpias.size() == 4) {
            String l0 = limpiarPrefijo(limpias.get(0));
            String l1 = limpiarPrefijo(limpias.get(1));
            String l2 = limpiarPrefijo(limpias.get(2));
            String l3 = limpiarPrefijo(limpias.get(3));

            String telDetectado = extraerTelefono(l1);
            if (telDetectado == null) telDetectado = extraerTelefono(l0);

            if (telDetectado != null && esNombreNegocioValido(l0)) {
                currentNombre = limpiarTexto(l0);
                currentTelefono = telDetectado;
                currentDireccion = limpiarTexto(l2);
                currentServicios = limpiarTexto(l3);
                return;
            }
        }

        // Procesar linea por linea
        for (String l : limpias) {
            String clean = limpiarPrefijo(l);
            if (clean.isEmpty() || esSaludoOGenerico(clean)) continue;
            String lower = clean.toLowerCase();

            // Telefono
            String tel = extraerTelefono(clean);
            if (tel != null && currentTelefono.isEmpty()) {
                currentTelefono = tel;
                continue;
            }

            // Direccion
            if (lower.matches("^(3[.)\\-]|direccion|ciudad|ubicacion):?\\s*.*") || esDireccionTexto(clean)) {
                String val = clean.replaceFirst("^(?i)(3[.)\\-]|direccion|ciudad|ubicacion):?\\s*", "").trim();
                if (!val.isEmpty() && currentDireccion.isEmpty()) {
                    currentDireccion = limpiarTexto(val);
                    continue;
                }
            }

            // Nombre
            if (lower.matches("^(1[.)\\-]|nombre|negocio|empresa|marca):?\\s*.*")) {
                String val = clean.replaceFirst("^(?i)(1[.)\\-]|nombre|negocio|empresa|marca):?\\s*", "").trim();
                if (!val.isEmpty() && esNombreNegocioValido(val)) {
                    currentNombre = limpiarTexto(val);
                    continue;
                }
            }

            // Servicios
            if (lower.matches("^(4[.)\\-]|servicios?|especialidades?|platos?):?\\s*.*")) {
                String val = clean.replaceFirst("^(?i)(4[.)\\-]|servicios?|especialidades?|platos?):?\\s*", "").trim();
                if (!val.isEmpty()) {
                    currentServicios = limpiarTexto(val);
                    continue;
                }
            }

            // Lineas sin prefijo explicito
            boolean contieneKeyword = false;
            for (String kw : KEYWORDS_SERVICIOS) {
                if (lower.contains(kw)) {
                    contieneKeyword = true;
                    break;
                }
            }
            boolean pareceServicios = clean.contains(",") || clean.contains(" y ") || contieneKeyword;

            if (pareceServicios && currentServicios.isEmpty()) {
                currentServicios = limpiarTexto(clean);
            }
            else if (currentNombre.isEmpty() && esNombreNegocioValido(clean)) {
                currentNombre = limpiarTexto(clean);
            }
            else if (currentDireccion.isEmpty() && (clean.matches(".*[0-9]+.*") || esDireccionTexto(clean))) {
                currentDireccion = limpiarTexto(clean);
            }
            else if (currentServicios.isEmpty() && !clean.equalsIgnoreCase(currentNombre)) {
                currentServicios = limpiarTexto(clean);
            }
        }
    }

    public String extraerTelefono(String text) {
        if (text == null) return null;
        Pattern p = Pattern.compile("(\\+34\\s*|0034\\s*)?([6789][0-9\\s.-]{7,13}[0-9])");
        Matcher m = p.matcher(text.trim());
        if (m.find()) {
            String cand = m.group().trim();
            String digitsOnly = cand.replaceAll("[^0-9]", "");
            if (digitsOnly.length() == 9 || (digitsOnly.length() == 11 && digitsOnly.startsWith("34"))) {
                return cand;
            }
        }
        return null;
    }

    public String limpiarPrefijo(String s) {
        if (s == null) return "";
        return s.replaceFirst("^[1-4][.)\\-]?\\s*", "")
                .replaceFirst("^[-*~]+\\s*", "")
                .replaceFirst("^(?i)(nombre|negocio|telefono|whatsapp|direccion|ciudad|servicios?|especialidades?|platos?):?\\s*", "")
                .trim();
    }

    public String limpiarTexto(String input) {
        if (input == null) return "";
        return input.replaceAll("(?i)<script.*?>.*?</script>", "")
                .replaceAll("(?i)javascript:", "")
                .replaceAll("(?i)on[a-z]+\\s*=", "")
                .trim();
    }

    public boolean esDireccionTexto(String t) {
        if (t == null) return false;
        String lower = t.toLowerCase().trim();

        String[] vias = {"calle", "c/", "c.", "avda", "av.", "avenida", "plaza", "pza", "paseo", "poligono", "crta", "carretera", "barrio", "camino", "urb", "urbanizacion", "portal", "piso"};
        for (String via : vias) {
            if (lower.contains(via)) {
                return true;
            }
        }

        if (lower.matches(".*\\b[a-z]+\\s+[0-9]{1,4}\\b.*") && !lower.matches(".*[0-9]{8,}.*")) {
            if (!lower.startsWith("clinica") && !lower.startsWith("taller") && !lower.startsWith("restaurante")) {
                return true;
            }
        }

        return false;
    }

    public boolean esComandoOmitir(String text) {
        if (text == null) return false;
        String lower = text.toLowerCase().trim();
        String[] palabras = {
                "omitir", "omite", "omito", "saltar", "salta", "paso", "pasar",
                "siguiente", "ninguno", "ninguna", "no tengo", "no poner",
                "por defecto", "provisional", "recomenda", "de momento no",
                "luego", "mas tarde"
        };
        for (String p : palabras) {
            if (lower.contains(p)) {
                return true;
            }
        }
        return lower.equals("no") || lower.equals("nada") || lower.startsWith("sin ");
    }

    public String getDireccionPorDefecto(String n) {
        if (n == null) return "Servicio local y a domicilio";
        switch (n.toLowerCase().trim()) {
            case "abogados":
            case "dental":
                return "Atencion en despacho con cita previa";
            case "taller":
            case "reformas":
                return "Servicio local y a domicilio";
            case "veterinaria":
            case "restaurantes":
            default:
                return "Atencion presencial en local";
        }
    }

    public String getServiciosPorDefecto(String n) {
        if (n == null) return "Servicios profesionales garantizados";
        switch (n.toLowerCase().trim()) {
            case "taller":
                return "Mecanica general, diagnosis electronica y mantenimiento integral";
            case "veterinaria":
                return "Medicina general, vacunacion, cirugias y urgencias";
            case "reformas":
                return "Reformas integrales, albanileria, fontaneria y pintura";
            case "abogados":
                return "Asesoria juridica, derecho civil, laboral y penal";
            case "dental":
                return "Odontologia integral, ortodoncia, estetica dental e implantes";
            case "restaurantes":
            default:
                return "Cocina de autor, menu del dia y especialidades de temporada";
        }
    }

    public void validarDatos() {
        if (currentDireccion == null || currentDireccion.trim().isEmpty() 
            || currentDireccion.equalsIgnoreCase(currentTelefono) 
            || currentDireccion.equalsIgnoreCase(currentNombre)
            || currentDireccion.equalsIgnoreCase(currentNiche)) {
            currentDireccion = getDireccionPorDefecto(currentNiche);
        }
        if (currentServicios == null || currentServicios.trim().isEmpty() 
            || currentServicios.equalsIgnoreCase(currentTelefono) 
            || currentServicios.equalsIgnoreCase(currentNombre)
            || currentServicios.equalsIgnoreCase(currentNiche)) {
            currentServicios = getServiciosPorDefecto(currentNiche);
        }
    }

    public boolean esSaludoPuro(String text) {
        if (text == null) return false;
        String lower = text.toLowerCase().replaceAll("[,;.:!?¿¡]+", " ").trim().replaceAll("\\s+", " ");
        String padded = " " + lower + " ";
        String[] saludos = {
                "hola", "holas", "buenas", "buenos dias", "buenas tardes", "buenas noches",
                "que tal", "como estas", "como te va", "como andas", "como te encuentras",
                "saludos", "hey", "alo", "hello", "hi"
        };
        for (String s : saludos) {
            if (padded.contains(" " + s + " ")) {
                return detectarNichoTexto(lower).isEmpty();
            }
        }
        return false;
    }

    // Comprobar expresiones de cortesia
    public boolean esAgradecimiento(String lower) {
        if (lower == null) return false;
        String s = lower.trim().replaceAll("[,;.:!?]+", "");
        String[] gracias = {
                "muchas gracias", "muchisimas gracias", "gracias", "gracias amigo",
                "ok gracias", "vale gracias", "mil gracias", "perfecto gracias", "entendido gracias"
        };
        for (String g : gracias) {
            if (s.equals(g)) {
                return true;
            }
        }
        return false;
    }

    public boolean esPeticionAjenaAWeb(String text) {
        if (text == null) return false;
        String lower = text.toLowerCase().trim().replaceAll("^[?!\\s]+|[?!\\s]+$", "");

        for (String p : KEYWORDS_AJENAS) {
            if (Pattern.compile("\\b" + Pattern.quote(p) + "\\b").matcher(lower).find()) {
                return true;
            }
        }

        if (lower.contains("telefono") || lower.contains("whatsapp") || lower.contains("numero")
                || lower.contains("direccion") || lower.contains("ubicacion") || lower.contains("ciudad")
                || lower.contains("servicio") || lower.contains("nombre") || lower.contains("web")
                || lower.contains("pagina") || lower.contains("sitio")) {
            return false;
        }

        String[] preguntas = {"quien", "quienes", "que es", "como se hace", "cuando", "donde esta", "por que", "cual es el", "cual es la", "dime la hora", "dime el tiempo"};
        for (String pr : preguntas) {
            if (lower.startsWith(pr)) {
                return true;
            }
        }
        return false;
    }

    // Recordatorio del paso en curso
    public String obtenerMensajePasoActual() {
        if (currentNombre.isEmpty()) {
            return "1. Cual es el nombre de tu negocio o marca?\n(Por ejemplo: 'Restaurante El Rincon', 'Talleres Gomez')";
        } else if (currentTelefono.isEmpty()) {
            return "2. A que numero de telefono o WhatsApp podran contactarte tus clientes?\n(O escribe 'omitir').";
        } else if (currentDireccion.isEmpty()) {
            return "3. Cual es la direccion fisica o ciudad de tu negocio?\n(O escribe 'omitir').";
        } else {
            return "4. Cuales son tus especialidades o servicios principales?\n(O escribe 'omitir').";
        }
    }

    // Explicar necesidad del telefono
    public boolean esPreguntaSobreTelefono(String lower) {
        if (lower == null) return false;
        return (lower.contains("telefono") || lower.contains("whatsapp") || lower.contains("numero"))
                && (lower.contains("por que") || lower.contains("para que") || lower.contains("obligatorio") || lower.contains("necesitas"));
    }

    // Explicar necesidad de la direccion
    public boolean esPreguntaSobreDireccion(String lower) {
        if (lower == null) return false;
        return (lower.contains("direccion") || lower.contains("ciudad") || lower.contains("ubicacion"))
                && (lower.contains("por que") || lower.contains("para que") || lower.contains("obligatorio") || lower.contains("necesitas"));
    }

    // Comprobar peticion de ayuda o confusion
    public boolean esPeticionAyuda(String lower) {
        if (lower == null) return false;
        return lower.equals("ayuda") || lower.equals("no entiendo") || lower.equals("que hago")
                || lower.equals("como funciona") || lower.contains("no se que hacer");
    }

    public boolean esNombreNegocioValido(String text) {
        if (text == null) return false;
        String lower = text.toLowerCase().trim();
        if (lower.isEmpty() || lower.length() > 45) return false;
        String padded = " " + lower + " ";

        String[] palabrasWeb = {"web", "pagina", "apgina", "pagna", "pajina", "sitio", "diseno", "disena", "crear", "hacer", "haz", "app", "aplicacion"};
        for (String w : palabrasWeb) {
            if (padded.contains(" " + w + " ")) {
                return false;
            }
        }

        if (lower.matches("^(de|para|quiero|necesito|busca|busques|buscar|dime|hazme|puedes|podrias|ayuda|ayudame|como|que|quien|donde|por que|para que|no se|me gustaria|por favor|averigua|investiga|consulta|haz)(\\s+.*|$)")) {
            return false;
        }

        if (lower.matches("^(un|una|el|la|los|las)\\s+(de|que|un|una|para)\\b.*")) {
            return false;
        }
        if (lower.matches("^(un|una|el|la|los|las)\\s+(restaurante|restaurantes|bar|bares|cafeteria|taller|talleres|mecanico|reformas|construccion|abogado|abogados|legal|veterinaria|veterinario|clinica|dentista|dental)$")) {
            return false;
        }

        String[] genericos = {"dentista", "dentistas", "dental", "odontologia", "restaurante", "restaurantes", "bar", "bares", "cafeteria", "taller", "talleres", "mecanico", "reformas", "construccion", "abogado", "abogados", "legal", "veterinaria", "veterinario", "clinica"};
        for (String gen : genericos) {
            if (lower.equals(gen)) {
                return false;
            }
        }

        if (lower.contains(",")) return false;
        String[] frasesInvalidas = {"que busques", "que hagas", "que me digas", "una informacion", "porque", "para que", "no entiendo", "estoy probando", "de dentista", "de restaurante", "de taller", "de abogado", "de reformas", "de veterinaria"};
        for (String fr : frasesInvalidas) {
            if (padded.contains(" " + fr + " ")) {
                return false;
            }
        }

        if (esSaludoOGenerico(lower)) return false;

        return true;
    }

    public boolean esPeticionCrearWeb(String text) {
        if (text == null) return false;
        String padded = " " + text.toLowerCase().trim() + " ";
        String[] frases = {
                "pagina", "apgina", "pagna", "web", "sitio", "diseno web",
                "crear web", "hacer web", "hacer una web", "crear una web",
                "hacer una pagina", "crear una pagina", "quiero una web",
                "una web", "una pagina", "una apgina"
        };
        for (String f : frases) {
            if (padded.contains(" " + f + " ") || padded.contains(" " + f + "?") || padded.contains(" " + f + ".")) {
                return true;
            }
        }
        return false;
    }

    public boolean esSaludoOGenerico(String text) {
        if (text == null) return false;
        String lower = text.toLowerCase().trim();
        String[] inicios = {
                "hola", "buenas", "buenos dias", "buenas tardes", "buenas noches",
                "hey", "que tal", "saludos", "quiero hacer una pagina",
                "quiero una web", "hacer una web", "crear web", "necesito una web",
                "ok", "vale", "esta bien", "comenzar", "empezar", "ayuda", "ayudame"
        };
        for (String inicio : inicios) {
            if (lower.startsWith(inicio)) {
                return true;
            }
        }
        return false;
    }

    public String detectarNichoTexto(String lower) {
        if (lower == null) return "";
        if (lower.contains("restauran") || Pattern.compile("\\bbar(es)?\\b").matcher(lower).find() || lower.contains("comida") || lower.contains("pizza") || lower.contains("asado") || lower.contains("tapa") || lower.contains("cafeteria")) {
            return "restaurantes";
        } else if (lower.contains("taller") || lower.contains("mecanic") || lower.contains("coche") || lower.contains("auto") || lower.contains("motor") || lower.contains("chapa")) {
            return "taller";
        } else if (lower.contains("veterina") || lower.contains("mascota") || lower.contains("animal") || lower.contains("perro") || lower.contains("gato")) {
            return "veterinaria";
        } else if (lower.contains("reforma") || lower.contains("obra") || lower.contains("construc") || lower.contains("pintor") || lower.contains("fontaner")) {
            return "reformas";
        } else if (lower.contains("abogado") || lower.contains("legal") || lower.contains("despacho") || lower.contains("jurid") || lower.contains("bufete")) {
            return "abogados";
        } else if (lower.contains("dental") || lower.contains("dentist") || lower.contains("diente") || lower.contains("odontol") || lower.contains("sonrisa")) {
            return "dental";
        }
        return "";
    }

    public String getNombreNichoAmigable(String n) {
        if (n == null) return "Restaurante & Gastronomia";
        switch (n) {
            case "taller": return "Taller Mecanico & Automocion";
            case "veterinaria": return "Clinica Veterinaria & Cuidado Animal";
            case "reformas": return "Reformas Integrales & Construccion";
            case "abogados": return "Despacho de Abogados & Asesoria Legal";
            case "dental": return "Clinica Dental & Odontologia";
            case "restaurantes":
            default: return "Restaurante & Gastronomia";
        }
    }

    public boolean esIntencionExplicitaCorregirNombre(String text, String lower) {
        if (text == null || esComandoOmitir(text)) return false;
        return lower.contains("nombre") || lower.contains("hombre") || lower.contains("equivoc") || lower.contains("cambia") 
            || lower.contains("corrige") || lower.contains("corregir") || lower.contains("quise decir")
            || lower.contains("espera") || lower.contains("no era") || lower.contains("no es")
            || lower.startsWith("es ") || lower.startsWith("se llama ");
    }

    public boolean esIntencionCorregirNombre(String text, String lower) {
        if (text == null || esComandoOmitir(text)) return false;
        if (lower.contains("nombre") || lower.contains("hombre") || lower.contains("equivoc") || lower.contains("cambia") 
            || lower.contains("corrige") || lower.contains("corregir") || lower.contains("quise decir")
            || lower.contains("espera") || lower.contains("no era") || lower.contains("no es")
            || lower.startsWith("es ") || lower.startsWith("se llama ")) {
            return true;
        }
        if (currentNombre != null && !lower.matches(".*[0-9].*") && esNombreNegocioValido(text) && !esComandoOmitir(text)) {
            return true;
        }
        return false;
    }

    public boolean esIntencionCorregirTelefono(String text, String lower) {
        if (text == null || esComandoOmitir(text)) return false;
        boolean mencionaTelefono = lower.contains("telefono") || lower.contains("teléfono") 
                || lower.contains("whatsapp") || lower.contains("numero") || lower.contains("número");
        boolean mencionaCorreccion = lower.contains("equivoc") || lower.contains("cambia") 
                || lower.contains("corrige") || lower.contains("corregir") || lower.contains("no era") 
                || lower.contains("no es") || lower.contains("error");
        return (mencionaTelefono && mencionaCorreccion) || (mencionaTelefono && extraerTelefono(text) != null);
    }

    public String extraerNombreDeCorreccion(String text) {
        if (text == null) return "";
        String lower = text.toLowerCase().trim();
        if (lower.contains("necesito cambiar") || lower.contains("quiero cambiar")
                || lower.contains("puedo cambiar") || lower.contains("cambiar el nombre")
                || lower.endsWith("el nombre") || lower.endsWith("el nombre del negocio")
                || lower.equals("me equivoque") || lower.equals("me equivoque de nombre")) {
            if (!lower.contains(" a ") && !lower.contains(" por ") && !lower.contains(" es ") && !lower.contains("se llama ") && !lower.contains(":")) {
                return "";
            }
        }
        if (lower.matches(".*\\b(podemos|puedo|quiero|necesito|vamos\\s+a|debo|como)\\s+(corregir|cambiar|modificar)\\b.*")
                || lower.matches(".*\\b(perdon|disculpa|espera|me\\s+equivoque|error|no)[,!.]*\\s*(podemos|puedo|quiero|necesito)?\\s*(corregir|cambiar)?\\s*(el\\s+)?(nombre|hombre)?$")) {
            return "";
        }
        String s = text.trim();
        s = s.replaceFirst("(?i)^.*\\b(el\\s+nombre\\s+es|se\\s+llama|cambia(r)?\\s+(el\\s+)?nombre\\s+(a|por)?|corrige\\s+(el\\s+)?nombre\\s+(a|por)?|quise\\s+decir|era|es)\\s*[:,-]?\\s*", "");
        s = s.replaceFirst("(?i)^(espera|perdon|disculpa|me\\s+equivoque|me\\s+confundi|no|error)[,!.]*\\s*", "");
        s = s.replaceFirst("(?i)^.*\\b(el\\s+nombre\\s+es|se\\s+llama|es)\\s*[:,-]?\\s*", "");
        s = s.replaceFirst("(?i)^(podemos|puedo|quiero|necesito)\\s+(corregir|cambiar)\\s+(el\\s+)?(nombre|hombre)\\s*", "");
        s = limpiarPrefijo(s);
        s = limpiarTexto(s);
        String low = s.toLowerCase().replaceAll("[^a-z]", "");
        if (low.equals("meequivoque") || low.equals("espera") || low.equals("cambiaelnombre") || low.equals("elnombre") || low.equals("elhombre") || low.equals("corregirelnombre") || low.equals("corregirelhombre") || low.equals("delnegocio") || low.isEmpty()) {
            return "";
        }
        return s;
    }

    // Validar intencion de corregir direccion
    public boolean esIntencionCorregirDireccion(String text, String lower) {
        if (text == null || esComandoOmitir(text)) return false;
        boolean mencionaDir = lower.contains("direccion") || lower.contains("dirección") 
                || lower.contains("ubicacion") || lower.contains("ubicación");
        boolean mencionaCorreccion = lower.contains("equivoc") || lower.contains("cambia") 
                || lower.contains("corrige") || lower.contains("corregir") || lower.contains("no era") 
                || lower.contains("no es") || lower.contains("error");
        return (mencionaDir && mencionaCorreccion) || lower.startsWith("cambia la direccion") || lower.startsWith("cambiar direccion");
    }

    // Extraer nueva direccion del texto de correccion
    public String extraerDireccionDeCorreccion(String text) {
        if (text == null) return "";
        String lower = text.toLowerCase().trim();
        if (lower.contains("necesito cambiar") || lower.contains("quiero cambiar") || lower.endsWith("la direccion")) {
            if (!lower.contains(" a ") && !lower.contains(" por ") && !lower.contains(" es ") && !lower.contains(":")) {
                return "";
            }
        }
        String s = text.trim();
        s = s.replaceFirst("(?i)^.*\\b(la\\s+direccion\\s+es|cambia(r)?\\s+(la\\s+)?direccion\\s+(a|por)?|corrige\\s+(la\\s+)?direccion\\s+(a|por)?|quise\\s+decir|era|es)\\s*[:,-]?\\s*", "");
        s = s.replaceFirst("(?i)^(espera|perdon|disculpa|me\\s+equivoque|me\\s+confundi|no|error)[,!.]*\\s*", "");
        s = limpiarPrefijo(s);
        s = limpiarTexto(s);
        String low = s.toLowerCase().replaceAll("[^a-z]", "");
        if (low.equals("ladireccion") || low.equals("meequivoque") || low.isEmpty()) {
            return "";
        }
        return s;
    }
}
