package com.logidesignai;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AdaptadorDeConversaciones extends RecyclerView.Adapter<AdaptadorDeConversaciones.FilaDeConversacion> {

    public interface OyenteDePulsacionesDeConversacion {
        void alPulsarConversacion(ResumenDeConversacion conversacion);
        void alMantenerPulsadaConversacion(ResumenDeConversacion conversacion);
    }

    private final List<ResumenDeConversacion> conversacionesVisibles = new ArrayList<>();
    private final List<ResumenDeConversacion> todasLasConversaciones = new ArrayList<>();
    private final OyenteDePulsacionesDeConversacion oyente;

    public AdaptadorDeConversaciones(List<ResumenDeConversacion> conversaciones, OyenteDePulsacionesDeConversacion oyente) {
        this.oyente = oyente;
        actualizarDatos(conversaciones);
    }

    public void actualizarDatos(List<ResumenDeConversacion> nuevaLista) {
        conversacionesVisibles.clear();
        todasLasConversaciones.clear();
        if (nuevaLista != null) {
            conversacionesVisibles.addAll(nuevaLista);
            todasLasConversaciones.addAll(nuevaLista);
        }
        notifyDataSetChanged();
    }

    public void filtrar(String texto) {
        conversacionesVisibles.clear();
        if (texto == null || texto.trim().isEmpty()) {
            conversacionesVisibles.addAll(todasLasConversaciones);
        } else {
            String busqueda = texto.toLowerCase().trim();
            for (ResumenDeConversacion conversacion : todasLasConversaciones) {
                if (conversacion.obtenerTitulo().toLowerCase().contains(busqueda) ||
                        (conversacion.obtenerNicho() != null && conversacion.obtenerNicho().toLowerCase().contains(busqueda))) {
                    conversacionesVisibles.add(conversacion);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FilaDeConversacion onCreateViewHolder(@NonNull ViewGroup contenedor, int tipoDeVista) {
        View vista = LayoutInflater.from(contenedor.getContext())
                .inflate(R.layout.item_conversation, contenedor, false);
        return new FilaDeConversacion(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull FilaDeConversacion fila, int posicion) {
        ResumenDeConversacion conversacion = conversacionesVisibles.get(posicion);
        fila.tituloDeConversacion.setText(conversacion.obtenerTitulo());
        fila.tiempoDeConversacion.setText(conversacion.formatearTiempoRelativo());

        fila.itemView.setOnClickListener(v -> {
            if (oyente != null) {
                oyente.alPulsarConversacion(conversacion);
            }
        });

        fila.itemView.setOnLongClickListener(v -> {
            if (oyente != null) {
                oyente.alMantenerPulsadaConversacion(conversacion);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return conversacionesVisibles.size();
    }

    static class FilaDeConversacion extends RecyclerView.ViewHolder {
        TextView tituloDeConversacion;
        TextView tiempoDeConversacion;

        public FilaDeConversacion(@NonNull View vistaDeFila) {
            super(vistaDeFila);
            tituloDeConversacion = vistaDeFila.findViewById(R.id.tvConversationTitle);
            tiempoDeConversacion = vistaDeFila.findViewById(R.id.tvConversationTime);
        }
    }
}
