package com.logidesignai;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.logidesignai.datos.Historial;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class HistorialDeConversaciones extends Fragment implements AdaptadorDeConversaciones.OyenteDePulsacionesDeConversacion {

    public interface OyenteDelHistorial {
        void alSeleccionarConversacion(long idDeConversacion);
        void alSolicitarNuevaConversacion();
        void alCerrarHistorial();
    }

    private OyenteDelHistorial oyente;
    private ImageButton botonVolver;
    private ImageButton botonFiltrarConversaciones;
    private ImageButton botonSeleccionarConversaciones;
    private EditText campoBuscarConversaciones;
    private LinearLayout botonNuevaConversacion;
    private RecyclerView listaDeConversaciones;
    private TextView avisoDeHistorialVacio;
    private Historial accesoAlHistorial;
    private AdaptadorDeConversaciones adaptadorDeConversaciones;
    private final ExecutorService ejecutorDeBaseDeDatos = Executors.newSingleThreadExecutor();

    public HistorialDeConversaciones() {
        // Constructor vacio requerido
    }

    public static HistorialDeConversaciones crearInstancia() {
        return new HistorialDeConversaciones();
    }

    @Override
    public void onAttach(@NonNull Context contexto) {
        super.onAttach(contexto);
        if (contexto instanceof OyenteDelHistorial) {
            oyente = (OyenteDelHistorial) contexto;
        } else {
            throw new ClassCastException(contexto.toString() + " debe implementar OnConversationSelectedListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflador, @Nullable ViewGroup contenedor, @Nullable Bundle estadoGuardado) {
        return inflador.inflate(R.layout.fragment_conversations, contenedor, false);
    }

    @Override
    public void onViewCreated(@NonNull View vista, @Nullable Bundle estadoGuardado) {
        super.onViewCreated(vista, estadoGuardado);
        conectarElementosDeVista(vista);
        configurarAccionesDeLaVista();
        cargarHistorial();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarHistorial();
    }

    private void conectarElementosDeVista(View vista) {
        botonVolver = vista.findViewById(R.id.btnBackConversations);
        botonFiltrarConversaciones = vista.findViewById(R.id.btnFilterConversations);
        botonSeleccionarConversaciones = vista.findViewById(R.id.btnSelectConversations);
        campoBuscarConversaciones = vista.findViewById(R.id.etSearchConversations);
        botonNuevaConversacion = vista.findViewById(R.id.fabNewChatConversations);
        listaDeConversaciones = vista.findViewById(R.id.rvHistoryConversations);
        avisoDeHistorialVacio = vista.findViewById(R.id.tvEmptyConversationsHint);

        if (getContext() != null) {
            accesoAlHistorial = new Historial(getContext());
        }
        listaDeConversaciones.setLayoutManager(new LinearLayoutManager(getContext()));
        adaptadorDeConversaciones = new AdaptadorDeConversaciones(new ArrayList<>(), this);
        listaDeConversaciones.setAdapter(adaptadorDeConversaciones);
    }

    private void configurarAccionesDeLaVista() {
        botonVolver.setOnClickListener(v -> {
            if (oyente != null) {
                oyente.alCerrarHistorial();
            }
        });

        botonFiltrarConversaciones.setOnClickListener(v -> {
            if (getContext() != null) {
                Toast.makeText(getContext(), R.string.desc_filters, Toast.LENGTH_SHORT).show();
            }
        });

        botonSeleccionarConversaciones.setOnClickListener(v -> {
            if (getContext() == null || accesoAlHistorial == null) return;
            new AlertDialog.Builder(getContext())
                    .setTitle(R.string.chats_title)
                    .setMessage("Deseas vaciar todas las conversaciones?")
                    .setPositiveButton("Vaciar todo", (dialogo, opcion) -> {
                        ejecutorDeBaseDeDatos.execute(() -> {
                            accesoAlHistorial.borrarHistorial();
                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() -> {
                                    cargarHistorial();
                                    Toast.makeText(getContext(), "Historial vaciado", Toast.LENGTH_SHORT).show();
                                });
                            }
                        });
                    })
                    .setNegativeButton(R.string.btn_cancel, null)
                    .show();
        });

        botonNuevaConversacion.setOnClickListener(v -> {
            if (oyente != null) {
                oyente.alSolicitarNuevaConversacion();
            }
        });

        campoBuscarConversaciones.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int inicio, int cantidad, int posteriores) {}

            @Override
            public void onTextChanged(CharSequence s, int inicio, int anteriores, int cantidad) {
                filtrarHistorial(s != null ? s.toString().trim() : null);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    public void cargarHistorial() {
        filtrarHistorial(campoBuscarConversaciones != null ? campoBuscarConversaciones.getText().toString().trim() : null);
    }

    private void filtrarHistorial(String filtro) {
        if (accesoAlHistorial == null) return;

        // Consultar en hilo secundario
        ejecutorDeBaseDeDatos.execute(() -> {
            List<ResumenDeConversacion> conversaciones = accesoAlHistorial.obtenerConversaciones(filtro);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (conversaciones == null || conversaciones.isEmpty()) {
                        avisoDeHistorialVacio.setVisibility(View.VISIBLE);
                        listaDeConversaciones.setVisibility(View.GONE);
                    } else {
                        avisoDeHistorialVacio.setVisibility(View.GONE);
                        listaDeConversaciones.setVisibility(View.VISIBLE);
                        adaptadorDeConversaciones.actualizarDatos(conversaciones);
                    }
                });
            }
        });
    }

    @Override
    public void alPulsarConversacion(ResumenDeConversacion conversacion) {
        if (oyente != null && conversacion != null) {
            oyente.alSeleccionarConversacion(conversacion.obtenerId());
        }
    }

    @Override
    public void alMantenerPulsadaConversacion(ResumenDeConversacion conversacion) {
        if (getContext() == null || conversacion == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle(conversacion.obtenerTitulo())
                .setItems(new String[]{"Eliminar conversacion", "Cancelar"}, (dialogo, opcion) -> {
                    if (opcion == 0) {
                        ejecutorDeBaseDeDatos.execute(() -> {
                            accesoAlHistorial.borrarConversacion(conversacion.obtenerId());
                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() -> {
                                    cargarHistorial();
                                    Toast.makeText(getContext(), "Conversacion eliminada", Toast.LENGTH_SHORT).show();
                                });
                            }
                        });
                    }
                })
                .show();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        ejecutorDeBaseDeDatos.shutdown();
    }
}
