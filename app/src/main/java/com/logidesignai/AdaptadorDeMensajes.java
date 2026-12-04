package com.logidesignai;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdaptadorDeMensajes extends RecyclerView.Adapter<AdaptadorDeMensajes.FilaDeMensaje> {

    private final List<MensajeDeChat> mensajes;

    public AdaptadorDeMensajes(List<MensajeDeChat> mensajes) {
        this.mensajes = mensajes;
    }

    @NonNull
    @Override
    public FilaDeMensaje onCreateViewHolder(@NonNull ViewGroup contenedor, int tipoDeVista) {
        View vista = LayoutInflater.from(contenedor.getContext())
                .inflate(R.layout.item_chat_message, contenedor, false);
        return new FilaDeMensaje(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull FilaDeMensaje fila, int posicion) {
        MensajeDeChat mensaje = mensajes.get(posicion);

        if (mensaje.obtenerTipo() == MensajeDeChat.TIPO_USUARIO) {
            fila.panelDelUsuario.setVisibility(View.VISIBLE);
            fila.panelDeIA.setVisibility(View.GONE);
            fila.textoDelUsuario.setText(mensaje.obtenerTexto());
        } else {
            fila.panelDelUsuario.setVisibility(View.GONE);
            fila.panelDeIA.setVisibility(View.VISIBLE);
            String textoLimpio = mensaje.obtenerTexto() != null ? mensaje.obtenerTexto().replace("**", "") : "";
            fila.textoDeIA.setText(textoLimpio);

            if (mensaje.estaListaLaWeb()) {
                fila.botonAbrirWeb.setVisibility(View.VISIBLE);
                fila.botonAbrirWeb.setOnClickListener(v -> {
                    android.content.Context contexto = v.getContext();
                    android.content.Intent intencion = new android.content.Intent(contexto, ActividadDeVistaPrevia.class);
                    intencion.putExtra(ActividadDeVistaPrevia.EXTRA_NICHO, mensaje.obtenerNicho());
                    intencion.putExtra(ActividadDeVistaPrevia.EXTRA_NOMBRE, mensaje.obtenerNombreDelNegocio());
                    intencion.putExtra(ActividadDeVistaPrevia.EXTRA_TELEFONO, mensaje.obtenerTelefono());
                    intencion.putExtra(ActividadDeVistaPrevia.EXTRA_DIRECCION, mensaje.obtenerDireccion());
                    intencion.putExtra(ActividadDeVistaPrevia.EXTRA_SERVICIOS, mensaje.obtenerServicios());
                    contexto.startActivity(intencion);
                });
            } else {
                fila.botonAbrirWeb.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public int getItemCount() {
        return mensajes.size();
    }

    static class FilaDeMensaje extends RecyclerView.ViewHolder {
        LinearLayout panelDelUsuario;
        TextView textoDelUsuario;
        LinearLayout panelDeIA;
        TextView textoDeIA;
        LinearLayout botonAbrirWeb;

        public FilaDeMensaje(@NonNull View vistaDeFila) {
            super(vistaDeFila);
            panelDelUsuario = vistaDeFila.findViewById(R.id.layoutUserMessage);
            textoDelUsuario = vistaDeFila.findViewById(R.id.tvUserMessage);
            panelDeIA = vistaDeFila.findViewById(R.id.layoutAiMessage);
            textoDeIA = vistaDeFila.findViewById(R.id.tvAiMessage);
            botonAbrirWeb = vistaDeFila.findViewById(R.id.layoutBtnOpenWebsite);
        }
    }
}
