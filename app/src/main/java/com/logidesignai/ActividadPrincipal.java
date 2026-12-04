package com.logidesignai;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import java.io.InputStream;

import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;

import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;
import com.logidesignai.datos.Historial;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ActividadPrincipal extends AppCompatActivity implements HistorialDeConversaciones.OyenteDelHistorial {

    private DrawerLayout contenedorDelMenuLateral;
    private NavigationView vistaDelMenuLateral;
    private ImageView botonMenu;
    private ImageView botonAvatar;
    private ImageView imagenDelLogo;
    private TextView textoDelSaludo;
    private TextView textoDelEslogan;
    private TextView textoDelEsloganAnimado;
    private Handler programadorDelEslogan;
    private Runnable tareaDelEslogan;
    private int indiceDelNichoActual = 0;

    // Configuracion de nichos para la animacion
    private static class NichoDeEjemplo {
        final String nombreDelNicho;
        final int color;
        final android.graphics.Typeface tipografia;

        NichoDeEjemplo(String nombreDelNicho, int color, android.graphics.Typeface tipografia) {
            this.nombreDelNicho = nombreDelNicho;
            this.color = color;
            this.tipografia = tipografia;
        }
    }

    private NichoDeEjemplo[] nichosDeEjemplo;
    private LinearLayout panelPromocional;
    private TextView textoDeAccionDelBanner;
    private android.widget.HorizontalScrollView panelDesplazableDeSugerencias;
    private LinearLayout contenedorDeSugerencias;
    private EditText campoDelMensaje;
    private View panelDeVistaPreviaDelAdjunto;
    private ImageView miniaturaDelAdjunto;
    private ImageButton botonQuitarAdjunto;
    private ActivityResultLauncher<String> selectorDeArchivos;
    private Uri uriDelAdjunto = null;
    private String contenidoDelAdjuntoEnBase64 = null;
    private String tipoMimeDelAdjunto = null;
    private ImageButton botonAdjuntarArchivo;
    private LinearLayout selectorDeModelo;
    private TextView textoDelModelo;

    private ImageButton botonMicrofono;
    private ImageButton botonModoVoz;
    private ImageButton botonEnviar;

    private LinearLayout panelCentral;
    private RecyclerView listaDeMensajes;
    private AdaptadorDeMensajes adaptadorDeMensajes;
    private final List<MensajeDeChat> mensajesDelChat = new ArrayList<>();
    private ServicioGemini servicioGemini;
    private ServicioOllama servicioOllama;
    private Historial accesoAlHistorial;
    private MotorLogiDesign motorLocal;

    // Estado del negocio actual
    private long idConversacionActual = -1L;
    private String nichoActual = "";
    private String nombreActual = "";
    private String telefonoActual = "";
    private String direccionActual = "";
    private String serviciosActuales = "";
    private boolean webCreada = false;

    private final String[] modelosLogiDesign = {
            "Ollama",
            "Local",
            "Gemini"
    };
    private int indiceDelModeloSeleccionado = 0;

    @Override
    protected void onCreate(Bundle estadoGuardado) {
        super.onCreate(estadoGuardado);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Registro de selector de archivos
        selectorDeArchivos = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                mostrarAdjuntoSeleccionado(uri);
            }
        });

        conectarElementosDeVista();
        ajustarMargenesDelSistema();
        mostrarSaludoSegunLaHora();
        configurarAccionesDeLaVista();
        configurarMenuLateral();
        configurarAccionDeRetroceso();

        procesarIntentRecibido(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intencion) {
        super.onNewIntent(intencion);
        setIntent(intencion);
        procesarIntentRecibido(intencion);
    }

    private void procesarIntentRecibido(Intent intencion) {
        if (intencion == null) return;

        boolean esNuevoChat = intencion.getBooleanExtra("EXTRA_NUEVO_CHAT", false);
        long idDeConversacion = intencion.getLongExtra("EXTRA_CONVERSACION_ID", -1L);

        if (idDeConversacion > 0 && !esNuevoChat) {
            cargarConversacionEspecifica(idDeConversacion);
        } else {
            iniciarNuevoChatLimpio();
        }
    }

    private void iniciarNuevoChatLimpio() {
        idConversacionActual = -1L;
        nichoActual = "";
        nombreActual = "";
        telefonoActual = "";
        direccionActual = "";
        serviciosActuales = "";
        webCreada = false;
        if (motorLocal != null) motorLocal.reiniciar();

        mensajesDelChat.clear();
        actualizarSugerenciasRapidas();
        adaptadorDeMensajes.notifyDataSetChanged();
        panelCentral.setVisibility(View.VISIBLE);
        panelPromocional.setVisibility(View.VISIBLE);
        listaDeMensajes.setVisibility(View.GONE);
    }

    private void cargarConversacionEspecifica(long idDeConversacion) {
        idConversacionActual = idDeConversacion;
        List<MensajeDeChat> guardados = accesoAlHistorial.obtenerMensajesPorConversacion(idDeConversacion);

        ResumenDeConversacion resumenDeConversacion = accesoAlHistorial.obtenerConversacion(idDeConversacion);
        nichoActual = "";
        nombreActual = "";
        telefonoActual = "";
        direccionActual = "";
        serviciosActuales = "";
        webCreada = false;

        if (resumenDeConversacion != null) {
            nichoActual = resumenDeConversacion.obtenerNicho() != null ? resumenDeConversacion.obtenerNicho() : "";
        }

        if (guardados != null && !guardados.isEmpty()) {
            for (MensajeDeChat mensaje : guardados) {
                if (mensaje.estaListaLaWeb()) {
                    nichoActual = mensaje.obtenerNicho() != null ? mensaje.obtenerNicho() : nichoActual;
                    nombreActual = mensaje.obtenerNombreDelNegocio() != null ? mensaje.obtenerNombreDelNegocio() : nombreActual;
                    telefonoActual = mensaje.obtenerTelefono() != null ? mensaje.obtenerTelefono() : telefonoActual;
                    direccionActual = mensaje.obtenerDireccion() != null ? mensaje.obtenerDireccion() : direccionActual;
                    serviciosActuales = mensaje.obtenerServicios() != null ? mensaje.obtenerServicios() : serviciosActuales;
                    webCreada = true;
                }
            }
        }

        enviarEstadoAlMotor();

        mensajesDelChat.clear();
        if (guardados != null && !guardados.isEmpty()) {
            mensajesDelChat.addAll(guardados);
            actualizarSugerenciasRapidas();

            panelCentral.setVisibility(View.GONE);
            panelPromocional.setVisibility(View.GONE);
            listaDeMensajes.setVisibility(View.VISIBLE);
            adaptadorDeMensajes.notifyDataSetChanged();
            listaDeMensajes.scrollToPosition(mensajesDelChat.size() - 1);
        } else {
            panelCentral.setVisibility(View.VISIBLE);
            panelPromocional.setVisibility(View.VISIBLE);
            listaDeMensajes.setVisibility(View.GONE);
            adaptadorDeMensajes.notifyDataSetChanged();
        }
    }

    private void conectarElementosDeVista() {
        servicioGemini = new ServicioGemini();
        servicioOllama = new ServicioOllama();
        accesoAlHistorial = new Historial(this);
        motorLocal = new MotorLogiDesign();

        contenedorDelMenuLateral = findViewById(R.id.drawerLayout);
        vistaDelMenuLateral = findViewById(R.id.navigationView);
        botonMenu = findViewById(R.id.btnMenu);
        botonAvatar = findViewById(R.id.btnAvatar);
        imagenDelLogo = findViewById(R.id.ivLogo);
        textoDelSaludo = findViewById(R.id.tvGreeting);
        textoDelEslogan = findViewById(R.id.tvSlogan);
        textoDelEsloganAnimado = findViewById(R.id.tvSloganAnimated);

        configurarAnimacionDeNichos();

        panelPromocional = findViewById(R.id.bannerPromo);
        textoDeAccionDelBanner = findViewById(R.id.tvBannerAction);
        campoDelMensaje = findViewById(R.id.etMessagePrompt);
        botonAdjuntarArchivo = findViewById(R.id.btnAddAttachment);
        panelDeVistaPreviaDelAdjunto = findViewById(R.id.layoutAttachmentPreview);
        miniaturaDelAdjunto = findViewById(R.id.ivAttachmentThumbnail);
        botonQuitarAdjunto = findViewById(R.id.btnRemoveAttachment);
        selectorDeModelo = findViewById(R.id.pillModelSelector);
        textoDelModelo = findViewById(R.id.tvModelName);
        textoDelModelo.setText(modelosLogiDesign[indiceDelModeloSeleccionado]);

        panelDesplazableDeSugerencias = findViewById(R.id.scrollQuickChips);
        contenedorDeSugerencias = findViewById(R.id.layoutQuickChips);
        actualizarSugerenciasRapidas();

        botonMicrofono = findViewById(R.id.btnMic);
        botonModoVoz = findViewById(R.id.btnVoiceMode);
        botonEnviar = findViewById(R.id.btnSend);

        panelCentral = findViewById(R.id.centerHeroLayout);
        listaDeMensajes = findViewById(R.id.rvChatMessages);

        adaptadorDeMensajes = new AdaptadorDeMensajes(mensajesDelChat);
        listaDeMensajes.setLayoutManager(new LinearLayoutManager(this));
        listaDeMensajes.setAdapter(adaptadorDeMensajes);
    }

    private void ajustarMargenesDelSistema() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, espaciosDelSistema) -> {
            Insets margenesDeBarras = espaciosDelSistema.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(margenesDeBarras.left, margenesDeBarras.top, margenesDeBarras.right, margenesDeBarras.bottom);
            return espaciosDelSistema;
        });
    }

    private void mostrarSaludoSegunLaHora() {
        int hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hora >= 0 && hora < 6) {
            textoDelSaludo.setText("Trasnochando, Diovar?");
        } else if (hora >= 6 && hora < 12) {
            textoDelSaludo.setText("Que web crearemos hoy, Diovar?");
        } else if (hora >= 12 && hora < 19) {
            textoDelSaludo.setText("Buenas tardes, Diovar");
        } else {
            textoDelSaludo.setText("Que disenamos hoy, Diovar?");
        }
    }

    private void configurarAccionesDeLaVista() {
        botonMenu.setOnClickListener(v -> contenedorDelMenuLateral.openDrawer(GravityCompat.START));

        botonAvatar.setOnClickListener(v -> Toast.makeText(this, "LogiDesign Studio", Toast.LENGTH_SHORT).show());

        panelPromocional.setOnClickListener(v -> mostrarInformacionDeLogiDesignPro());
        textoDeAccionDelBanner.setOnClickListener(v -> mostrarInformacionDeLogiDesignPro());

        botonAdjuntarArchivo.setOnClickListener(v -> mostrarOpcionesDeAdjuntos());
        if (botonQuitarAdjunto != null) {
            botonQuitarAdjunto.setOnClickListener(v -> limpiarAdjunto());
        }

        selectorDeModelo.setOnClickListener(v -> mostrarSelectorDeModelos());

        botonMicrofono.setOnClickListener(v -> Toast.makeText(this, "Dictado por voz", Toast.LENGTH_SHORT).show());

        botonModoVoz.setOnClickListener(v -> Toast.makeText(this, "Modo de voz", Toast.LENGTH_SHORT).show());

        campoDelMensaje.setOnClickListener(v -> mostrarTeclado());
        campoDelMensaje.setOnFocusChangeListener((v, tieneFoco) -> {
            if (tieneFoco) {
                mostrarTeclado();
            }
        });

        campoDelMensaje.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int inicio, int cantidad, int posteriores) {}

            @Override
            public void onTextChanged(CharSequence s, int inicio, int anteriores, int cantidad) {
                boolean hayTexto = s != null && s.toString().trim().length() > 0;
                botonEnviar.setVisibility(hayTexto ? View.VISIBLE : View.GONE);
                botonModoVoz.setVisibility(hayTexto ? View.GONE : View.VISIBLE);
                botonMicrofono.setVisibility(hayTexto ? View.GONE : View.VISIBLE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        campoDelMensaje.setOnEditorActionListener((v, idDeAccion, evento) -> {
            if (idDeAccion == EditorInfo.IME_ACTION_SEND ||
                    (evento != null && evento.getKeyCode() == KeyEvent.KEYCODE_ENTER && evento.getAction() == KeyEvent.ACTION_DOWN)) {
                enviarMensaje();
                return true;
            }
            return false;
        });

        botonEnviar.setOnClickListener(v -> enviarMensaje());
    }

    private void mostrarOpcionesDeAdjuntos() {
        com.google.android.material.bottomsheet.BottomSheetDialog panelDeAdjuntos =
                new com.google.android.material.bottomsheet.BottomSheetDialog(this);
        View vistaDelPanel = getLayoutInflater().inflate(R.layout.layout_attachment_bottom_sheet, null);
        panelDeAdjuntos.setContentView(vistaDelPanel);

        if (panelDeAdjuntos.getWindow() != null) {
            View contenedorDelPanel = panelDeAdjuntos.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (contenedorDelPanel != null) {
                contenedorDelPanel.setBackgroundResource(android.R.color.transparent);
            }
        }

        // Archivos
        vistaDelPanel.findViewById(R.id.sheetItemFiles).setOnClickListener(v -> {
            panelDeAdjuntos.dismiss();
            selectorDeArchivos.launch("*/*");
        });

        // Busqueda web
        vistaDelPanel.findViewById(R.id.sheetItemWebSearch).setOnClickListener(v -> {
            panelDeAdjuntos.dismiss();
            campoDelMensaje.setText("Buscar informacion sobre ");
            campoDelMensaje.setSelection(campoDelMensaje.getText().length());
            mostrarTeclado();
        });

        // Plantillas
        vistaDelPanel.findViewById(R.id.sheetItemTemplates).setOnClickListener(v -> {
            panelDeAdjuntos.dismiss();
            campoDelMensaje.setText("Quiero ver opciones de diseno para ");
            campoDelMensaje.setSelection(campoDelMensaje.getText().length());
            mostrarTeclado();
        });

        panelDeAdjuntos.show();
    }

    private void mostrarAdjuntoSeleccionado(Uri uri) {
        uriDelAdjunto = uri;
        try {
            if (miniaturaDelAdjunto != null) {
                miniaturaDelAdjunto.setImageResource(android.R.drawable.ic_menu_save);
            }
            if (panelDeVistaPreviaDelAdjunto != null) {
                panelDeVistaPreviaDelAdjunto.setVisibility(View.VISIBLE);
            }
            contenidoDelAdjuntoEnBase64 = null;
            tipoMimeDelAdjunto = getContentResolver().getType(uri);
            if (tipoMimeDelAdjunto == null) {
                tipoMimeDelAdjunto = "application/octet-stream";
            }

            botonEnviar.setVisibility(View.VISIBLE);
            botonModoVoz.setVisibility(View.GONE);
            botonMicrofono.setVisibility(View.GONE);

            Toast.makeText(this, "Archivo adjuntado correctamente", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo cargar el archivo", Toast.LENGTH_SHORT).show();
        }
    }

    private void limpiarAdjunto() {
        uriDelAdjunto = null;
        contenidoDelAdjuntoEnBase64 = null;
        tipoMimeDelAdjunto = null;
        if (panelDeVistaPreviaDelAdjunto != null) {
            panelDeVistaPreviaDelAdjunto.setVisibility(View.GONE);
        }
        if (miniaturaDelAdjunto != null) {
            miniaturaDelAdjunto.setImageDrawable(null);
        }
        boolean hayTexto = campoDelMensaje.getText().toString().trim().length() > 0;
        botonEnviar.setVisibility(hayTexto ? View.VISIBLE : View.GONE);
        botonModoVoz.setVisibility(hayTexto ? View.GONE : View.VISIBLE);
        botonMicrofono.setVisibility(hayTexto ? View.GONE : View.VISIBLE);
    }

    private void mostrarTeclado() {
        campoDelMensaje.requestFocus();
        InputMethodManager gestorDeEntrada = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (gestorDeEntrada != null) {
            gestorDeEntrada.showSoftInput(campoDelMensaje, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    private void enviarMensaje() {
        String texto = campoDelMensaje.getText().toString().trim();
        if (texto.isEmpty() && uriDelAdjunto != null) {
            texto = "Adjunto este archivo de mi negocio para el diseno web.";
        }
        if (texto.isEmpty()) return;

        if (idConversacionActual <= 0) {
            String tituloInicial = generarTituloConversacion(texto);
            idConversacionActual = accesoAlHistorial.crearConversacion(tituloInicial, nichoActual);
        }

        panelCentral.setVisibility(View.GONE);
        panelPromocional.setVisibility(View.GONE);
        listaDeMensajes.setVisibility(View.VISIBLE);

        String imagenAdjuntaEnBase64 = contenidoDelAdjuntoEnBase64;
        String tipoMime = tipoMimeDelAdjunto;
        String uriEnTexto = uriDelAdjunto != null ? uriDelAdjunto.toString() : null;

        limpiarAdjunto();

        OmisionesWeb.Campo campo = OmisionesWeb.campoPendiente(mensajesDelChat);
        boolean omision = campo != null && OmisionesWeb.esValorOmitido(texto);
        if (campo == OmisionesWeb.Campo.DIRECCION && !omision && indiceDelModeloSeleccionado != 1) {
            direccionActual = texto;
        }
        MensajeDeChat mensajeDelUsuario = new MensajeDeChat(idConversacionActual, texto, MensajeDeChat.TIPO_USUARIO);
        if (uriEnTexto != null) {
            mensajeDelUsuario.asignarUriDeImagen(uriEnTexto);
        }
        mensajesDelChat.add(mensajeDelUsuario);
        accesoAlHistorial.insertarMensaje(idConversacionActual, mensajeDelUsuario);

        adaptadorDeMensajes.notifyItemInserted(mensajesDelChat.size() - 1);
        listaDeMensajes.smoothScrollToPosition(mensajesDelChat.size() - 1);
        campoDelMensaje.setText("");

        actualizarSugerenciasRapidas();
        if (omision && indiceDelModeloSeleccionado != 1 && resolverOmision(campo)) return;
        responderConIA(texto, imagenAdjuntaEnBase64, tipoMime);
    }

    private boolean resolverOmision(OmisionesWeb.Campo campo) {
        recuperarDatosDelChatParaOmision();
        if (campo == OmisionesWeb.Campo.SERVICIOS
                && (nichoActual.isEmpty() || nombreActual.isEmpty() || telefonoActual.isEmpty())) {
            return false;
        }

        String nicho = nichoActual.isEmpty() ? "restaurantes" : nichoActual;
        String valor = OmisionesWeb.valorPredeterminado(motorLocal, campo, nicho);
        MensajeDeChat burbuja = new MensajeDeChat(idConversacionActual, "", MensajeDeChat.TIPO_IA);
        mensajesDelChat.add(burbuja);
        adaptadorDeMensajes.notifyItemInserted(mensajesDelChat.size() - 1);
        if (campo == OmisionesWeb.Campo.DIRECCION) {
            direccionActual = valor;
            procesarRespuestaIA(burbuja, "¿Cuáles son tus especialidades o servicios?");
        } else {
            String direccion = direccionActual.isEmpty()
                    ? OmisionesWeb.valorPredeterminado(motorLocal, OmisionesWeb.Campo.DIRECCION, nicho)
                    : direccionActual;
            guardarWebLista(burbuja, resumenWeb(nombreActual, telefonoActual, direccion, valor),
                    nicho, nombreActual, telefonoActual, direccion, valor);
        }
        actualizarBurbuja(burbuja);
        return true;
    }

    private void recuperarDatosDelChatParaOmision() {
        if (!nichoActual.isEmpty() && !nombreActual.isEmpty() && !telefonoActual.isEmpty()
                && !direccionActual.isEmpty()) return;

        MotorLogiDesign borrador = new MotorLogiDesign();
        java.util.regex.Pattern nombreEtiquetado =
                java.util.regex.Pattern.compile("(?i)\\bnombre(?: del negocio)?\\s*:\\s*([^.;|\\r\\n]+)");
        String nombreExplicito = "";
        String telefonoExplicito = "";
        String direccionDelChat = "";
        OmisionesWeb.Campo pendiente = null;
        for (MensajeDeChat mensaje : mensajesDelChat) {
            if (mensaje.estaListaLaWeb()) {
                borrador.reiniciar();
                nombreExplicito = "";
                telefonoExplicito = "";
                direccionDelChat = "";
                pendiente = null;
            } else if (mensaje.obtenerTipo() == MensajeDeChat.TIPO_IA) {
                pendiente = OmisionesWeb.campoSolicitado(mensaje.obtenerTexto());
            } else if (mensaje.obtenerTipo() == MensajeDeChat.TIPO_USUARIO) {
                String texto = mensaje.obtenerTexto();
                if (pendiente == OmisionesWeb.Campo.DIRECCION) {
                    direccionDelChat = OmisionesWeb.esValorOmitido(texto) ? "" : texto.trim();
                }
                pendiente = null;
                java.util.regex.Matcher nombre = nombreEtiquetado.matcher(texto);
                if (nombre.find()) nombreExplicito = nombre.group(1).trim();
                String telefono = borrador.extraerTelefono(texto);
                if (telefono != null) telefonoExplicito = telefono;
                if (borrador.obtenerNichoActual().isEmpty()) {
                    borrador.asignarNichoActual(borrador.detectarNichoTexto(
                            texto.toLowerCase(java.util.Locale.ROOT)));
                    if (!borrador.obtenerNichoActual().isEmpty()) continue;
                }
                borrador.procesarMensaje(texto);
            }
        }
        if (direccionActual.isEmpty()) direccionActual = direccionDelChat;
        if (nichoActual.isEmpty()) nichoActual = borrador.obtenerNichoActual();
        if (nombreActual.isEmpty()) {
            nombreActual = nombreExplicito.isEmpty() ? borrador.obtenerNombreActual() : nombreExplicito;
        }
        if (telefonoActual.isEmpty()) {
            telefonoActual = telefonoExplicito.isEmpty() ? borrador.obtenerTelefonoActual() : telefonoExplicito;
        }
    }

    private void responderConIA(String mensajeDelUsuario) {
        responderConIA(mensajeDelUsuario, null, null);
    }

    private String generarTituloConversacion(String textoDelMensaje) {
        String textoEnMinusculas = textoDelMensaje.toLowerCase();
        if (textoEnMinusculas.contains("restauran") || textoEnMinusculas.contains("bar") || textoEnMinusculas.contains("comida")) return "Web Restaurante";
        if (textoEnMinusculas.contains("taller") || textoEnMinusculas.contains("mecanic") || textoEnMinusculas.contains("coche")) return "Web Taller Mecanico";
        if (textoEnMinusculas.contains("veterina") || textoEnMinusculas.contains("mascota") || textoEnMinusculas.contains("animal")) return "Web Veterinaria";
        if (textoEnMinusculas.contains("reforma") || textoEnMinusculas.contains("obra") || textoEnMinusculas.contains("construc")) return "Web Reformas";
        if (textoEnMinusculas.contains("abogado") || textoEnMinusculas.contains("legal") || textoEnMinusculas.contains("despacho")) return "Web Abogados";
        if (textoEnMinusculas.contains("dental") || textoEnMinusculas.contains("dentist") || textoEnMinusculas.contains("diente")) return "Web Dental";

        if (textoDelMensaje.length() > 30) {
            return textoDelMensaje.substring(0, 30) + "...";
        }
        return textoDelMensaje;
    }

    private void responderConIA(String mensajeDelUsuario, String imagenEnBase64, String tipoMimeDeLaImagen) {
        MensajeDeChat burbujaDeRespuesta = new MensajeDeChat(idConversacionActual, "LogiDesign esta pensando...", MensajeDeChat.TIPO_IA);
        mensajesDelChat.add(burbujaDeRespuesta);
        int indiceDeLaRespuesta = mensajesDelChat.size() - 1;
        adaptadorDeMensajes.notifyItemInserted(indiceDeLaRespuesta);
        listaDeMensajes.smoothScrollToPosition(indiceDeLaRespuesta);

        if (indiceDeLaRespuesta == 1 && imagenEnBase64 == null
                && RespuestasDelChat.esSaludoInicial(mensajeDelUsuario)) {
            burbujaDeRespuesta.asignarTexto(RespuestasDelChat.SALUDO);
            accesoAlHistorial.insertarMensaje(idConversacionActual, burbujaDeRespuesta);
            adaptadorDeMensajes.notifyItemChanged(indiceDeLaRespuesta);
            return;
        }

        List<MensajeDeChat> historialPrevio = new ArrayList<>();
        if (mensajesDelChat.size() > 2) {
            historialPrevio.addAll(mensajesDelChat.subList(0, mensajesDelChat.size() - 2));
        }

        if (indiceDelModeloSeleccionado == 0) {
            String mensajeParaOllama = (imagenEnBase64 != null)
                    ? "(El usuario adjunto una imagen de su negocio) " + mensajeDelUsuario
                    : mensajeDelUsuario;
            servicioOllama.enviarMensaje(ActividadPrincipal.this, historialPrevio, mensajeParaOllama, new ServicioOllama.RespuestaDeOllama() {
                @Override
                public void alRecibirRespuesta(String textoDeRespuesta) {
                    procesarRespuestaIA(burbujaDeRespuesta, textoDeRespuesta);
                    adaptadorDeMensajes.notifyItemChanged(indiceDeLaRespuesta);
                    listaDeMensajes.smoothScrollToPosition(indiceDeLaRespuesta);
                }

                @Override
                public void alRecibirError(String mensajeDeError) {
                    Toast.makeText(ActividadPrincipal.this, "Ollama no disponible: usando motor local", Toast.LENGTH_SHORT).show();
                    String respuestaAlternativa = obtenerRespuestaDelMotorLocal(mensajeDelUsuario);
                    procesarRespuestaIA(burbujaDeRespuesta, respuestaAlternativa);
                    adaptadorDeMensajes.notifyItemChanged(indiceDeLaRespuesta);
                    listaDeMensajes.smoothScrollToPosition(indiceDeLaRespuesta);
                }
            });
        } else if (indiceDelModeloSeleccionado == 1) {
            // Modo local offline
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                String respuestaLocal = obtenerRespuestaDelMotorLocal(mensajeDelUsuario);
                procesarRespuestaIA(burbujaDeRespuesta, respuestaLocal);
                adaptadorDeMensajes.notifyItemChanged(indiceDeLaRespuesta);
                listaDeMensajes.smoothScrollToPosition(indiceDeLaRespuesta);
            }, 500);
        } else {
            // Google Gemini
            servicioGemini.enviarMensaje(historialPrevio, mensajeDelUsuario, imagenEnBase64, tipoMimeDeLaImagen, new ServicioGemini.RespuestaDeGemini() {
                @Override
                public void alRecibirRespuesta(String textoDeRespuesta) {
                    procesarRespuestaIA(burbujaDeRespuesta, textoDeRespuesta);
                    adaptadorDeMensajes.notifyItemChanged(indiceDeLaRespuesta);
                    listaDeMensajes.smoothScrollToPosition(indiceDeLaRespuesta);
                }

                @Override
                public void alRecibirError(String mensajeDeError) {
                    Toast.makeText(ActividadPrincipal.this, "Gemini no disponible: usando motor local", Toast.LENGTH_SHORT).show();
                    String respuestaAlternativa = obtenerRespuestaDelMotorLocal(mensajeDelUsuario);
                    procesarRespuestaIA(burbujaDeRespuesta, respuestaAlternativa);
                    adaptadorDeMensajes.notifyItemChanged(indiceDeLaRespuesta);
                    listaDeMensajes.smoothScrollToPosition(indiceDeLaRespuesta);
                }
            });
        }
    }

    private boolean respuestaVigente(MensajeDeChat burbuja) {
        // Descarta respuestas tard?as si se cerr? la pantalla o la burbuja ya no pertenece al chat visible.
        return !isFinishing() && !isDestroyed() && mensajesDelChat.contains(burbuja);
    }

    private void actualizarBurbuja(MensajeDeChat burbuja) {
        int indice = mensajesDelChat.indexOf(burbuja);
        if (indice == -1) return;
        adaptadorDeMensajes.notifyItemChanged(indice);
        listaDeMensajes.smoothScrollToPosition(indice);
    }


    private void procesarRespuestaIA(MensajeDeChat burbuja, String respuestaCompleta) {
        if (!respuestaVigente(burbuja)) return;
        if (respuestaCompleta == null) {
            burbuja.asignarTexto("Hubo un detalle al procesar la respuesta.");
            accesoAlHistorial.insertarMensaje(idConversacionActual, burbuja);
            return;
        }

        // La etiqueta contiene los datos de la web. Al usuario se le muestra solo el texto de la respuesta.
        String inicioDeEtiqueta = "[LOGIDESIGN_WEB_READY:";
        int indiceDeEtiqueta = respuestaCompleta.indexOf(inicioDeEtiqueta);

        if (indiceDeEtiqueta != -1) {
            int finDeEtiqueta = respuestaCompleta.indexOf("]", indiceDeEtiqueta);
            if (finDeEtiqueta != -1) {
                String contenidoDeEtiqueta = respuestaCompleta.substring(indiceDeEtiqueta + inicioDeEtiqueta.length(), finDeEtiqueta);

                String[] camposDeEtiqueta = contenidoDeEtiqueta.split("\\|");
                String nicho = camposDeEtiqueta.length > 0 && !camposDeEtiqueta[0].trim().isEmpty() ? camposDeEtiqueta[0].trim() : (nichoActual.isEmpty() ? "restaurantes" : nichoActual);
                String nombre = camposDeEtiqueta.length > 1 && !camposDeEtiqueta[1].trim().isEmpty() ? camposDeEtiqueta[1].trim() : (nombreActual.isEmpty() ? "Mi Negocio" : nombreActual);
                String telefono = camposDeEtiqueta.length > 2 && !camposDeEtiqueta[2].trim().isEmpty() ? camposDeEtiqueta[2].trim() : (telefonoActual.isEmpty() ? "+34 600 000 000" : telefonoActual);
                String direccion = camposDeEtiqueta.length > 3 && !camposDeEtiqueta[3].trim().isEmpty() ? camposDeEtiqueta[3].trim() : (direccionActual.isEmpty() ? "Calle Principal" : direccionActual);
                String servicios = camposDeEtiqueta.length > 4 ? camposDeEtiqueta[4].trim() : serviciosActuales;

                var omitidos = OmisionesWeb.camposOmitidos(mensajesDelChat, burbuja);
                boolean corregirDireccion = omitidos.contains(OmisionesWeb.Campo.DIRECCION)
                        || OmisionesWeb.esValorOmitido(direccion);
                boolean corregirServicios = omitidos.contains(OmisionesWeb.Campo.SERVICIOS)
                        || OmisionesWeb.esValorOmitido(servicios);
                if (corregirDireccion) {
                    direccion = OmisionesWeb.valorPredeterminado(motorLocal, OmisionesWeb.Campo.DIRECCION, nicho);
                }
                if (corregirServicios) {
                    servicios = OmisionesWeb.valorPredeterminado(motorLocal, OmisionesWeb.Campo.SERVICIOS, nicho);
                }
                guardarWebLista(burbuja, resumenWeb(nombre, telefono, direccion, servicios),
                        nicho, nombre, telefono, direccion, servicios);
                return;
            }
        }

        burbuja.asignarTexto(RespuestasDelChat.preguntaVisible(respuestaCompleta));
        accesoAlHistorial.insertarMensaje(idConversacionActual, burbuja);
        actualizarSugerenciasRapidas();
    }

    private String resumenWeb(String nombre, String telefono, String direccion, String servicios) {
        return "¡Tu página web está lista! Pulsa el botón para verla.\n\n"
                + "Nombre: " + nombre + "\nTeléfono: " + telefono
                + "\nDirección: " + direccion + "\nEspecialidades: " + servicios;
    }

    private void guardarWebLista(MensajeDeChat burbuja, String resumen, String nicho, String nombre,
            String telefono, String direccion, String servicios) {
        nichoActual = nicho;
        nombreActual = nombre;
        telefonoActual = telefono;
        direccionActual = direccion;
        serviciosActuales = servicios;
        webCreada = true;
        enviarEstadoAlMotor();

        burbuja.asignarTexto(resumen);
        burbuja.marcarWebLista(true);
        burbuja.asignarNicho(nicho);
        burbuja.asignarNombreDelNegocio(nombre);
        burbuja.asignarTelefono(telefono);
        burbuja.asignarDireccion(direccion);
        burbuja.asignarServicios(servicios);
        actualizarSugerenciasRapidas();

        accesoAlHistorial.insertarMensaje(idConversacionActual, burbuja);
        accesoAlHistorial.actualizarConversacion(idConversacionActual, "Web: " + nombre,
                nicho, nombre, telefono, direccion, servicios, true);
    }

    private void enviarEstadoAlMotor() {
        if (motorLocal == null) motorLocal = new MotorLogiDesign();
        motorLocal.asignarNichoActual(nichoActual);
        motorLocal.asignarNombreActual(nombreActual);
        motorLocal.asignarTelefonoActual(telefonoActual);
        motorLocal.asignarDireccionActual(direccionActual);
        motorLocal.asignarServiciosActuales(serviciosActuales);
        motorLocal.marcarWebCreada(webCreada);
    }

    private void recuperarEstadoDelMotor() {
        if (motorLocal == null) return;
        nichoActual = motorLocal.obtenerNichoActual();
        nombreActual = motorLocal.obtenerNombreActual();
        telefonoActual = motorLocal.obtenerTelefonoActual();
        direccionActual = motorLocal.obtenerDireccionActual();
        serviciosActuales = motorLocal.obtenerServiciosActuales();
        webCreada = motorLocal.seHaCreadoLaWeb();
    }

    private String obtenerRespuestaDelMotorLocal(String mensajeDelUsuario) {
        enviarEstadoAlMotor();
        actualizarSugerenciasRapidas();
        String respuesta = motorLocal.procesarMensaje(mensajeDelUsuario);
        recuperarEstadoDelMotor();

        if (idConversacionActual > 0 && !nichoActual.isEmpty()) {
            if (!nombreActual.isEmpty() && webCreada) {
                accesoAlHistorial.actualizarTitulo(idConversacionActual, "Web: " + nombreActual);
            } else {
                accesoAlHistorial.actualizarTitulo(idConversacionActual, "Web: " + motorLocal.obtenerNombreVisibleDelNicho(nichoActual));
            }
        }
        return respuesta;
    }

    private void configurarMenuLateral() {
        vistaDelMenuLateral.setNavigationItemSelectedListener(elemento -> {
            int idDelElemento = elemento.getItemId();
            if (idDelElemento == R.id.nav_chats) {
                startActivity(new Intent(this, ActividadDeConversaciones.class));
            } else if (idDelElemento == R.id.nav_projects) {
                startActivity(new Intent(this, ActividadDeProyectos.class));
            }
            contenedorDelMenuLateral.closeDrawer(GravityCompat.START);
            return true;
        });

        LinearLayout panelDelPerfil = findViewById(R.id.layoutUserFooter);
        if (panelDelPerfil != null) {
            panelDelPerfil.setOnClickListener(v -> {
                Toast.makeText(this, "Perfil de Diovar", Toast.LENGTH_SHORT).show();
                contenedorDelMenuLateral.closeDrawer(GravityCompat.START);
            });
        }
    }

    private void configurarAccionDeRetroceso() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (contenedorDelMenuLateral.isDrawerOpen(GravityCompat.START)) {
                    contenedorDelMenuLateral.closeDrawer(GravityCompat.START);
                } else if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    cerrarFragmentoActivo();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    public void abrirHistorialDeConversaciones() {
        android.widget.FrameLayout contenedorDelHistorial = findViewById(R.id.fragment_container);
        if (contenedorDelHistorial != null) {
            contenedorDelHistorial.setVisibility(View.VISIBLE);
        }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, HistorialDeConversaciones.crearInstancia())
                .addToBackStack("conversations")
                .commit();
    }

    private void cerrarFragmentoActivo() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        }
        android.widget.FrameLayout contenedorDelHistorial = findViewById(R.id.fragment_container);
        if (contenedorDelHistorial != null) {
            contenedorDelHistorial.setVisibility(View.GONE);
        }
    }

    @Override
    public void alSeleccionarConversacion(long idDeConversacion) {
        cerrarFragmentoActivo();
        cargarConversacionEspecifica(idDeConversacion);
    }

    @Override
    public void alSolicitarNuevaConversacion() {
        cerrarFragmentoActivo();
        iniciarNuevoChatLimpio();
    }

    @Override
    public void alCerrarHistorial() {
        cerrarFragmentoActivo();
    }

    private void actualizarSugerenciasRapidas() {
        if (contenedorDeSugerencias == null || panelDesplazableDeSugerencias == null) return;
        contenedorDeSugerencias.removeAllViews();

        List<String> sugerencias = new ArrayList<>();

        if (OmisionesWeb.campoPendiente(mensajesDelChat) != null) {
            sugerencias.add("Omitir");
        } else if (mensajesDelChat.isEmpty() && (nichoActual == null || nichoActual.isEmpty())) {
            sugerencias.add("Restaurantes");
            sugerencias.add("Taller");
            sugerencias.add("Veterinaria");
            sugerencias.add("Reformas");
            sugerencias.add("Abogados");
            sugerencias.add("Dental");
        }

        if (sugerencias.isEmpty()) {
            panelDesplazableDeSugerencias.setVisibility(View.GONE);
        } else {
            panelDesplazableDeSugerencias.setVisibility(View.VISIBLE);
            for (String texto : sugerencias) {
                TextView vistaDeSugerencia = new TextView(this);
                vistaDeSugerencia.setText(texto);
                vistaDeSugerencia.setTextSize(13);
                vistaDeSugerencia.setTextColor(getResources().getColor(R.color.pill_text));
                vistaDeSugerencia.setBackgroundResource(R.drawable.bg_pill_button);
                vistaDeSugerencia.setPadding(32, 14, 32, 14);

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                lp.setMarginEnd(16);
                vistaDeSugerencia.setLayoutParams(lp);

                vistaDeSugerencia.setOnClickListener(v -> {
                    String textoParaEnviar = texto.equalsIgnoreCase("Omitir") ? "omitir" : texto;
                    campoDelMensaje.setText(textoParaEnviar);
                    enviarMensaje();
                });

                contenedorDeSugerencias.addView(vistaDeSugerencia);
            }
        }
    }

    private void mostrarConfiguracionDeOllama() {
        String servidorActual = ServicioOllama.obtenerServidorDeOllama(this);
        final EditText campoDelServidor = new EditText(this);
        campoDelServidor.setText(servidorActual);
        campoDelServidor.setHint("10.0.2.2:11434 o 192.168.1.X:11434");
        campoDelServidor.setPadding(40, 30, 40, 30);

        new AlertDialog.Builder(this)
                .setTitle("Servidor Ollama")
                .setMessage("Ingresa la IP y puerto de tu PC:\n- Emulador: 10.0.2.2:11434\n- Movil fisico: Tu IP local (ej. 192.168.1.50:11434)")
                .setView(campoDelServidor)
                .setPositiveButton("Guardar", (dialogo, opcion) -> {
                    String servidorNuevo = campoDelServidor.getText().toString().trim();
                    ServicioOllama.guardarServidorDeOllama(this, servidorNuevo);
                    Toast.makeText(this, "Servidor guardado: " + ServicioOllama.obtenerServidorDeOllama(this), Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton("Probar", (dialogo, opcion) -> {
                    String servidorDePrueba = campoDelServidor.getText().toString().trim();
                    Toast.makeText(this, "Probando conexion con Ollama...", Toast.LENGTH_SHORT).show();
                    servicioOllama.probarConexion(this, servidorDePrueba, new ServicioOllama.RespuestaDeOllama() {
                        @Override
                        public void alRecibirRespuesta(String textoDeRespuesta) {
                            Toast.makeText(ActividadPrincipal.this, "Conexion exitosa con Ollama!", Toast.LENGTH_LONG).show();
                        }

                        @Override
                        public void alRecibirError(String mensajeDeError) {
                            Toast.makeText(ActividadPrincipal.this, "Fallo: " + mensajeDeError, Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarSelectorDeModelos() {
        new AlertDialog.Builder(this)
                .setTitle("Seleccionar Motor")
                .setSingleChoiceItems(modelosLogiDesign, indiceDelModeloSeleccionado, (dialogo, opcion) -> {
                    indiceDelModeloSeleccionado = opcion;
                    textoDelModelo.setText(modelosLogiDesign[indiceDelModeloSeleccionado]);
                    dialogo.dismiss();
                    if (indiceDelModeloSeleccionado == 0) {
                        mostrarConfiguracionDeOllama();
                    } else {
                        Toast.makeText(this, "Seleccionado: " + modelosLogiDesign[indiceDelModeloSeleccionado], Toast.LENGTH_SHORT).show();
                    }
                })
                .setNeutralButton("Configurar IP", (dialogo, opcion) -> mostrarConfiguracionDeOllama())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarInformacionDeLogiDesignPro() {
        new AlertDialog.Builder(this)
                .setTitle("LogiDesign Pro")
                .setMessage("Funciones avanzadas, generador completo de sitios web y exportacion directa de codigo.")
                .setPositiveButton("Aceptar", (dialogo, opcion) -> Toast.makeText(this, "Suscripcion activada", Toast.LENGTH_SHORT).show())
                .setNegativeButton("Cerrar", null)
                .show();
    }

    private static final String CARACTERES_DE_ANIMACION = "!@#$%^&*<>~+=-_{}[]|:;?0123456789ABCDEFXYZ";
    private final java.util.Random generadorAleatorio = new java.util.Random();
    private int indiceDeCaracterFijo = 0;
    private int pasosDeAnimacion = 0;

    private void configurarAnimacionDeNichos() {
        if (textoDelEsloganAnimado == null) return;

        nichosDeEjemplo = new NichoDeEjemplo[]{
                new NichoDeEjemplo("RESTAURANTES", android.graphics.Color.parseColor("#E11D48"), android.graphics.Typeface.SERIF),
                new NichoDeEjemplo("REFORMAS", android.graphics.Color.parseColor("#D97706"), android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.NORMAL)),
                new NichoDeEjemplo("TALLER MECANICO", android.graphics.Color.parseColor("#EA580C"), android.graphics.Typeface.MONOSPACE),
                new NichoDeEjemplo("VETERINARIA", android.graphics.Color.parseColor("#16A34A"), android.graphics.Typeface.DEFAULT_BOLD),
                new NichoDeEjemplo("ABOGADOS", android.graphics.Color.parseColor("#1E3A8A"), android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD_ITALIC)),
                new NichoDeEjemplo("CLINICA DENTAL", android.graphics.Color.parseColor("#0284C7"), android.graphics.Typeface.create("sans-serif-light", android.graphics.Typeface.BOLD))
        };

        programadorDelEslogan = new Handler(Looper.getMainLooper());
        indiceDelNichoActual = 0;
        indiceDeCaracterFijo = 0;
        pasosDeAnimacion = 0;

        NichoDeEjemplo nichoInicial = nichosDeEjemplo[indiceDelNichoActual];
        textoDelEsloganAnimado.setTextColor(nichoInicial.color);
        textoDelEsloganAnimado.setTypeface(nichoInicial.tipografia);
        textoDelEsloganAnimado.setText(nichoInicial.nombreDelNicho);

        tareaDelEslogan = new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || isDestroyed()) return;

                NichoDeEjemplo nichoEnPantalla = nichosDeEjemplo[indiceDelNichoActual];
                String textoObjetivo = nichoEnPantalla.nombreDelNicho;
                int longitudDelTexto = textoObjetivo.length();

                if (indiceDeCaracterFijo < longitudDelTexto) {
                    StringBuilder textoAnimado = new StringBuilder();
                    for (int i = 0; i < longitudDelTexto; i++) {
                        if (i < indiceDeCaracterFijo) {
                            textoAnimado.append(textoObjetivo.charAt(i));
                        } else if (textoObjetivo.charAt(i) == ' ') {
                            textoAnimado.append(' ');
                        } else {
                            int indiceAleatorio = generadorAleatorio.nextInt(CARACTERES_DE_ANIMACION.length());
                            textoAnimado.append(CARACTERES_DE_ANIMACION.charAt(indiceAleatorio));
                        }
                    }

                    textoDelEsloganAnimado.setText(textoAnimado.toString());
                    textoDelEsloganAnimado.setTextColor(nichoEnPantalla.color);
                    textoDelEsloganAnimado.setTypeface(nichoEnPantalla.tipografia);

                    pasosDeAnimacion++;
                    if (pasosDeAnimacion >= 2) {
                        indiceDeCaracterFijo++;
                        pasosDeAnimacion = 0;
                    }

                    programadorDelEslogan.postDelayed(this, 40);
                } else {
                    textoDelEsloganAnimado.setText(textoObjetivo);
                    textoDelEsloganAnimado.setTextColor(nichoEnPantalla.color);
                    textoDelEsloganAnimado.setTypeface(nichoEnPantalla.tipografia);

                    programadorDelEslogan.postDelayed(() -> {
                        if (isFinishing() || isDestroyed()) return;

                        indiceDelNichoActual = (indiceDelNichoActual + 1) % nichosDeEjemplo.length;
                        indiceDeCaracterFijo = 0;
                        pasosDeAnimacion = 0;
                        NichoDeEjemplo siguienteNicho = nichosDeEjemplo[indiceDelNichoActual];
                        textoDelEsloganAnimado.setTextColor(siguienteNicho.color);
                        textoDelEsloganAnimado.setTypeface(siguienteNicho.tipografia);

                        programadorDelEslogan.post(tareaDelEslogan);
                    }, 2200);
                }
            }
        };

        programadorDelEslogan.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            indiceDelNichoActual = 1;
            indiceDeCaracterFijo = 0;
            pasosDeAnimacion = 0;
            NichoDeEjemplo siguienteNicho = nichosDeEjemplo[indiceDelNichoActual];
            textoDelEsloganAnimado.setTextColor(siguienteNicho.color);
            textoDelEsloganAnimado.setTypeface(siguienteNicho.tipografia);
            programadorDelEslogan.post(tareaDelEslogan);
        }, 2200);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (programadorDelEslogan != null && tareaDelEslogan != null) {
            programadorDelEslogan.removeCallbacksAndMessages(null);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (idConversacionActual > 0 && accesoAlHistorial.obtenerConversacion(idConversacionActual) == null) {
            iniciarNuevoChatLimpio();
        }
        if (programadorDelEslogan != null && tareaDelEslogan != null) {
            programadorDelEslogan.removeCallbacksAndMessages(null);
            programadorDelEslogan.postDelayed(tareaDelEslogan, 1000);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (programadorDelEslogan != null) {
            programadorDelEslogan.removeCallbacksAndMessages(null);
        }
    }
}
