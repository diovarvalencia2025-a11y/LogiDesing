package com.diovar.logidesignai;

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

public class PreviewActivity extends AppCompatActivity {

    public static final String EXTRA_NICHE = "EXTRA_NICHE";
    public static final String EXTRA_NOMBRE = "EXTRA_NOMBRE";
    public static final String EXTRA_TELEFONO = "EXTRA_TELEFONO";
    public static final String EXTRA_DIRECCION = "EXTRA_DIRECCION";
    public static final String EXTRA_SERVICIOS = "EXTRA_SERVICIOS";

    private TextView tvPreviewTitle;
    private TextView tvPreviewSubtitle;
    private ImageButton btnBackPreview;
    private ImageButton btnCopyCode;

    private TextView tabPreview;
    private TextView tabCode;
    private WebView webViewPreview;
    private ScrollView scrollCodePreview;
    private TextView tvCodePreview;

    private String generatedHtml = "";
    private String customBaseUrl = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_preview);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainPreview), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        loadAndCustomizeTemplate();
        setupListeners();
    }

    private void initViews() {
        tvPreviewTitle = findViewById(R.id.tvPreviewTitle);
        tvPreviewSubtitle = findViewById(R.id.tvPreviewSubtitle);
        btnBackPreview = findViewById(R.id.btnBackPreview);
        btnCopyCode = findViewById(R.id.btnCopyCode);

        tabPreview = findViewById(R.id.tabPreview);
        tabCode = findViewById(R.id.tabCode);
        webViewPreview = findViewById(R.id.webViewPreview);
        scrollCodePreview = findViewById(R.id.scrollCodePreview);
        tvCodePreview = findViewById(R.id.tvCodePreview);

        WebSettings settings = webViewPreview.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setMediaPlaybackRequiresUserGesture(false);

        webViewPreview.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url != null && (url.startsWith("tel:") || url.startsWith("https://wa.me/") || url.startsWith("whatsapp://"))) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        startActivity(intent);
                        return true;
                    } catch (Exception e) {
                        Toast.makeText(PreviewActivity.this, "No hay aplicacion para abrir el enlace", Toast.LENGTH_SHORT).show();
                        return true;
                    }
                }
                return false;
            }
        });
    }

    private void loadAndCustomizeTemplate() {
        String niche = getIntent().getStringExtra(EXTRA_NICHE);
        String nombre = getIntent().getStringExtra(EXTRA_NOMBRE);
        String telefono = getIntent().getStringExtra(EXTRA_TELEFONO);
        String direccion = getIntent().getStringExtra(EXTRA_DIRECCION);
        String servicios = getIntent().getStringExtra(EXTRA_SERVICIOS);

        if (niche == null || niche.isEmpty()) niche = "restaurantes";
        if (nombre == null || nombre.isEmpty()) nombre = "Mi Negocio Digital";
        if (telefono == null || telefono.isEmpty()) telefono = "+34 600 000 000";
        if (direccion == null || direccion.isEmpty()) direccion = "Calle Principal, Ciudad";

        tvPreviewTitle.setText(nombre);
        tvPreviewSubtitle.setText("Web Oficial | " + niche.toUpperCase());

        String folderName = mapearCarpetaNicho(niche);
        String templatePath = "templates/" + folderName + "/index.html";
        customBaseUrl = "file:///android_asset/templates/" + folderName + "/";

        String rawHtml = AssetUtils.leerAsset(this, templatePath);
        if (rawHtml.isEmpty()) {
            rawHtml = AssetUtils.leerAsset(this, "templates/burdina/index.html");
            customBaseUrl = "file:///android_asset/templates/burdina/";
        }
        if (rawHtml.isEmpty()) {
            rawHtml = AssetUtils.leerAsset(this, "templates/restaurantes/index.html");
            customBaseUrl = "file:///android_asset/templates/restaurantes/";
        }

        String cleanPhone = telefono.replaceAll("[^0-9]", "");
        if (cleanPhone.length() == 9 && !cleanPhone.startsWith("34")) {
            cleanPhone = "34" + cleanPhone;
        }
        String whatsappLink = "https://wa.me/" + cleanPhone;

        String htmlServicios = generarServiciosHtml(servicios, folderName);

        generatedHtml = rawHtml
                .replace("{{NOMBRE_NEGOCIO}}", TextUtils.htmlEncode(nombre))
                .replace("{{TELEFONO}}", TextUtils.htmlEncode(telefono))
                .replace("{{ENLACE_WHATSAPP}}", whatsappLink)
                .replace("{{DIRECCION}}", TextUtils.htmlEncode(direccion))
                .replace("{{SERVICIOS}}", htmlServicios);

        webViewPreview.loadDataWithBaseURL(customBaseUrl, generatedHtml, "text/html", "UTF-8", null);
        tvCodePreview.setText(generatedHtml);
    }

    private String mapearCarpetaNicho(String input) {
        String lower = input.toLowerCase();
        if (lower.contains("burdina") || lower.contains("asador") || lower.contains("restauran") || lower.contains("bar") || lower.contains("comida")) {
            return "burdina";
        } else if (lower.contains("dental") || lower.contains("dentist") || lower.contains("diente")) {
            return "dental";
        } else if (lower.contains("taller") || lower.contains("mecanic") || lower.contains("coche")) {
            return "taller";
        } else if (lower.contains("veterina") || lower.contains("mascota") || lower.contains("animal")) {
            return "veterinaria";
        } else if (lower.contains("reforma") || lower.contains("obra") || lower.contains("construc")) {
            return "reformas";
        } else if (lower.contains("abogado") || lower.contains("legal") || lower.contains("despacho")) {
            return "abogados";
        }
        return "restaurantes";
    }

    private String generarServiciosHtml(String servicios, String folder) {
        if (servicios != null && servicios.startsWith("<div")) {
            return servicios;
        }

        if (folder == null || folder.isEmpty()) {
            folder = "restaurantes";
        }

        // Obtener titulo por defecto del servicio
        String servicioTitulo = (servicios != null && !servicios.trim().isEmpty()) ? servicios.trim() : obtenerServicioPorDefecto(folder);

        // Cargar plantilla HTML desde assets
        String rutaAsset = "templates/servicios/servicios_" + folder + ".html";
        String htmlTemplate = AssetUtils.leerAsset(this, rutaAsset);

        if (htmlTemplate.isEmpty()) {
            htmlTemplate = AssetUtils.leerAsset(this, "templates/servicios/servicios_restaurantes.html");
        }

        return htmlTemplate.replace("{{SERVICIO_PRINCIPAL}}", TextUtils.htmlEncode(servicioTitulo));
    }

    private String obtenerServicioPorDefecto(String folder) {
        switch (folder.toLowerCase()) {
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

    private void setupListeners() {
        btnBackPreview.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        // Alternar a Vista Previa
        tabPreview.setOnClickListener(v -> {
            tabPreview.setBackgroundColor(0xFF334155);
            tabPreview.setTextColor(0xFFFFFFFF);
            tabCode.setBackgroundColor(0xFF0F172A);
            tabCode.setTextColor(0xFF94A3B8);

            webViewPreview.setVisibility(View.VISIBLE);
            scrollCodePreview.setVisibility(View.GONE);
        });

        // Alternar a Codigo HTML
        tabCode.setOnClickListener(v -> {
            tabCode.setBackgroundColor(0xFF334155);
            tabCode.setTextColor(0xFFFFFFFF);
            tabPreview.setBackgroundColor(0xFF0F172A);
            tabPreview.setTextColor(0xFF94A3B8);

            webViewPreview.setVisibility(View.GONE);
            scrollCodePreview.setVisibility(View.VISIBLE);
        });

        // Copiar Codigo al Portapapeles
        btnCopyCode.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Codigo HTML LogiDesign AI", generatedHtml);
            if (clipboard != null) {
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Codigo HTML copiado al portapapeles!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
