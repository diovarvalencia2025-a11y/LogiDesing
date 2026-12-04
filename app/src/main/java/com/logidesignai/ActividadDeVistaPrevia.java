package com.logidesignai;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.text.TextUtils;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ActividadDeVistaPrevia extends AppCompatActivity {

    public static final String EXTRA_NICHO = "EXTRA_NICHE";
    public static final String EXTRA_NOMBRE = "EXTRA_NOMBRE";
    public static final String EXTRA_TELEFONO = "EXTRA_TELEFONO";
    public static final String EXTRA_DIRECCION = "EXTRA_DIRECCION";
    public static final String EXTRA_SERVICIOS = "EXTRA_SERVICIOS";

    private TextView tituloVistaPrevia;
    private TextView subtituloVistaPrevia;
    private ImageButton botonVolver;
    private ImageButton botonCopiarCodigo;

    private TextView pestanaVistaPrevia;
    private TextView pestanaCodigo;
    private WebView vistaWeb;
    private ScrollView panelDesplazableDeCodigo;
    private TextView textoCodigoHtml;

    private String htmlGenerado = "";
    private String urlBaseDeLaPlantilla = "";

    @Override
    protected void onCreate(Bundle estadoGuardado) {
        super.onCreate(estadoGuardado);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_preview);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainPreview), (v, espaciosDelSistema) -> {
            Insets margenesDeBarras = espaciosDelSistema.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(margenesDeBarras.left, margenesDeBarras.top, margenesDeBarras.right, margenesDeBarras.bottom);
            return espaciosDelSistema;
        });

        conectarElementosDeVista();
        prepararWebPersonalizada();
        configurarAccionesDeLaVista();
    }

    private void conectarElementosDeVista() {
        tituloVistaPrevia = findViewById(R.id.tvPreviewTitle);
        subtituloVistaPrevia = findViewById(R.id.tvPreviewSubtitle);
        botonVolver = findViewById(R.id.btnBackPreview);
        botonCopiarCodigo = findViewById(R.id.btnCopyCode);

        pestanaVistaPrevia = findViewById(R.id.tabPreview);
        pestanaCodigo = findViewById(R.id.tabCode);
        vistaWeb = findViewById(R.id.webViewPreview);
        panelDesplazableDeCodigo = findViewById(R.id.scrollCodePreview);
        textoCodigoHtml = findViewById(R.id.tvCodePreview);

        WebSettings configuracionWeb = vistaWeb.getSettings();
        configuracionWeb.setJavaScriptEnabled(true);
        configuracionWeb.setDomStorageEnabled(true);
        configuracionWeb.setLoadWithOverviewMode(true);
        configuracionWeb.setUseWideViewPort(true);
        configuracionWeb.setBuiltInZoomControls(true);
        configuracionWeb.setDisplayZoomControls(false);
        configuracionWeb.setMediaPlaybackRequiresUserGesture(false);

        vistaWeb.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView vista, String url) {
                if (url != null && (url.startsWith("tel:") || url.startsWith("https://wa.me/") || url.startsWith("whatsapp://"))) {
                    try {
                        Intent intencion = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        startActivity(intencion);
                        return true;
                    } catch (Exception e) {
                        Toast.makeText(ActividadDeVistaPrevia.this, "No hay aplicacion para abrir el enlace", Toast.LENGTH_SHORT).show();
                        return true;
                    }
                }
                return false;
            }
        });
    }

    private void prepararWebPersonalizada() {
        String nicho = getIntent().getStringExtra(EXTRA_NICHO);
        String nombre = getIntent().getStringExtra(EXTRA_NOMBRE);
        String telefono = getIntent().getStringExtra(EXTRA_TELEFONO);
        String direccion = getIntent().getStringExtra(EXTRA_DIRECCION);
        String servicios = getIntent().getStringExtra(EXTRA_SERVICIOS);

        if (nicho == null || nicho.isEmpty()) nicho = "restaurantes";
        if (nombre == null || nombre.isEmpty()) nombre = "Mi Negocio Digital";
        if (telefono == null || telefono.isEmpty()) telefono = "+34 600 000 000";
        if (OmisionesWeb.esValorOmitido(direccion) || OmisionesWeb.esValorOmitido(servicios)) {
            MotorLogiDesign motor = new MotorLogiDesign();
            if (OmisionesWeb.esValorOmitido(direccion)) {
                direccion = OmisionesWeb.valorPredeterminado(motor, OmisionesWeb.Campo.DIRECCION, nicho);
            }
            if (OmisionesWeb.esValorOmitido(servicios)) {
                servicios = OmisionesWeb.valorPredeterminado(motor, OmisionesWeb.Campo.SERVICIOS, nicho);
            }
        }
        if (direccion == null || direccion.isEmpty()) direccion = "Calle Principal, Ciudad";

        tituloVistaPrevia.setText(nombre);
        subtituloVistaPrevia.setText("Web Oficial | " + nicho.toUpperCase());

        String carpetaDePlantilla = identificarPlantillaDelNegocio(nicho);
        String rutaDePlantilla = "templates/" + carpetaDePlantilla + "/index.html";
        urlBaseDeLaPlantilla = "file:///android_asset/templates/" + carpetaDePlantilla + "/";

        String htmlDePlantilla = GestorPlantillas.cargarPlantilla(this, rutaDePlantilla);
        // Cada plantilla alternativa necesita su propia ruta base para encontrar sus im?genes y estilos.
        if (htmlDePlantilla.isEmpty()) {
            htmlDePlantilla = GestorPlantillas.cargarPlantilla(this, "templates/burdina/index.html");
            urlBaseDeLaPlantilla = "file:///android_asset/templates/burdina/";
        }

        String digitosDelTelefono = telefono.replaceAll("[^0-9]", "");
        if (digitosDelTelefono.length() == 9 && !digitosDelTelefono.startsWith("34")) {
            digitosDelTelefono = "34" + digitosDelTelefono;
        }
        String enlaceDeWhatsApp = "https://wa.me/" + digitosDelTelefono;

        String htmlServicios = construirSeccionDeServicios(servicios, carpetaDePlantilla);

        htmlGenerado = htmlDePlantilla
                .replace("{{NOMBRE_NEGOCIO}}", TextUtils.htmlEncode(nombre))
                .replace("{{TELEFONO}}", TextUtils.htmlEncode(telefono))
                .replace("{{ENLACE_WHATSAPP}}", enlaceDeWhatsApp)
                .replace("{{DIRECCION}}", TextUtils.htmlEncode(direccion))
                .replace("{{SERVICIOS}}", htmlServicios)
                .replace("{{SERVICIOS_TEXTO}}", TextUtils.htmlEncode(
                        servicios == null || servicios.trim().isEmpty() || servicios.startsWith("<div")
                                ? consultarServicioInicial(carpetaDePlantilla) : servicios.trim()));

        vistaWeb.loadDataWithBaseURL(urlBaseDeLaPlantilla, htmlGenerado, "text/html", "UTF-8", null);
        textoCodigoHtml.setText(htmlGenerado);
    }

    private String identificarPlantillaDelNegocio(String nicho) {
        String nichoEnMinusculas = nicho.toLowerCase();
        if (nichoEnMinusculas.contains("burdina") || nichoEnMinusculas.contains("asador") || nichoEnMinusculas.contains("restauran") || nichoEnMinusculas.contains("bar") || nichoEnMinusculas.contains("comida")) {
            return "burdina";
        } else if (nichoEnMinusculas.contains("dental") || nichoEnMinusculas.contains("dentist") || nichoEnMinusculas.contains("diente")) {
            return "dental";
        } else if (nichoEnMinusculas.contains("taller") || nichoEnMinusculas.contains("mecanic") || nichoEnMinusculas.contains("coche")) {
            return "taller";
        } else if (nichoEnMinusculas.contains("veterina") || nichoEnMinusculas.contains("mascota") || nichoEnMinusculas.contains("animal")) {
            return "veterinaria";
        } else if (nichoEnMinusculas.contains("reforma") || nichoEnMinusculas.contains("obra") || nichoEnMinusculas.contains("construc")) {
            return "reformas";
        } else if (nichoEnMinusculas.contains("abogado") || nichoEnMinusculas.contains("legal") || nichoEnMinusculas.contains("despacho")) {
            return "abogados";
        }
        return "burdina";
    }

    private String construirSeccionDeServicios(String servicios, String carpetaDePlantilla) {
        if (servicios != null && servicios.startsWith("<div")) {
            return servicios;
        }

        if (carpetaDePlantilla == null || carpetaDePlantilla.isEmpty()) {
            carpetaDePlantilla = "restaurantes";
        }

        // Obtener titulo por defecto del servicio
        String servicioTitulo = (servicios != null && !servicios.trim().isEmpty()) ? servicios.trim() : consultarServicioInicial(carpetaDePlantilla);

        // Cargar plantilla HTML desde assets
        String plantillaDeServicios = GestorPlantillas.cargarPlantillaServicios(this, carpetaDePlantilla);

        return plantillaDeServicios.replace("{{SERVICIO_PRINCIPAL}}", TextUtils.htmlEncode(servicioTitulo));
    }

    private String consultarServicioInicial(String carpetaDePlantilla) {
        switch (carpetaDePlantilla.toLowerCase()) {
            case "taller":
                return "Mantenimiento Oficial & Revisiones";
            case "veterinaria":
                return "Consulta General & Vacunacion";
            case "reformas":
                return "Reformas de Cocinas a Medida";
            case "abogados":
                return "Derecho Bancario y Financiero";
            case "dental":
                return "Dental Veneers";
            case "restaurantes":
            default:
                return "Chuleton Tomahawk Madurado a la Brasa";
        }
    }

    private void configurarAccionesDeLaVista() {
        botonVolver.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        // Alternar a Vista Previa
        pestanaVistaPrevia.setOnClickListener(v -> {
            pestanaVistaPrevia.setBackgroundColor(0xFF334155);
            pestanaVistaPrevia.setTextColor(0xFFFFFFFF);
            pestanaCodigo.setBackgroundColor(0xFF0F172A);
            pestanaCodigo.setTextColor(0xFF94A3B8);

            vistaWeb.setVisibility(View.VISIBLE);
            panelDesplazableDeCodigo.setVisibility(View.GONE);
        });

        // Alternar a Codigo HTML
        pestanaCodigo.setOnClickListener(v -> {
            pestanaCodigo.setBackgroundColor(0xFF334155);
            pestanaCodigo.setTextColor(0xFFFFFFFF);
            pestanaVistaPrevia.setBackgroundColor(0xFF0F172A);
            pestanaVistaPrevia.setTextColor(0xFF94A3B8);

            vistaWeb.setVisibility(View.GONE);
            panelDesplazableDeCodigo.setVisibility(View.VISIBLE);
        });

        // Copiar Codigo al Portapapeles
        botonCopiarCodigo.setOnClickListener(v -> {
            ClipboardManager portapapeles = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData contenidoParaCopiar = ClipData.newPlainText("Codigo HTML LogiDesign AI", htmlGenerado);
            if (portapapeles != null) {
                portapapeles.setPrimaryClip(contenidoParaCopiar);
                Toast.makeText(this, "Codigo HTML copiado al portapapeles!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
