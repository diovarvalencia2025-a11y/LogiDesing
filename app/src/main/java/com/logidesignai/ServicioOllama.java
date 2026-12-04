package com.logidesignai;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ServicioOllama {

    public static final String SERVIDOR_PREDETERMINADO = "10.0.2.2:11434";
    private static final String NOMBRE_DE_PREFERENCIAS = "LogiDesignPrefs";
    private static final String CLAVE_DEL_SERVIDOR_OLLAMA = "ollama_host";
    private static final String NOMBRE_DEL_MODELO = "qwen2.5-coder:7b";
    private static final MediaType TIPO_DE_CONTENIDO_JSON = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient clienteHttp;
    private final Handler programadorPrincipal;

    public interface RespuestaDeOllama {
        void alRecibirRespuesta(String textoDeRespuesta);
        void alRecibirError(String mensajeDeError);
    }

    public ServicioOllama() {
        this.clienteHttp = new OkHttpClient.Builder()
                .connectTimeout(4, TimeUnit.SECONDS)
                .readTimeout(45, TimeUnit.SECONDS)
                .build();
        this.programadorPrincipal = new Handler(Looper.getMainLooper());
    }

    public static String obtenerServidorDeOllama(Context contexto) {
        if (contexto == null) return SERVIDOR_PREDETERMINADO;
        SharedPreferences preferencias = contexto.getSharedPreferences(NOMBRE_DE_PREFERENCIAS, Context.MODE_PRIVATE);
        return preferencias.getString(CLAVE_DEL_SERVIDOR_OLLAMA, SERVIDOR_PREDETERMINADO);
    }

    public static void guardarServidorDeOllama(Context contexto, String servidor) {
        if (contexto == null) return;
        String servidorSinEspacios = servidor != null ? servidor.trim() : "";
        if (servidorSinEspacios.startsWith("http://")) servidorSinEspacios = servidorSinEspacios.substring(7);
        if (servidorSinEspacios.startsWith("https://")) servidorSinEspacios = servidorSinEspacios.substring(8);
        if (servidorSinEspacios.endsWith("/")) servidorSinEspacios = servidorSinEspacios.substring(0, servidorSinEspacios.length() - 1);
        if (servidorSinEspacios.isEmpty()) servidorSinEspacios = SERVIDOR_PREDETERMINADO;

        SharedPreferences preferencias = contexto.getSharedPreferences(NOMBRE_DE_PREFERENCIAS, Context.MODE_PRIVATE);
        preferencias.edit().putString(CLAVE_DEL_SERVIDOR_OLLAMA, servidorSinEspacios).apply();
    }

    public static String obtenerUrlDelChat(Context contexto) {
        return "http://" + obtenerServidorDeOllama(contexto) + "/api/chat";
    }

    public void probarConexion(Context contexto, String servidorDePrueba, RespuestaDeOllama receptor) {
        String servidor = servidorDePrueba != null && !servidorDePrueba.trim().isEmpty() ? servidorDePrueba.trim() : obtenerServidorDeOllama(contexto);
        if (servidor.startsWith("http://")) servidor = servidor.substring(7);
        if (servidor.startsWith("https://")) servidor = servidor.substring(8);
        if (servidor.endsWith("/")) servidor = servidor.substring(0, servidor.length() - 1);

        String urlDePrueba = "http://" + servidor + "/api/tags";
        Request solicitud = new Request.Builder()
                .url(urlDePrueba)
                .get()
                .build();

        clienteHttp.newCall(solicitud).enqueue(new Callback() {
            @Override
            public void onFailure(Call llamada, IOException e) {
                programadorPrincipal.post(() -> receptor.alRecibirError("No se pudo conectar con Ollama: " + e.getMessage()));
            }

            @Override
            public void onResponse(Call llamada, Response respuesta) throws IOException {
                boolean conexionCorrecta = respuesta.isSuccessful();
                int codigo = respuesta.code();
                respuesta.close();
                programadorPrincipal.post(() -> {
                    if (conexionCorrecta) {
                        receptor.alRecibirRespuesta("Conexion exitosa con Ollama");
                    } else {
                        receptor.alRecibirError("El servidor respondio con codigo: " + codigo);
                    }
                });
            }
        });
    }

    public void enviarMensaje(List<MensajeDeChat> historial, String nuevoMensaje, RespuestaDeOllama receptor) {
        enviarMensaje(null, historial, nuevoMensaje, receptor);
    }

    public void enviarMensaje(Context contexto, List<MensajeDeChat> historial, String nuevoMensaje, RespuestaDeOllama receptor) {
        try {
            JSONObject solicitudJson = new JSONObject();
            solicitudJson.put("model", NOMBRE_DEL_MODELO);
            solicitudJson.put("stream", false);

            JSONArray mensajes = new JSONArray();

            // Mensaje del sistema con instrucciones tecnicas basicas
            JSONObject mensajeDeSistemaJson = new JSONObject();
            mensajeDeSistemaJson.put("role", "system");
            String mensajeDelSistema = "Eres el asistente de LogiDesign AI para webs de negocios locales. " +
                    "Pide un solo dato por mensaje en este orden: nicho, nombre del negocio, telefono, direccion y servicios. " +
                    RespuestasDelChat.INSTRUCCIONES + OmisionesWeb.INSTRUCCIONES +
                    "Al tener los 5 datos, muestra un resumen y agrega: [LOGIDESIGN_WEB_READY:nicho|nombre|telefono|direccion|servicios]";
            mensajeDeSistemaJson.put("content", mensajeDelSistema);
            mensajes.put(mensajeDeSistemaJson);

            // Historial previo
            for (MensajeDeChat mensajeDelHistorial : historial) {
                JSONObject mensajeJson = new JSONObject();
                mensajeJson.put("role", mensajeDelHistorial.obtenerTipo() == MensajeDeChat.TIPO_USUARIO ? "user" : "assistant");
                mensajeJson.put("content", mensajeDelHistorial.obtenerTexto());
                mensajes.put(mensajeJson);
            }

            // Nuevo mensaje
            JSONObject nuevoMensajeJson = new JSONObject();
            nuevoMensajeJson.put("role", "user");
            nuevoMensajeJson.put("content", nuevoMensaje);
            mensajes.put(nuevoMensajeJson);

            solicitudJson.put("messages", mensajes);

            RequestBody cuerpo = RequestBody.create(solicitudJson.toString(), TIPO_DE_CONTENIDO_JSON);
            String urlDeDestino = obtenerUrlDelChat(contexto);
            Request solicitud = new Request.Builder()
                    .url(urlDeDestino)
                    .post(cuerpo)
                    .build();

            clienteHttp.newCall(solicitud).enqueue(new Callback() {
                @Override
                public void onFailure(Call llamada, IOException e) {
                    programadorPrincipal.post(() -> receptor.alRecibirError("Error conectando con Ollama en tu PC: " + e.getMessage()));
                }

                @Override
                public void onResponse(Call llamada, Response respuesta) throws IOException {
                    if (!respuesta.isSuccessful()) {
                        programadorPrincipal.post(() -> receptor.alRecibirError("Ollama respondio codigo: " + respuesta.code()));
                        return;
                    }

                    try {
                        String cuerpoDeRespuesta = respuesta.body().string();
                        JSONObject respuestaJson = new JSONObject(cuerpoDeRespuesta);
                        JSONObject mensajeDeRespuesta = respuestaJson.getJSONObject("message");
                        String contenido = mensajeDeRespuesta.getString("content").trim();
                        programadorPrincipal.post(() -> receptor.alRecibirRespuesta(contenido));
                    } catch (Exception ex) {
                        programadorPrincipal.post(() -> receptor.alRecibirError("Error procesando respuesta de Ollama: " + ex.getMessage()));
                    }
                }
            });

        } catch (Exception e) {
            programadorPrincipal.post(() -> receptor.alRecibirError("Error al armar la peticion: " + e.getMessage()));
        }
    }
}
