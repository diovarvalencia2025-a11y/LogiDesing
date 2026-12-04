package com.logidesignai;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ActividadDeProyectos extends AppCompatActivity {

    private ImageButton botonMenuDeProyectos;
    private ImageButton botonFiltrarProyectos;
    private EditText campoBuscarProyectos;
    private LinearLayout botonNuevoProyecto;

    @Override
    protected void onCreate(Bundle estadoGuardado) {
        super.onCreate(estadoGuardado);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_projects);

        ajustarMargenesDelSistema();
        conectarElementosDeVista();
        configurarAccionesDeLaVista();
    }

    private void ajustarMargenesDelSistema() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainProjects), (v, espaciosDelSistema) -> {
            Insets margenesDeBarras = espaciosDelSistema.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(margenesDeBarras.left, margenesDeBarras.top, margenesDeBarras.right, margenesDeBarras.bottom);
            return espaciosDelSistema;
        });
    }

    private void conectarElementosDeVista() {
        botonMenuDeProyectos = findViewById(R.id.btnMenuProjects);
        botonFiltrarProyectos = findViewById(R.id.btnFilterProjects);
        campoBuscarProyectos = findViewById(R.id.etSearchProjects);
        botonNuevoProyecto = findViewById(R.id.fabNewProject);
    }

    private void configurarAccionesDeLaVista() {
        botonMenuDeProyectos.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        botonFiltrarProyectos.setOnClickListener(v -> 
                Toast.makeText(this, "Filtros de proyectos", Toast.LENGTH_SHORT).show()
        );

        botonNuevoProyecto.setOnClickListener(v -> {
            Toast.makeText(this, "Creando nuevo proyecto web...", Toast.LENGTH_SHORT).show();
            Intent intencion = new Intent(this, ActividadPrincipal.class);
            intencion.putExtra("EXTRA_NUEVO_CHAT", true);
            intencion.putExtra("EXTRA_CONVERSACION_ID", -1L);
            // Si la pantalla principal ya existe, reutil?zala y entr?gale la solicitud de nuevo chat.
            intencion.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intencion);
            finish();
        });
    }
}
