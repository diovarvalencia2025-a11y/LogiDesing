package com.logidesignai;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ServicioGemini {

    private static final String CLAVE_DE_API = BuildConfig.GEMINI_API_KEY;
    private static final String URL_DE_GEMINI = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=" + CLAVE_DE_API;
    private static final MediaType TIPO_DE_CONTENIDO_JSON = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient clienteHttp;
    private final Handler programadorPrincipal;

    public interface RespuestaDeGemini {
        void alRecibirRespuesta(String textoDeRespuesta);
        void alRecibirError(String mensajeDeError);
    }

    public ServicioGemini() {
        this.clienteHttp = new OkHttpClient();
        this.programadorPrincipal = new Handler(Looper.getMainLooper());
    }

    public void enviarMensaje(List<MensajeDeChat> historial, String nuevoMensaje, RespuestaDeGemini receptor) {
        enviarMensaje(historial, nuevoMensaje, null, null, receptor);
    }

    public void enviarMensaje(List<MensajeDeChat> historial, String nuevoMensaje, String imagenEnBase64, String tipoMime, RespuestaDeGemini receptor) {
        try {
            JSONObject solicitudJson = new JSONObject();

            // Configuracion del prompt base para el modelo
            JSONObject instruccionDelSistema = new JSONObject();
            JSONArray partesDelSistema = new JSONArray();
            JSONObject textoDelSistema = new JSONObject();
            String mensajeDelSistema = "Eres el asistente de LogiDesign AI para webs de negocios locales. " +
                    "Pide un solo dato por mensaje en este orden: nicho, nombre del negocio, telefono, direccion y servicios. " +
                    RespuestasDelChat.INSTRUCCIONES + OmisionesWeb.INSTRUCCIONES +
                    "Al tener los 5 datos, muestra un resumen y agrega: [LOGIDESIGN_WEB_READY:nicho|nombre|telefono|direccion|servicios]";
            textoDelSistema.put("text", mensajeDelSistema);
            partesDelSistema.put(textoDelSistema);
            instruccionDelSistema.put("parts", partesDelSistema);
            solicitudJson.put("systemInstruction", instruccionDelSistema);

            // Historial de la conversacion
            JSONArray contenidos = new JSONArray();

            for (MensajeDeChat mensajeDelHistorial : historial) {
                JSONObject mensajeJson = new JSONObject();
                mensajeJson.put("role", mensajeDelHistorial.obtenerTipo() == MensajeDeChat.TIPO_USUARIO ? "user" : "model");
                JSONArray partes = new JSONArray();
                JSONObject parteDeTexto = new JSONObject();
                parteDeTexto.put("text", mensajeDelHistorial.obtenerTexto());
                partes.put(parteDeTexto);
                mensajeJson.put("parts", partes);
                contenidos.put(mensajeJson);
            }

            // Mensaje actual del usuario
            JSONObject mensajeActualJson = new JSONObject();
            mensajeActualJson.put("role", "user");
            JSONArray partesDelMensajeActual = new JSONArray();

            // Adjuntar imagen si existe
            if (imagenEnBase64 != null && !imagenEnBase64.isEmpty()) {
                JSONObject datosEnLinea = new JSONObject();
                datosEnLinea.put("mimeType", tipoMime != null ? tipoMime : "image/jpeg");
                datosEnLinea.put("data", imagenEnBase64);
                JSONObject parteDeImagen = new JSONObject();
                parteDeImagen.put("inlineData", datosEnLinea);
                partesDelMensajeActual.put(parteDeImagen);
            }

            JSONObject textoDelMensajeActual = new JSONObject();
            textoDelMensajeActual.put("text", nuevoMensaje);
            partesDelMensajeActual.put(textoDelMensajeActual);
            mensajeActualJson.put("parts", partesDelMensajeActual);
            contenidos.put(mensajeActualJson);

            solicitudJson.put("contents", contenidos);

            RequestBody cuerpo = RequestBody.create(solicitudJson.toString(), TIPO_DE_CONTENIDO_JSON);
            Request solicitud = new Request.Builder()
                    .url(URL_DE_GEMINI)
                    .post(cuerpo)
                    .build();

            clienteHttp.newCall(solicitud).enqueue(new Callback() {
                @Override
                public void onFailure(Call llamada, IOException e) {
                    programadorPrincipal.post(() -> receptor.alRecibirError("Error de conexion: " + e.getMessage()));
                }

                @Override
                public void onResponse(Call llamada, Response respuesta) throws IOException {
                    if (!respuesta.isSuccessful()) {
                        programadorPrincipal.post(() -> receptor.alRecibirError("Respuesta del servidor: " + respuesta.code()));
                        return;
                    }

                    try {
                        String cuerpoDeRespuesta = respuesta.body().string();
                        JSONObject respuestaJson = new JSONObject(cuerpoDeRespuesta);
                        JSONArray candidatos = respuestaJson.optJSONArray("candidates");
                        if (candidatos != null && candidatos.length() > 0) {
                            JSONObject candidato = candidatos.getJSONObject(0);
                            JSONObject contenido = candidato.getJSONObject("content");
                            JSONArray partes = contenido.getJSONArray("parts");
                            StringBuilder textoAcumulado = new StringBuilder();
                            for (int i = 0; i < partes.length(); i++) {
                                JSONObject parte = partes.getJSONObject(i);
                                if (parte.has("text")) {
                                    textoAcumulado.append(parte.getString("text"));
                                }
                            }
                            String respuestaTexto = textoAcumulado.toString().trim();
                            programadorPrincipal.post(() -> receptor.alRecibirRespuesta(respuestaTexto));
                        } else {
                            programadorPrincipal.post(() -> receptor.alRecibirError("No se pudo obtener la respuesta de la IA."));
                        }
                    } catch (Exception ex) {
                        programadorPrincipal.post(() -> receptor.alRecibirError("Error al procesar respuesta: " + ex.getMessage()));
                    }
                }
            });

        } catch (Exception e) {
            programadorPrincipal.post(() -> receptor.alRecibirError("Error al preparar la solicitud: " + e.getMessage()));
        }
    }
}
