package com.logidesignai;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class MotorLogiDesign {

    private String nichoActual = "";
    private String nombreActual = "";
    private String telefonoActual = "";
    private String direccionActual = "";
    private String serviciosActuales = "";
    private boolean webCreada = false;

    // Palabras clave para clasificar servicios y tematicas
    private static final String[] PALABRAS_CLAVE_DE_SERVICIOS = {
            "menu", "asado", "tapa", "pizza", "chapa", "freno", "aceite", "neumatico",
            "reforma", "pintura", "fontaneria", "juicio", "divorcio", "herencia", "laboral",
            "vacuna", "ecografia", "ortodoncia", "implante", "limpieza", "revision", "cirugia",
            "albanileria", "electricidad", "desparasitacion"
    };

    private static final String[] PALABRAS_CLAVE_AJENAS = {
            "chiste", "broma", "clima", "temperatura", "receta", "cocinar",
            "tarea", "matematicas", "ecuacion", "cancion", "pelicula", "noticia",
            "futbol", "juego", "poema", "un cuento", "traduce",
            "algoritmo", "dossier", "dosier", "leer pdf", "lee el pdf", "buscar en la web", "busca en google"
    };

    private String correccionPendiente = "";

    public MotorLogiDesign() {
        reiniciar();
    }

    public void reiniciar() {
        this.nichoActual = "";
        this.nombreActual = "";
        this.telefonoActual = "";
        this.direccionActual = "";
        this.serviciosActuales = "";
        this.webCreada = false;
        this.correccionPendiente = "";
    }

    // Getters y Setters
    public String obtenerNichoActual() { return nichoActual; }
    public void asignarNichoActual(String nicho) { this.nichoActual = nicho != null ? nicho : ""; }

    public String obtenerNombreActual() { return nombreActual; }
    public void asignarNombreActual(String nombre) { this.nombreActual = nombre != null ? nombre : ""; }

    public String obtenerTelefonoActual() { return telefonoActual; }
    public void asignarTelefonoActual(String telefono) { this.telefonoActual = telefono != null ? telefono : ""; }

    public String obtenerDireccionActual() { return direccionActual; }
    public void asignarDireccionActual(String direccion) { this.direccionActual = direccion != null ? direccion : ""; }

    public String obtenerServiciosActuales() { return serviciosActuales; }
    public void asignarServiciosActuales(String servicios) { this.serviciosActuales = servicios != null ? servicios : ""; }

    public boolean seHaCreadoLaWeb() { return webCreada; }
    public void marcarWebCreada(boolean estaCreada) { this.webCreada = estaCreada; }

    public String procesarMensaje(String mensajeDelUsuario) {
        if (mensajeDelUsuario == null || mensajeDelUsuario.trim().isEmpty()) {
            return "Hola Diovar! Que quieres hacer hoy?";
        }

        String textoEnMinusculas = mensajeDelUsuario.toLowerCase().trim();

        // Comprobar saludo
        if (esSaludoPuro(textoEnMinusculas)) {
            if (!nichoActual.isEmpty() && !webCreada) {
                return "Hola de nuevo, Diovar. Seguimos preparando la web para tu " + obtenerNombreVisibleDelNicho(nichoActual) + ".\n\n" +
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
        if (esAgradecimiento(textoEnMinusculas)) {
            if (webCreada) {
                return "De nada. Si necesitas cambiar algun dato o crear otra web, dimelo.";
            }
            return "De nada. Dime que sector o negocio quieres crear.";
        }

        // Filtrar peticiones ajenas a paginas web
        if (esPeticionAjenaAWeb(textoEnMinusculas)) {
            return "Entendido, Diovar. Mi funcion es crear paginas web para negocios locales.\n\nQuieres que empecemos con la web de tu negocio?";
        }

        // Gestion cuando la web ya fue creada en esta sesion
        if (webCreada) {
            String nuevoNicho = detectarNichoTexto(textoEnMinusculas);

            boolean pideNueva = textoEnMinusculas.contains("otra web") || textoEnMinusculas.contains("nueva web")
                    || textoEnMinusculas.contains("otra pagina") || textoEnMinusculas.contains("nueva pagina")
                    || textoEnMinusculas.contains("otro negocio") || textoEnMinusculas.contains("nuevo negocio")
                    || textoEnMinusculas.contains("crear otra") || textoEnMinusculas.contains("empezar de nuevo");

            // Si solicita una nueva web o menciona un sector nuevo
            if (pideNueva || (!nuevoNicho.isEmpty() && !nuevoNicho.equals(nichoActual))) {
                reiniciar();
                if (!nuevoNicho.isEmpty()) {
                    nichoActual = nuevoNicho;
                    return "Excelente! Vamos a disenar la pagina web profesional para tu " + obtenerNombreVisibleDelNicho(nichoActual) + ".\n\n" +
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
            if ("telefono".equals(correccionPendiente)) {
                String nuevoTel = extraerTelefono(mensajeDelUsuario);
                if (nuevoTel != null) {
                    telefonoActual = nuevoTel;
                    correccionPendiente = "";
                    validarDatos();
                    return "Telefono actualizado a " + telefonoActual + " con exito!\n\n" +
                            "Tu web actualizada para " + obtenerNombreVisibleDelNicho(nichoActual) + " esta lista:\n" +
                            "[LOGIDESIGN_WEB_READY:" + nichoActual + "|" + nombreActual + "|" + telefonoActual + "|" + direccionActual + "|" + serviciosActuales + "]";
                }
            } else if ("nombre".equals(correccionPendiente)) {
                String nuevoNom = limpiarTexto(limpiarPrefijo(mensajeDelUsuario));
                if (!nuevoNom.isEmpty()) {
                    nombreActual = nuevoNom;
                    correccionPendiente = "";
                    validarDatos();
                    return "Nombre actualizado a " + nombreActual + " con exito!\n\n" +
                            "Tu web actualizada para " + obtenerNombreVisibleDelNicho(nichoActual) + " esta lista:\n" +
                            "[LOGIDESIGN_WEB_READY:" + nichoActual + "|" + nombreActual + "|" + telefonoActual + "|" + direccionActual + "|" + serviciosActuales + "]";
                }
            } else if ("direccion".equals(correccionPendiente)) {
                String nuevaDir = limpiarTexto(limpiarPrefijo(mensajeDelUsuario));
                if (!nuevaDir.isEmpty()) {
                    direccionActual = nuevaDir;
                    correccionPendiente = "";
                    validarDatos();
                    return "Direccion actualizada a " + direccionActual + " con exito!\n\n" +
                            "Tu web actualizada para " + obtenerNombreVisibleDelNicho(nichoActual) + " esta lista:\n" +
                            "[LOGIDESIGN_WEB_READY:" + nichoActual + "|" + nombreActual + "|" + telefonoActual + "|" + direccionActual + "|" + serviciosActuales + "]";
                }
            }

            // Permitir corregir telefono en la web ya terminada
            if (esIntencionCorregirTelefono(mensajeDelUsuario, textoEnMinusculas)) {
                String nuevoTel = extraerTelefono(mensajeDelUsuario);
                if (nuevoTel != null) {
                    telefonoActual = nuevoTel;
                    correccionPendiente = "";
                    validarDatos();
                    return "Telefono actualizado a " + telefonoActual + " con exito!\n\n" +
                            "Tu web actualizada para " + obtenerNombreVisibleDelNicho(nichoActual) + " esta lista:\n" +
                            "[LOGIDESIGN_WEB_READY:" + nichoActual + "|" + nombreActual + "|" + telefonoActual + "|" + direccionActual + "|" + serviciosActuales + "]";
                } else {
                    correccionPendiente = "telefono";
                    return "Claro, no te preocupes. Indicame el nuevo numero de telefono o WhatsApp de contacto:";
                }
            }

            // Permitir corregir nombre en la web ya terminada
            if (esIntencionCorregirNombre(mensajeDelUsuario, textoEnMinusculas)) {
                String nuevoNom = extraerNombreDeCorreccion(mensajeDelUsuario);
                if (!nuevoNom.isEmpty()) {
                    nombreActual = nuevoNom;
                    correccionPendiente = "";
                    validarDatos();
                    return "Nombre actualizado a " + nombreActual + " con exito!\n\n" +
                            "Tu web actualizada para " + obtenerNombreVisibleDelNicho(nichoActual) + " esta lista:\n" +
                            "[LOGIDESIGN_WEB_READY:" + nichoActual + "|" + nombreActual + "|" + telefonoActual + "|" + direccionActual + "|" + serviciosActuales + "]";
                } else {
                    correccionPendiente = "nombre";
                    return "Claro, no te preocupes. Indicame el nombre comercial correcto para tu negocio:";
                }
            }

            // Permitir corregir direccion en la web ya terminada
            if (esIntencionCorregirDireccion(mensajeDelUsuario, textoEnMinusculas)) {
                String nuevaDir = extraerDireccionDeCorreccion(mensajeDelUsuario);
                if (!nuevaDir.isEmpty()) {
                    direccionActual = nuevaDir;
                    correccionPendiente = "";
                    validarDatos();
                    return "Direccion actualizada a " + direccionActual + " con exito!\n\n" +
                            "Tu web actualizada para " + obtenerNombreVisibleDelNicho(nichoActual) + " esta lista:\n" +
                            "[LOGIDESIGN_WEB_READY:" + nichoActual + "|" + nombreActual + "|" + telefonoActual + "|" + direccionActual + "|" + serviciosActuales + "]";
                } else {
                    correccionPendiente = "direccion";
                    return "Claro, no te preocupes. Indicame la direccion fisica o ciudad correcta:";
                }
            }
        }

        String nichoDetectado = detectarNichoTexto(textoEnMinusculas);

        // Procesar datos si el mensaje contiene multiples lineas
        if (mensajeDelUsuario.contains("\n")) {
            procesarLineas(mensajeDelUsuario);
            if (nichoActual.isEmpty()) {
                String nichoDeducido = detectarNichoTexto((nombreActual + " " + serviciosActuales + " " + mensajeDelUsuario).toLowerCase());
                if (!nichoDeducido.isEmpty()) {
                    nichoActual = nichoDeducido;
                } else if (!nichoDetectado.isEmpty()) {
                    nichoActual = nichoDetectado;
                } else {
                    nichoActual = "restaurantes";
                }
            }
            if (!nombreActual.isEmpty() && !telefonoActual.isEmpty()) {
                validarDatos();
                webCreada = true;
                return "Excelente! He recibido y verificado los 4 parametros clave de tu negocio:\n\n" +
                        "- Nombre: " + nombreActual + "\n" +
                        "- Telefono / WhatsApp: " + telefonoActual + "\n" +
                        "- Direccion: " + direccionActual + "\n" +
                        "- Especialidades: " + serviciosActuales + "\n\n" +
                        "Tu pagina web para " + obtenerNombreVisibleDelNicho(nichoActual) + " ha sido configurada con exito. Pulsa el boton abajo para visualizarla y probarla:\n" +
                        "[LOGIDESIGN_WEB_READY:" + nichoActual + "|" + nombreActual + "|" + telefonoActual + "|" + direccionActual + "|" + serviciosActuales + "]";
            }
        }

        // Detectar si el usuario especifica el sector
        if (!nichoDetectado.isEmpty() && nichoActual.isEmpty()) {
            nichoActual = nichoDetectado;
            return "Excelente eleccion! Vamos a disenar la pagina web profesional para tu " + obtenerNombreVisibleDelNicho(nichoActual) + ".\n\n" +
                    "1. Cual es el nombre de tu negocio o marca?\n" +
                    "(Por ejemplo: 'Restaurante El Rincon', 'Talleres Gomez')";
        }

        if (esPeticionCrearWeb(textoEnMinusculas) && nichoDetectado.isEmpty() && nichoActual.isEmpty()) {
            return "De acuerdo. Me dedico a crear paginas web para negocios locales.\n\n" +
                    "De que sector o negocio es la web? (Restaurantes, Taller Mecanico, Veterinaria, Reformas, Abogados o Clinica Dental)";
        }

        if (nichoActual.isEmpty()) {
            return "Hola Diovar. Para empezar, dime sobre que negocio quieres hacer la pagina web:\n\n" +
                    "- Restaurante / Bar / Asador\n" +
                    "- Taller Mecanico\n" +
                    "- Veterinaria\n" +
                    "- Reformas & Obras\n" +
                    "- Abogados & Legal\n" +
                    "- Clinica Dental";
        }

        // Paso 1: Obtener nombre comercial
        if (nombreActual.isEmpty()) {
            if (esPeticionAyuda(textoEnMinusculas)) {
                return "Te ayudo con gusto! Para comenzar a disenar la web de tu " + obtenerNombreVisibleDelNicho(nichoActual) + ", solo dime como se llama tu negocio o empresa (por ejemplo: 'Restaurante El Rincon', 'Talleres Gomez'):";
            }

            if (esDireccionTexto(mensajeDelUsuario) && direccionActual.isEmpty()) {
                direccionActual = limpiarTexto(limpiarPrefijo(mensajeDelUsuario));
                return "Direccion anotada! Ahora, por favor indicame el nombre comercial o marca de tu negocio:";
            }

            if ((mensajeDelUsuario.contains(",") || mensajeDelUsuario.contains(" y ")) && serviciosActuales.isEmpty()
                    && !esNombreNegocioValido(mensajeDelUsuario) && extraerTelefono(mensajeDelUsuario) == null) {
                serviciosActuales = limpiarTexto(limpiarPrefijo(mensajeDelUsuario));
                return "Servicios anotados! Ahora, por favor indicame el nombre comercial o marca de tu negocio:";
            }

            // Si envia nombre y telefono juntos en el mismo mensaje
            String telDetectado = extraerTelefono(mensajeDelUsuario);
            if (telDetectado != null) {
                String soloNombre = mensajeDelUsuario.replace(telDetectado, "")
                        .replaceAll("(?i)\\b(telefono|tel|whatsapp|numero|contacto)\\b[:,-]?", "")
                        .trim();
                soloNombre = soloNombre.replaceFirst("(?i)^(mi\\s+(negocio|empresa|local|marca)\\s+(se\\s+llama|es)\\s*)", "")
                        .replaceFirst("(?i)^(se\\s+llama|el\\s+nombre\\s+es|ponle|es|y)\\s*", "")
                        .replaceAll("[,\\-:]+$", "").trim();
                soloNombre = limpiarPrefijo(soloNombre);
                if (esNombreNegocioValido(soloNombre)) {
                    nombreActual = limpiarTexto(soloNombre);
                    telefonoActual = telDetectado;
                    return "Nombre (" + nombreActual + ") y telefono (" + telefonoActual + ") registrados!\n\n" +
                            "3. Cual es la direccion fisica o ciudad de tu negocio?\n" +
                            "(Si trabajas a domicilio o prefieres no incluirla, escribe 'omitir').";
                }
                if (telefonoActual.isEmpty() && mensajeDelUsuario.replaceAll("[0-9\\s+\\-().]", "").length() < 3) {
                    telefonoActual = telDetectado;
                    return "Telefono registrado! Ahora, por favor indicame el nombre comercial o marca de tu negocio:";
                }
                return "Eso parece un numero de telefono. Para tu " + obtenerNombreVisibleDelNicho(nichoActual) + ", por favor indicame primero el nombre comercial o marca de tu negocio:";
            }

            String[] sectores = {"restaurante", "restaurantes", "bar", "taller", "talleres", "abogado", "abogados", "reforma", "reformas", "veterinaria", "dental", "dentista"};
            boolean soloSector = textoEnMinusculas.equals(nichoActual);
            for (String sec : sectores) {
                if (textoEnMinusculas.equals(sec)) {
                    soloSector = true;
                    break;
                }
            }
            if (soloSector) {
                return "Ese es el tipo de negocio. Como se llama tu local o empresa? (Por ejemplo: 'Restaurante El Rincon', 'Talleres Gomez'):";
            }

            // Limpiar frases conversacionales como "se llama X", "el nombre es X", "ponle X"
            String candidatoNombre = mensajeDelUsuario.trim()
                    .replaceFirst("(?i)^(mi\\s+(negocio|empresa|local|marca)\\s+(se\\s+llama|es)\\s*)", "")
                    .replaceFirst("(?i)^(se\\s+llama|el\\s+nombre\\s+es|ponle|quiero\\s+llamarl[oa])\\s*", "");
            candidatoNombre = limpiarPrefijo(candidatoNombre);

            if (esNombreNegocioValido(candidatoNombre)) {
                nombreActual = limpiarTexto(candidatoNombre);
                if (!telefonoActual.isEmpty()) {
                    if (direccionActual.isEmpty()) {
                        return "Nombre registrado, " + nombreActual + "!\n\n" +
                                "3. Cual es la direccion fisica o ciudad de tu negocio?\n" +
                                "(Si trabajas a domicilio o prefieres no incluirla, escribe 'omitir').";
                    } else if (serviciosActuales.isEmpty()) {
                        return "Nombre registrado, " + nombreActual + "!\n\n" +
                                "4. Cuales son tus especialidades o servicios principales?\n" +
                                "(O escribe 'omitir' para usar las recomendadas de " + obtenerNombreVisibleDelNicho(nichoActual) + ").";
                    } else {
                        validarDatos();
                        webCreada = true;
                        return "Excelente! He configurado la pagina web profesional para tu negocio:\n\n" +
                                "- Nombre: " + nombreActual + "\n" +
                                "- Telefono / WhatsApp: " + telefonoActual + "\n" +
                                "- Direccion: " + direccionActual + "\n" +
                                "- Especialidades: " + serviciosActuales + "\n\n" +
                                "Tu pagina web para " + obtenerNombreVisibleDelNicho(nichoActual) + " ha sido creada con exito. Pulsa el boton abajo para visualizarla y probarla:\n" +
                                "[LOGIDESIGN_WEB_READY:" + nichoActual + "|" + nombreActual + "|" + telefonoActual + "|" + direccionActual + "|" + serviciosActuales + "]";
                    }
                }
                return "Genial, " + nombreActual + "!\n\n" +
                        "2. A que numero de telefono o WhatsApp podran contactarte tus clientes?\n" +
                        "";
            } else {
                return "Para tu " + obtenerNombreVisibleDelNicho(nichoActual) + ", por favor indicame el nombre comercial o marca de tu negocio (ejemplo: 'Clinica Dental Basauri'):";
            }
        }

        // Paso 2: Obtener telefono o WhatsApp
        if (telefonoActual.isEmpty()) {
            if (esPreguntaSobreTelefono(textoEnMinusculas)) {
                return "El telefono es indispensable para configurar los botones de llamada rapida y contacto por WhatsApp en tu pagina web.\n\n" +
                        "A que numero de contacto te gustaria asociarlo? (O escribe 'omitir' para usar uno provisional).";
            }

            if (esComandoOmitir(mensajeDelUsuario)) {
                telefonoActual = "+34 600 000 000";
                return "Entendido! Asignaremos un telefono provisional (+34 600 000 000) que podras modificar en cualquier momento.\n\n" +
                        "3. Cual es la direccion fisica o ciudad de tu negocio?\n" +
                        "(Si trabajas a domicilio o prefieres no incluirla, escribe 'omitir').";
            }

            if (esIntencionCorregirNombre(mensajeDelUsuario, textoEnMinusculas)) {
                String nuevoNombre = extraerNombreDeCorreccion(mensajeDelUsuario);
                if (!nuevoNombre.isEmpty()) {
                    nombreActual = nuevoNombre;
                    return "Nombre corregido a " + nombreActual + "!\n\n" +
                            "2. Ahora si, a que numero de telefono o WhatsApp podran contactarte tus clientes?\n" +
                            "";
                } else {
                    nombreActual = "";
                    return "Entendido, no te preocupes. Cual es el nombre comercial o marca correcto de tu negocio?";
                }
            }

            String tel = extraerTelefono(mensajeDelUsuario);
            if (tel != null) {
                telefonoActual = tel;
                if (!direccionActual.isEmpty() && !serviciosActuales.isEmpty()) {
                    validarDatos();
                    webCreada = true;
                    return "Excelente! He configurado la pagina web profesional para tu negocio:\n\n" +
                            "- Nombre: " + nombreActual + "\n" +
                            "- Telefono / WhatsApp: " + telefonoActual + "\n" +
                            "- Direccion: " + direccionActual + "\n" +
                            "- Especialidades: " + serviciosActuales + "\n\n" +
                            "Tu pagina web para " + obtenerNombreVisibleDelNicho(nichoActual) + " ha sido creada con exito. Pulsa el boton abajo para visualizarla y probarla:\n" +
                            "[LOGIDESIGN_WEB_READY:" + nichoActual + "|" + nombreActual + "|" + telefonoActual + "|" + direccionActual + "|" + serviciosActuales + "]";
                }
                return "Telefono registrado con exito! (" + telefonoActual + ")\n\n" +
                        "3. Cual es la direccion fisica o ciudad de tu negocio?\n" +
                        "(Si trabajas a domicilio o prefieres no incluirla, escribe 'omitir').";
            } else {
                return "Para que los clientes puedan llamarte o escribirte por WhatsApp, el telefono es indispensable.\n\n" +
                        "Por favor, facilitame un numero de contacto valido para " + nombreActual + " (ejemplo: 600 123 456) o escribe 'omitir' para usar uno provisional:";
            }
        }

        // Paso 3: Obtener direccion o ciudad
        if (direccionActual.isEmpty()) {
            if (esPreguntaSobreDireccion(textoEnMinusculas)) {
                return "La direccion sirve para mostrar la ubicacion de tu local o definir tu zona de servicio.\n\n" +
                        "Cual es la direccion fisica o ciudad de tu negocio? (O escribe 'omitir' si trabajas a domicilio).";
            }

            // Atender correccion de telefono pendiente
            if ("telefono".equals(correccionPendiente)) {
                String tel = extraerTelefono(mensajeDelUsuario);
                if (tel != null) {
                    telefonoActual = tel;
                    correccionPendiente = "";
                    return "Telefono corregido a " + telefonoActual + "!\n\n" +
                            "3. Ahora si, cual es la direccion fisica o ciudad de tu negocio?\n" +
                            "(Si trabajas a domicilio o prefieres no incluirla, escribe 'omitir').";
                }
            }

            // Comprobar si desea corregir el telefono durante el paso de direccion
            if (esIntencionCorregirTelefono(mensajeDelUsuario, textoEnMinusculas)) {
                String nuevoTel = extraerTelefono(mensajeDelUsuario);
                if (nuevoTel != null) {
                    telefonoActual = nuevoTel;
                    correccionPendiente = "";
                    return "Telefono corregido a " + telefonoActual + "!\n\n" +
                            "3. Ahora si, cual es la direccion fisica o ciudad de tu negocio?\n" +
                            "(Si trabajas a domicilio o prefieres no incluirla, escribe 'omitir').";
                } else {
                    correccionPendiente = "telefono";
                    return "Entendido, no te preocupes. Cual es el numero de telefono o WhatsApp correcto?";
                }
            }

            // Comprobar si desea corregir el nombre durante el paso de direccion
            if (esIntencionExplicitaCorregirNombre(mensajeDelUsuario, textoEnMinusculas)) {
                String nuevoNombre = extraerNombreDeCorreccion(mensajeDelUsuario);
                if (!nuevoNombre.isEmpty()) {
                    nombreActual = nuevoNombre;
                    return "Nombre corregido a " + nombreActual + "!\n\n" +
                            "3. Cual es la direccion fisica o ciudad de tu negocio?\n" +
                            "(Si trabajas a domicilio o prefieres no incluirla, escribe 'omitir').";
                } else {
                    nombreActual = "";
                    return "Entendido. Cual es el nombre comercial o marca correcto?";
                }
            }

            if (esComandoOmitir(mensajeDelUsuario)) {
                direccionActual = obtenerDireccionPorDefecto(nichoActual);
            } else {
                String tel = extraerTelefono(mensajeDelUsuario);
                if (tel != null && mensajeDelUsuario.replaceAll("[0-9\\s+\\-().]", "").length() < 3) {
                    telefonoActual = tel;
                    return "Telefono actualizado a " + telefonoActual + "!\n\n" +
                            "3. Ahora si, cual es la direccion fisica o ciudad de tu negocio?\n" +
                            "(O escribe 'omitir').";
                } else if (mensajeDelUsuario.trim().equalsIgnoreCase(nombreActual) || mensajeDelUsuario.trim().equalsIgnoreCase(telefonoActual)) {
                    direccionActual = obtenerDireccionPorDefecto(nichoActual);
                } else {
                    direccionActual = limpiarTexto(limpiarPrefijo(mensajeDelUsuario));
                }
            }

            return "Direccion anotada!\n\n" +
                    "4. Cuales son tus especialidades o servicios principales?\n" +
                    "(Por ejemplo: 'Menu diario, asados' o escribe 'omitir' para usar las especialidades recomendadas de " + obtenerNombreVisibleDelNicho(nichoActual) + ").";
        }

        // Paso 4: Obtener especialidades o servicios
        if (serviciosActuales.isEmpty()) {
            if (textoEnMinusculas.contains("no se") || textoEnMinusculas.contains("que servicios") || textoEnMinusculas.contains("cuales") || textoEnMinusculas.contains("recomiendas")) {
                serviciosActuales = obtenerServiciosPorDefecto(nichoActual);
                validarDatos();
                webCreada = true;
                return "No te preocupes! He seleccionado las especialidades profesionales recomendadas para tu sector:\n\n" +
                        "- " + serviciosActuales + "\n\n" +
                        "Tu pagina web para " + obtenerNombreVisibleDelNicho(nichoActual) + " ha sido creada con exito. Pulsa el boton abajo para visualizarla y probarla:\n" +
                        "[LOGIDESIGN_WEB_READY:" + nichoActual + "|" + nombreActual + "|" + telefonoActual + "|" + direccionActual + "|" + serviciosActuales + "]";
            }

            // Atender correccion pendiente previa
            if ("telefono".equals(correccionPendiente)) {
                String tel = extraerTelefono(mensajeDelUsuario);
                if (tel != null) {
                    telefonoActual = tel;
                    correccionPendiente = "";
                    return "Telefono corregido a " + telefonoActual + "!\n\n" +
                            "4. Cuales son tus especialidades o servicios principales?\n" +
                            "(O escribe 'omitir').";
                }
            } else if ("direccion".equals(correccionPendiente)) {
                String dir = limpiarTexto(limpiarPrefijo(mensajeDelUsuario));
                if (!dir.isEmpty()) {
                    direccionActual = dir;
                    correccionPendiente = "";
                    return "Direccion corregida a " + direccionActual + "!\n\n" +
                            "4. Cuales son tus especialidades o servicios principales?\n" +
                            "(O escribe 'omitir').";
                }
            }

            // Comprobar si desea corregir el telefono durante servicios
            if (esIntencionCorregirTelefono(mensajeDelUsuario, textoEnMinusculas)) {
                String nuevoTel = extraerTelefono(mensajeDelUsuario);
                if (nuevoTel != null) {
                    telefonoActual = nuevoTel;
                    correccionPendiente = "";
                    return "Telefono corregido a " + telefonoActual + "!\n\n" +
                            "4. Cuales son tus especialidades o servicios principales?\n" +
                            "(O escribe 'omitir').";
                } else {
                    correccionPendiente = "telefono";
                    return "Entendido. Cual es el numero de telefono o WhatsApp correcto?";
                }
            }

            // Comprobar si desea corregir la direccion durante servicios
            if (esIntencionCorregirDireccion(mensajeDelUsuario, textoEnMinusculas)) {
                String nuevaDir = extraerDireccionDeCorreccion(mensajeDelUsuario);
                if (!nuevaDir.isEmpty()) {
                    direccionActual = nuevaDir;
                    correccionPendiente = "";
                    return "Direccion corregida a " + direccionActual + "!\n\n" +
                            "4. Cuales son tus especialidades o servicios principales?\n" +
                            "(O escribe 'omitir').";
                } else {
                    correccionPendiente = "direccion";
                    return "Entendido. Cual es la direccion fisica o ciudad correcta?";
                }
            }

            // Comprobar si desea corregir el nombre durante servicios
            if (esIntencionExplicitaCorregirNombre(mensajeDelUsuario, textoEnMinusculas)) {
                String nuevoNombre = extraerNombreDeCorreccion(mensajeDelUsuario);
                if (!nuevoNombre.isEmpty()) {
                    nombreActual = nuevoNombre;
                    return "Nombre corregido a " + nombreActual + "!\n\n" +
                            "4. Cuales son tus especialidades o servicios principales?\n" +
                            "(O escribe 'omitir').";
                } else {
                    nombreActual = "";
                    return "Entendido. Cual es el nombre comercial o marca correcto?";
                }
            }

            if (esComandoOmitir(mensajeDelUsuario)) {
                serviciosActuales = obtenerServiciosPorDefecto(nichoActual);
            } else {
                if (mensajeDelUsuario.trim().equalsIgnoreCase(nombreActual) || mensajeDelUsuario.trim().equalsIgnoreCase(telefonoActual)) {
                    serviciosActuales = obtenerServiciosPorDefecto(nichoActual);
                } else {
                    serviciosActuales = limpiarTexto(limpiarPrefijo(mensajeDelUsuario));
                }
            }
        }

        // Finalizar creacion de la web
        validarDatos();
        webCreada = true;

        return "Excelente! He configurado la pagina web profesional para tu negocio:\n\n" +
                "- Nombre: " + nombreActual + "\n" +
                "- Telefono / WhatsApp: " + telefonoActual + "\n" +
                "- Direccion: " + direccionActual + "\n" +
                "- Especialidades: " + serviciosActuales + "\n\n" +
                "Tu pagina web para " + obtenerNombreVisibleDelNicho(nichoActual) + " ha sido creada con exito. Pulsa el boton abajo para visualizarla y probarla:\n" +
                "[LOGIDESIGN_WEB_READY:" + nichoActual + "|" + nombreActual + "|" + telefonoActual + "|" + direccionActual + "|" + serviciosActuales + "]";
    }

    public void procesarLineas(String texto) {
        if (texto == null || texto.trim().isEmpty()) return;

        String[] lineas = texto.split("\n");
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
                nombreActual = limpiarTexto(l0);
                telefonoActual = telDetectado;
                direccionActual = limpiarTexto(l2);
                serviciosActuales = limpiarTexto(l3);
                return;
            }
        }

        // Procesar linea por linea
        for (String l : limpias) {
            String textoLimpio = limpiarPrefijo(l);
            if (textoLimpio.isEmpty() || esSaludoOGenerico(textoLimpio)) continue;
            String textoEnMinusculas = textoLimpio.toLowerCase();

            // Telefono
            String tel = extraerTelefono(textoLimpio);
            if (tel != null && telefonoActual.isEmpty()) {
                telefonoActual = tel;
                continue;
            }

            // Direccion
            if (textoEnMinusculas.matches("^(3[.)\\-]|direccion|ciudad|ubicacion):?\\s*.*") || esDireccionTexto(textoLimpio)) {
                String val = textoLimpio.replaceFirst("^(?i)(3[.)\\-]|direccion|ciudad|ubicacion):?\\s*", "").trim();
                if (!val.isEmpty() && direccionActual.isEmpty()) {
                    direccionActual = limpiarTexto(val);
                    continue;
                }
            }

            // Nombre
            if (textoEnMinusculas.matches("^(1[.)\\-]|nombre|negocio|empresa|marca):?\\s*.*")) {
                String val = textoLimpio.replaceFirst("^(?i)(1[.)\\-]|nombre|negocio|empresa|marca):?\\s*", "").trim();
                if (!val.isEmpty() && esNombreNegocioValido(val)) {
                    nombreActual = limpiarTexto(val);
                    continue;
                }
            }

            // Servicios
            if (textoEnMinusculas.matches("^(4[.)\\-]|servicios?|especialidades?|platos?):?\\s*.*")) {
                String val = textoLimpio.replaceFirst("^(?i)(4[.)\\-]|servicios?|especialidades?|platos?):?\\s*", "").trim();
                if (!val.isEmpty()) {
                    serviciosActuales = limpiarTexto(val);
                    continue;
                }
            }

            // Lineas sin prefijo explicito
            boolean contienePalabraClave = false;
            for (String palabraClave : PALABRAS_CLAVE_DE_SERVICIOS) {
                if (textoEnMinusculas.contains(palabraClave)) {
                    contienePalabraClave = true;
                    break;
                }
            }
            boolean pareceServicios = textoLimpio.contains(",") || textoLimpio.contains(" y ") || contienePalabraClave;

            if (pareceServicios && serviciosActuales.isEmpty()) {
                serviciosActuales = limpiarTexto(textoLimpio);
            }
            else if (nombreActual.isEmpty() && esNombreNegocioValido(textoLimpio)) {
                nombreActual = limpiarTexto(textoLimpio);
            }
            else if (direccionActual.isEmpty() && (textoLimpio.matches(".*[0-9]+.*") || esDireccionTexto(textoLimpio))) {
                direccionActual = limpiarTexto(textoLimpio);
            }
            else if (serviciosActuales.isEmpty() && !textoLimpio.equalsIgnoreCase(nombreActual)) {
                serviciosActuales = limpiarTexto(textoLimpio);
            }
        }
    }

    public String extraerTelefono(String texto) {
        if (texto == null) return null;
        Pattern p = Pattern.compile("(\\+34\\s*|0034\\s*)?([6789][0-9\\s.-]{7,13}[0-9])");
        Matcher m = p.matcher(texto.trim());
        if (m.find()) {
            String cand = m.group().trim();
            String soloDigitos = cand.replaceAll("[^0-9]", "");
            if (soloDigitos.length() == 9 || (soloDigitos.length() == 11 && soloDigitos.startsWith("34"))) {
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

    public String limpiarTexto(String entrada) {
        if (entrada == null) return "";
        return entrada.replaceAll("(?i)<script.*?>.*?</script>", "")
                .replaceAll("(?i)javascript:", "")
                .replaceAll("(?i)on[a-z]+\\s*=", "")
                .trim();
    }

    public boolean esDireccionTexto(String t) {
        if (t == null) return false;
        String textoEnMinusculas = t.toLowerCase().trim();

        String[] vias = {"calle", "c/", "c.", "avda", "av.", "avenida", "plaza", "pza", "paseo", "poligono", "crta", "carretera", "barrio", "camino", "urb", "urbanizacion", "portal", "piso"};
        for (String via : vias) {
            if (textoEnMinusculas.contains(via)) {
                return true;
            }
        }

        if (textoEnMinusculas.matches(".*\\b[a-z]+\\s+[0-9]{1,4}\\b.*") && !textoEnMinusculas.matches(".*[0-9]{8,}.*")) {
            if (!textoEnMinusculas.startsWith("clinica") && !textoEnMinusculas.startsWith("taller") && !textoEnMinusculas.startsWith("restaurante")) {
                return true;
            }
        }

        return false;
    }

    public boolean esComandoOmitir(String texto) {
        if (texto == null) return false;
        String textoEnMinusculas = texto.toLowerCase().trim();
        String[] palabras = {
                "omitir", "omite", "omito", "saltar", "salta", "paso", "pasar",
                "siguiente", "ninguno", "ninguna", "no tengo", "no poner",
                "por defecto", "provisional", "recomenda", "de momento no",
                "luego", "mas tarde"
        };
        for (String p : palabras) {
            if (textoEnMinusculas.contains(p)) {
                return true;
            }
        }
        return textoEnMinusculas.equals("no") || textoEnMinusculas.equals("nada") || textoEnMinusculas.startsWith("sin ");
    }

    public String obtenerDireccionPorDefecto(String n) {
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

    public String obtenerServiciosPorDefecto(String n) {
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
        if (direccionActual == null || direccionActual.trim().isEmpty() 
            || direccionActual.equalsIgnoreCase(telefonoActual) 
            || direccionActual.equalsIgnoreCase(nombreActual)
            || direccionActual.equalsIgnoreCase(nichoActual)) {
            direccionActual = obtenerDireccionPorDefecto(nichoActual);
        }
        if (serviciosActuales == null || serviciosActuales.trim().isEmpty() 
            || serviciosActuales.equalsIgnoreCase(telefonoActual) 
            || serviciosActuales.equalsIgnoreCase(nombreActual)
            || serviciosActuales.equalsIgnoreCase(nichoActual)) {
            serviciosActuales = obtenerServiciosPorDefecto(nichoActual);
        }
    }

    public boolean esSaludoPuro(String texto) {
        if (texto == null) return false;
        String textoEnMinusculas = texto.toLowerCase().replaceAll("[,;.:!?¿¡]+", " ").trim().replaceAll("\\s+", " ");
        String textoConEspacios = " " + textoEnMinusculas + " ";
        String[] saludos = {
                "hola", "holas", "buenas", "buenos dias", "buenas tardes", "buenas noches",
                "que tal", "como estas", "como te va", "como andas", "como te encuentras",
                "saludos", "hey", "alo", "hello", "hi"
        };
        for (String s : saludos) {
            if (textoConEspacios.contains(" " + s + " ")) {
                return detectarNichoTexto(textoEnMinusculas).isEmpty();
            }
        }
        return false;
    }

    // Comprobar expresiones de cortesia
    public boolean esAgradecimiento(String textoEnMinusculas) {
        if (textoEnMinusculas == null) return false;
        String s = textoEnMinusculas.trim().replaceAll("[,;.:!?]+", "");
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

    public boolean esPeticionAjenaAWeb(String texto) {
        if (texto == null) return false;
        String textoEnMinusculas = texto.toLowerCase().trim().replaceAll("^[?!\\s]+|[?!\\s]+$", "");

        for (String p : PALABRAS_CLAVE_AJENAS) {
            if (Pattern.compile("\\b" + Pattern.quote(p) + "\\b").matcher(textoEnMinusculas).find()) {
                return true;
            }
        }

        if (textoEnMinusculas.contains("telefono") || textoEnMinusculas.contains("whatsapp") || textoEnMinusculas.contains("numero")
                || textoEnMinusculas.contains("direccion") || textoEnMinusculas.contains("ubicacion") || textoEnMinusculas.contains("ciudad")
                || textoEnMinusculas.contains("servicio") || textoEnMinusculas.contains("nombre") || textoEnMinusculas.contains("web")
                || textoEnMinusculas.contains("pagina") || textoEnMinusculas.contains("sitio")) {
            return false;
        }

        String[] preguntas = {"quien", "quienes", "que es", "como se hace", "cuando", "donde esta", "por que", "cual es el", "cual es la", "dime la hora", "dime el tiempo"};
        for (String pr : preguntas) {
            if (textoEnMinusculas.startsWith(pr)) {
                return true;
            }
        }
        return false;
    }

    // Recordatorio del paso en curso
    public String obtenerMensajePasoActual() {
        if (nombreActual.isEmpty()) {
            return "1. Cual es el nombre de tu negocio o marca?\n(Por ejemplo: 'Restaurante El Rincon', 'Talleres Gomez')";
        } else if (telefonoActual.isEmpty()) {
            return "2. A que numero de telefono o WhatsApp podran contactarte tus clientes?\n(O escribe 'omitir').";
        } else if (direccionActual.isEmpty()) {
            return "3. Cual es la direccion fisica o ciudad de tu negocio?\n(O escribe 'omitir').";
        } else {
            return "4. Cuales son tus especialidades o servicios principales?\n(O escribe 'omitir').";
        }
    }

    // Explicar necesidad del telefono
    public boolean esPreguntaSobreTelefono(String textoEnMinusculas) {
        if (textoEnMinusculas == null) return false;
        return (textoEnMinusculas.contains("telefono") || textoEnMinusculas.contains("whatsapp") || textoEnMinusculas.contains("numero"))
                && (textoEnMinusculas.contains("por que") || textoEnMinusculas.contains("para que") || textoEnMinusculas.contains("obligatorio") || textoEnMinusculas.contains("necesitas"));
    }

    // Explicar necesidad de la direccion
    public boolean esPreguntaSobreDireccion(String textoEnMinusculas) {
        if (textoEnMinusculas == null) return false;
        return (textoEnMinusculas.contains("direccion") || textoEnMinusculas.contains("ciudad") || textoEnMinusculas.contains("ubicacion"))
                && (textoEnMinusculas.contains("por que") || textoEnMinusculas.contains("para que") || textoEnMinusculas.contains("obligatorio") || textoEnMinusculas.contains("necesitas"));
    }

    // Comprobar peticion de ayuda o confusion
    public boolean esPeticionAyuda(String textoEnMinusculas) {
        if (textoEnMinusculas == null) return false;
        return textoEnMinusculas.equals("ayuda") || textoEnMinusculas.equals("no entiendo") || textoEnMinusculas.equals("que hago")
                || textoEnMinusculas.equals("como funciona") || textoEnMinusculas.contains("no se que hacer");
    }

    public boolean esNombreNegocioValido(String texto) {
        if (texto == null) return false;
        String textoEnMinusculas = texto.toLowerCase().trim();
        if (textoEnMinusculas.isEmpty() || textoEnMinusculas.length() > 45) return false;
        String textoConEspacios = " " + textoEnMinusculas + " ";

        String[] palabrasWeb = {"web", "pagina", "apgina", "pagna", "pajina", "sitio", "diseno", "disena", "crear", "hacer", "haz", "app", "aplicacion"};
        for (String w : palabrasWeb) {
            if (textoConEspacios.contains(" " + w + " ")) {
                return false;
            }
        }

        if (textoEnMinusculas.matches("^(de|para|quiero|necesito|busca|busques|buscar|dime|hazme|puedes|podrias|ayuda|ayudame|como|que|quien|donde|por que|para que|no se|me gustaria|por favor|averigua|investiga|consulta|haz)(\\s+.*|$)")) {
            return false;
        }

        if (textoEnMinusculas.matches("^(un|una|el|la|los|las)\\s+(de|que|un|una|para)\\b.*")) {
            return false;
        }
        if (textoEnMinusculas.matches("^(un|una|el|la|los|las)\\s+(restaurante|restaurantes|bar|bares|cafeteria|taller|talleres|mecanico|reformas|construccion|abogado|abogados|legal|veterinaria|veterinario|clinica|dentista|dental)$")) {
            return false;
        }

        String[] genericos = {"dentista", "dentistas", "dental", "odontologia", "restaurante", "restaurantes", "bar", "bares", "cafeteria", "taller", "talleres", "mecanico", "reformas", "construccion", "abogado", "abogados", "legal", "veterinaria", "veterinario", "clinica"};
        for (String gen : genericos) {
            if (textoEnMinusculas.equals(gen)) {
                return false;
            }
        }

        if (textoEnMinusculas.contains(",")) return false;
        String[] frasesInvalidas = {"que busques", "que hagas", "que me digas", "una informacion", "porque", "para que", "no entiendo", "estoy probando", "de dentista", "de restaurante", "de taller", "de abogado", "de reformas", "de veterinaria"};
        for (String fr : frasesInvalidas) {
            if (textoConEspacios.contains(" " + fr + " ")) {
                return false;
            }
        }

        if (esSaludoOGenerico(textoEnMinusculas)) return false;

        return true;
    }

    public boolean esPeticionCrearWeb(String texto) {
        if (texto == null) return false;
        String textoConEspacios = " " + texto.toLowerCase().trim() + " ";
        String[] frases = {
                "pagina", "apgina", "pagna", "web", "sitio", "diseno web",
                "crear web", "hacer web", "hacer una web", "crear una web",
                "hacer una pagina", "crear una pagina", "quiero una web",
                "una web", "una pagina", "una apgina"
        };
        for (String f : frases) {
            if (textoConEspacios.contains(" " + f + " ") || textoConEspacios.contains(" " + f + "?") || textoConEspacios.contains(" " + f + ".")) {
                return true;
            }
        }
        return false;
    }

    public boolean esSaludoOGenerico(String texto) {
        if (texto == null) return false;
        String textoEnMinusculas = texto.toLowerCase().trim();
        String[] inicios = {
                "hola", "buenas", "buenos dias", "buenas tardes", "buenas noches",
                "hey", "que tal", "saludos", "quiero hacer una pagina",
                "quiero una web", "hacer una web", "crear web", "necesito una web",
                "ok", "vale", "esta bien", "comenzar", "empezar", "ayuda", "ayudame"
        };
        for (String inicio : inicios) {
            if (textoEnMinusculas.startsWith(inicio)) {
                return true;
            }
        }
        return false;
    }

    public String detectarNichoTexto(String textoEnMinusculas) {
        if (textoEnMinusculas == null) return "";
        if (textoEnMinusculas.contains("restauran") || Pattern.compile("\\bbar(es)?\\b").matcher(textoEnMinusculas).find() || textoEnMinusculas.contains("comida") || textoEnMinusculas.contains("pizza") || textoEnMinusculas.contains("asado") || textoEnMinusculas.contains("tapa") || textoEnMinusculas.contains("cafeteria")) {
            return "restaurantes";
        } else if (textoEnMinusculas.contains("taller") || textoEnMinusculas.contains("mecanic") || textoEnMinusculas.contains("coche") || textoEnMinusculas.contains("auto") || textoEnMinusculas.contains("motor") || textoEnMinusculas.contains("chapa")) {
            return "taller";
        } else if (textoEnMinusculas.contains("veterina") || textoEnMinusculas.contains("mascota") || textoEnMinusculas.contains("animal") || textoEnMinusculas.contains("perro") || textoEnMinusculas.contains("gato")) {
            return "veterinaria";
        } else if (textoEnMinusculas.contains("reforma") || textoEnMinusculas.contains("obra") || textoEnMinusculas.contains("construc") || textoEnMinusculas.contains("pintor") || textoEnMinusculas.contains("fontaner")) {
            return "reformas";
        } else if (textoEnMinusculas.contains("abogado") || textoEnMinusculas.contains("legal") || textoEnMinusculas.contains("despacho") || textoEnMinusculas.contains("jurid") || textoEnMinusculas.contains("bufete")) {
            return "abogados";
        } else if (textoEnMinusculas.contains("dental") || textoEnMinusculas.contains("dentist") || textoEnMinusculas.contains("diente") || textoEnMinusculas.contains("odontol") || textoEnMinusculas.contains("sonrisa")) {
            return "dental";
        }
        return "";
    }

    public String obtenerNombreVisibleDelNicho(String n) {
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

    public boolean esIntencionExplicitaCorregirNombre(String texto, String textoEnMinusculas) {
        if (texto == null || esComandoOmitir(texto)) return false;
        return textoEnMinusculas.contains("nombre") || textoEnMinusculas.contains("hombre") || textoEnMinusculas.contains("equivoc") || textoEnMinusculas.contains("cambia") 
            || textoEnMinusculas.contains("corrige") || textoEnMinusculas.contains("corregir") || textoEnMinusculas.contains("quise decir")
            || textoEnMinusculas.contains("espera") || textoEnMinusculas.contains("no era") || textoEnMinusculas.contains("no es")
            || textoEnMinusculas.startsWith("es ") || textoEnMinusculas.startsWith("se llama ");
    }

    public boolean esIntencionCorregirNombre(String texto, String textoEnMinusculas) {
        if (texto == null || esComandoOmitir(texto)) return false;
        if (textoEnMinusculas.contains("nombre") || textoEnMinusculas.contains("hombre") || textoEnMinusculas.contains("equivoc") || textoEnMinusculas.contains("cambia") 
            || textoEnMinusculas.contains("corrige") || textoEnMinusculas.contains("corregir") || textoEnMinusculas.contains("quise decir")
            || textoEnMinusculas.contains("espera") || textoEnMinusculas.contains("no era") || textoEnMinusculas.contains("no es")
            || textoEnMinusculas.startsWith("es ") || textoEnMinusculas.startsWith("se llama ")) {
            return true;
        }
        if (nombreActual != null && !textoEnMinusculas.matches(".*[0-9].*") && esNombreNegocioValido(texto) && !esComandoOmitir(texto)) {
            return true;
        }
        return false;
    }

    public boolean esIntencionCorregirTelefono(String texto, String textoEnMinusculas) {
        if (texto == null || esComandoOmitir(texto)) return false;
        boolean mencionaTelefono = textoEnMinusculas.contains("telefono") || textoEnMinusculas.contains("teléfono") 
                || textoEnMinusculas.contains("whatsapp") || textoEnMinusculas.contains("numero") || textoEnMinusculas.contains("número");
        boolean mencionaCorreccion = textoEnMinusculas.contains("equivoc") || textoEnMinusculas.contains("cambia") 
                || textoEnMinusculas.contains("corrige") || textoEnMinusculas.contains("corregir") || textoEnMinusculas.contains("no era") 
                || textoEnMinusculas.contains("no es") || textoEnMinusculas.contains("error");
        return (mencionaTelefono && mencionaCorreccion) || (mencionaTelefono && extraerTelefono(texto) != null);
    }

    public String extraerNombreDeCorreccion(String texto) {
        if (texto == null) return "";
        String textoEnMinusculas = texto.toLowerCase().trim();
        if (textoEnMinusculas.contains("necesito cambiar") || textoEnMinusculas.contains("quiero cambiar")
                || textoEnMinusculas.contains("puedo cambiar") || textoEnMinusculas.contains("cambiar el nombre")
                || textoEnMinusculas.endsWith("el nombre") || textoEnMinusculas.endsWith("el nombre del negocio")
                || textoEnMinusculas.equals("me equivoque") || textoEnMinusculas.equals("me equivoque de nombre")) {
            if (!textoEnMinusculas.contains(" a ") && !textoEnMinusculas.contains(" por ") && !textoEnMinusculas.contains(" es ") && !textoEnMinusculas.contains("se llama ") && !textoEnMinusculas.contains(":")) {
                return "";
            }
        }
        if (textoEnMinusculas.matches(".*\\b(podemos|puedo|quiero|necesito|vamos\\s+a|debo|como)\\s+(corregir|cambiar|modificar)\\b.*")
                || textoEnMinusculas.matches(".*\\b(perdon|disculpa|espera|me\\s+equivoque|error|no)[,!.]*\\s*(podemos|puedo|quiero|necesito)?\\s*(corregir|cambiar)?\\s*(el\\s+)?(nombre|hombre)?$")) {
            return "";
        }
        String s = texto.trim();
        s = s.replaceFirst("(?i)^.*\\b(el\\s+nombre\\s+es|se\\s+llama|cambia(r)?\\s+(el\\s+)?nombre\\s+(a|por)?|corrige\\s+(el\\s+)?nombre\\s+(a|por)?|quise\\s+decir|era|es)\\s*[:,-]?\\s*", "");
        s = s.replaceFirst("(?i)^(espera|perdon|disculpa|me\\s+equivoque|me\\s+confundi|no|error)[,!.]*\\s*", "");
        s = s.replaceFirst("(?i)^.*\\b(el\\s+nombre\\s+es|se\\s+llama|es)\\s*[:,-]?\\s*", "");
        s = s.replaceFirst("(?i)^(podemos|puedo|quiero|necesito)\\s+(corregir|cambiar)\\s+(el\\s+)?(nombre|hombre)\\s*", "");
        s = limpiarPrefijo(s);
        s = limpiarTexto(s);
        String textoNormalizado = s.toLowerCase().replaceAll("[^a-z]", "");
        if (textoNormalizado.equals("meequivoque") || textoNormalizado.equals("espera") || textoNormalizado.equals("cambiaelnombre") || textoNormalizado.equals("elnombre") || textoNormalizado.equals("elhombre") || textoNormalizado.equals("corregirelnombre") || textoNormalizado.equals("corregirelhombre") || textoNormalizado.equals("delnegocio") || textoNormalizado.isEmpty()) {
            return "";
        }
        return s;
    }

    // Validar intencion de corregir direccion
    public boolean esIntencionCorregirDireccion(String texto, String textoEnMinusculas) {
        if (texto == null || esComandoOmitir(texto)) return false;
        boolean mencionaDir = textoEnMinusculas.contains("direccion") || textoEnMinusculas.contains("dirección") 
                || textoEnMinusculas.contains("ubicacion") || textoEnMinusculas.contains("ubicación");
        boolean mencionaCorreccion = textoEnMinusculas.contains("equivoc") || textoEnMinusculas.contains("cambia") 
                || textoEnMinusculas.contains("corrige") || textoEnMinusculas.contains("corregir") || textoEnMinusculas.contains("no era") 
                || textoEnMinusculas.contains("no es") || textoEnMinusculas.contains("error");
        return (mencionaDir && mencionaCorreccion) || textoEnMinusculas.startsWith("cambia la direccion") || textoEnMinusculas.startsWith("cambiar direccion");
    }

    // Extraer nueva direccion del texto de correccion
    public String extraerDireccionDeCorreccion(String texto) {
        if (texto == null) return "";
        String textoEnMinusculas = texto.toLowerCase().trim();
        if (textoEnMinusculas.contains("necesito cambiar") || textoEnMinusculas.contains("quiero cambiar") || textoEnMinusculas.endsWith("la direccion")) {
            if (!textoEnMinusculas.contains(" a ") && !textoEnMinusculas.contains(" por ") && !textoEnMinusculas.contains(" es ") && !textoEnMinusculas.contains(":")) {
                return "";
            }
        }
        String s = texto.trim();
        s = s.replaceFirst("(?i)^.*\\b(la\\s+direccion\\s+es|cambia(r)?\\s+(la\\s+)?direccion\\s+(a|por)?|corrige\\s+(la\\s+)?direccion\\s+(a|por)?|quise\\s+decir|era|es)\\s*[:,-]?\\s*", "");
        s = s.replaceFirst("(?i)^(espera|perdon|disculpa|me\\s+equivoque|me\\s+confundi|no|error)[,!.]*\\s*", "");
        s = limpiarPrefijo(s);
        s = limpiarTexto(s);
        String textoNormalizado = s.toLowerCase().replaceAll("[^a-z]", "");
        if (textoNormalizado.equals("ladireccion") || textoNormalizado.equals("meequivoque") || textoNormalizado.isEmpty()) {
            return "";
        }
        return s;
    }
}
