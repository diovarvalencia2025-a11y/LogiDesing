package com.logidesignai;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.logidesignai.datos.Historial;

import java.util.ArrayList;
import java.util.List;

public class ActividadDeConversaciones extends AppCompatActivity implements AdaptadorDeConversaciones.OyenteDePulsacionesDeConversacion {

    private ImageButton botonMenuDeConversaciones;
    private ImageButton botonFiltrarConversaciones;
    private ImageButton botonSeleccionarConversaciones;
    private EditText campoBuscarConversaciones;
    private LinearLayout botonNuevaConversacion;
    private RecyclerView listaDeConversaciones;
    private TextView avisoDeHistorialVacio;
    private Historial accesoAlHistorial;
    private AdaptadorDeConversaciones adaptadorDeConversaciones;

    @Override
    protected void onCreate(Bundle estadoGuardado) {
        super.onCreate(estadoGuardado);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chat);

        ajustarMargenesDelSistema();
        conectarElementosDeVista();
        configurarAccionesDeLaVista();
        cargarHistorial();
    }

    @Override
    protected void onResume() {
        // Recarga el historial al volver del chat para mostrar los cambios guardados.
        super.onResume();
        cargarHistorial();
    }

    private void ajustarMargenesDelSistema() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, espaciosDelSistema) -> {
            Insets margenesDeBarras = espaciosDelSistema.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(margenesDeBarras.left, margenesDeBarras.top, margenesDeBarras.right, margenesDeBarras.bottom);
            return espaciosDelSistema;
        });
    }

    private void conectarElementosDeVista() {
        botonMenuDeConversaciones = findViewById(R.id.btnMenuChats);
        botonFiltrarConversaciones = findViewById(R.id.btnFilterChats);
        botonSeleccionarConversaciones = findViewById(R.id.btnSelectChats);
        campoBuscarConversaciones = findViewById(R.id.etSearchChats);
        botonNuevaConversacion = findViewById(R.id.fabNewChat);
        listaDeConversaciones = findViewById(R.id.rvHistoryChats);
        avisoDeHistorialVacio = findViewById(R.id.tvEmptyChatsHint);

        accesoAlHistorial = new Historial(this);
        listaDeConversaciones.setLayoutManager(new LinearLayoutManager(this));
        adaptadorDeConversaciones = new AdaptadorDeConversaciones(new ArrayList<>(), this);
        listaDeConversaciones.setAdapter(adaptadorDeConversaciones);
    }

    private void cargarHistorial() {
        if (accesoAlHistorial == null) return;
        List<ResumenDeConversacion> conversaciones = accesoAlHistorial.obtenerConversaciones(null);
        if (conversaciones == null || conversaciones.isEmpty()) {
            avisoDeHistorialVacio.setVisibility(View.VISIBLE);
            listaDeConversaciones.setVisibility(View.GONE);
        } else {
            avisoDeHistorialVacio.setVisibility(View.GONE);
            listaDeConversaciones.setVisibility(View.VISIBLE);
            adaptadorDeConversaciones.actualizarDatos(conversaciones);
        }
    }

    private void configurarAccionesDeLaVista() {
        botonMenuDeConversaciones.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        botonFiltrarConversaciones.setOnClickListener(v -> 
                Toast.makeText(this, "Filtros de conversaciones", Toast.LENGTH_SHORT).show()
        );

        botonSeleccionarConversaciones.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Historial de conversaciones")
                    .setMessage("Deseas vaciar todas las conversaciones?")
                    .setPositiveButton("Vaciar todo", (dialogo, opcion) -> {
                        accesoAlHistorial.borrarHistorial();
                        cargarHistorial();
                        Toast.makeText(this, "Historial vaciado", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        // Busqueda en tiempo real
        campoBuscarConversaciones.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int inicio, int cantidad, int posteriores) {}

            @Override
            public void onTextChanged(CharSequence s, int inicio, int anteriores, int cantidad) {
                if (adaptadorDeConversaciones != null) {
                    adaptadorDeConversaciones.filtrar(s != null ? s.toString() : "");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Boton nuevo chat
        botonNuevaConversacion.setOnClickListener(v -> {
            Intent intencion = new Intent(this, ActividadPrincipal.class);
            intencion.putExtra("EXTRA_NUEVO_CHAT", true);
            intencion.putExtra("EXTRA_CONVERSACION_ID", -1L);
            intencion.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intencion);
            finish();
        });
    }

    @Override
    public void alPulsarConversacion(ResumenDeConversacion elemento) {
        // Abrir conversacion seleccionada
        Intent intencion = new Intent(this, ActividadPrincipal.class);
        intencion.putExtra("EXTRA_CONVERSACION_ID", elemento.obtenerId());
        intencion.putExtra("EXTRA_NUEVO_CHAT", false);
        intencion.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intencion);
        finish();
    }

    @Override
    public void alMantenerPulsadaConversacion(ResumenDeConversacion elemento) {
        new AlertDialog.Builder(this)
                .setTitle(elemento.obtenerTitulo())
                .setItems(new String[]{"Eliminar conversacion", "Cancelar"}, (dialogo, opcion) -> {
                    if (opcion == 0) {
                        accesoAlHistorial.borrarConversacion(elemento.obtenerId());
                        cargarHistorial();
                        Toast.makeText(this, "Conversacion eliminada", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}