package com.diovar.logidesignai;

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

import com.diovar.logidesignai.data.HistorialDao;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class ConversationsFragment extends Fragment implements ConversationAdapter.OnConversationClickListener {

    public interface OnConversationSelectedListener {
        void onConversationSelected(long conversationId);
        void onNewConversationRequested();
        void onCloseConversations();
    }

    private OnConversationSelectedListener listener;
    private ImageButton btnBackConversations;
    private ImageButton btnFilterConversations;
    private ImageButton btnSelectConversations;
    private EditText etSearchConversations;
    private LinearLayout fabNewChatConversations;
    private RecyclerView rvHistoryConversations;
    private TextView tvEmptyConversationsHint;
    private HistorialDao historialDao;
    private ConversationAdapter conversationAdapter;
    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();

    public ConversationsFragment() {
        // Constructor vacio requerido
    }

    public static ConversationsFragment newInstance() {
        return new ConversationsFragment();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnConversationSelectedListener) {
            listener = (OnConversationSelectedListener) context;
        } else {
            throw new ClassCastException(context.toString() + " debe implementar OnConversationSelectedListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_conversations, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);
        setupListeners();
        cargarHistorial();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarHistorial();
    }

    private void initViews(View view) {
        btnBackConversations = view.findViewById(R.id.btnBackConversations);
        btnFilterConversations = view.findViewById(R.id.btnFilterConversations);
        btnSelectConversations = view.findViewById(R.id.btnSelectConversations);
        etSearchConversations = view.findViewById(R.id.etSearchConversations);
        fabNewChatConversations = view.findViewById(R.id.fabNewChatConversations);
        rvHistoryConversations = view.findViewById(R.id.rvHistoryConversations);
        tvEmptyConversationsHint = view.findViewById(R.id.tvEmptyConversationsHint);

        if (getContext() != null) {
            historialDao = new HistorialDao(getContext());
        }
        rvHistoryConversations.setLayoutManager(new LinearLayoutManager(getContext()));
        conversationAdapter = new ConversationAdapter(new ArrayList<>(), this);
        rvHistoryConversations.setAdapter(conversationAdapter);
    }

    private void setupListeners() {
        btnBackConversations.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCloseConversations();
            }
        });

        btnFilterConversations.setOnClickListener(v -> {
            if (getContext() != null) {
                Toast.makeText(getContext(), R.string.desc_filters, Toast.LENGTH_SHORT).show();
            }
        });

        btnSelectConversations.setOnClickListener(v -> {
            if (getContext() == null || historialDao == null) return;
            new AlertDialog.Builder(getContext())
                    .setTitle(R.string.chats_title)
                    .setMessage("Deseas vaciar todas las conversaciones?")
                    .setPositiveButton("Vaciar todo", (dialog, which) -> {
                        dbExecutor.execute(() -> {
                            historialDao.borrarHistorial();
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

        fabNewChatConversations.setOnClickListener(v -> {
            if (listener != null) {
                listener.onNewConversationRequested();
            }
        });

        etSearchConversations.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarHistorial(s != null ? s.toString().trim() : null);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    public void cargarHistorial() {
        filtrarHistorial(etSearchConversations != null ? etSearchConversations.getText().toString().trim() : null);
    }

    private void filtrarHistorial(String filtro) {
        if (historialDao == null) return;

        // Consultar en hilo secundario
        dbExecutor.execute(() -> {
            List<ConversationItem> conversaciones = historialDao.obtenerConversaciones(filtro);
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (conversaciones == null || conversaciones.isEmpty()) {
                        tvEmptyConversationsHint.setVisibility(View.VISIBLE);
                        rvHistoryConversations.setVisibility(View.GONE);
                    } else {
                        tvEmptyConversationsHint.setVisibility(View.GONE);
                        rvHistoryConversations.setVisibility(View.VISIBLE);
                        conversationAdapter.actualizarDatos(conversaciones);
                    }
                });
            }
        });
    }

    @Override
    public void onConversationClick(ConversationItem item) {
        if (listener != null && item != null) {
            listener.onConversationSelected(item.getId());
        }
    }

    @Override
    public void onConversationLongClick(ConversationItem item) {
        if (getContext() == null || item == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle(item.getTitle())
                .setItems(new String[]{"Eliminar conversacion", "Cancelar"}, (dialog, which) -> {
                    if (which == 0) {
                        dbExecutor.execute(() -> {
                            historialDao.borrarConversacion(item.getId());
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
        dbExecutor.shutdown();
    }
}
