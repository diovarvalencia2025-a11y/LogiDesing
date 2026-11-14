package com.diovar.logidesignai;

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

public class OllamaService {

    public static final String DEFAULT_HOST = "10.0.2.2:11434";
    private static final String PREFS_NAME = "LogiDesignPrefs";
    private static final String PREF_OLLAMA_HOST = "ollama_host";
    private static final String MODEL_NAME = "qwen2.5-coder:7b";
    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final Handler mainHandler;

    public interface OllamaCallback {
        void onSuccess(String responseText);
        void onError(String errorMessage);
    }

    public OllamaService() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(4, TimeUnit.SECONDS)
                .readTimeout(45, TimeUnit.SECONDS)
                .build();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public static String getOllamaHost(Context context) {
        if (context == null) return DEFAULT_HOST;
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return sp.getString(PREF_OLLAMA_HOST, DEFAULT_HOST);
    }

    public static void setOllamaHost(Context context, String host) {
        if (context == null) return;
        String cleanHost = host != null ? host.trim() : "";
        if (cleanHost.startsWith("http://")) cleanHost = cleanHost.substring(7);
        if (cleanHost.startsWith("https://")) cleanHost = cleanHost.substring(8);
        if (cleanHost.endsWith("/")) cleanHost = cleanHost.substring(0, cleanHost.length() - 1);
        if (cleanHost.isEmpty()) cleanHost = DEFAULT_HOST;

        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        sp.edit().putString(PREF_OLLAMA_HOST, cleanHost).apply();
    }

    public static String getChatUrl(Context context) {
        return "http://" + getOllamaHost(context) + "/api/chat";
    }

    public void probarConexion(Context context, String testHost, OllamaCallback callback) {
        String host = testHost != null && !testHost.trim().isEmpty() ? testHost.trim() : getOllamaHost(context);
        if (host.startsWith("http://")) host = host.substring(7);
        if (host.startsWith("https://")) host = host.substring(8);
        if (host.endsWith("/")) host = host.substring(0, host.length() - 1);

        String testUrl = "http://" + host + "/api/tags";
        Request request = new Request.Builder()
                .url(testUrl)
                .get()
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                mainHandler.post(() -> callback.onError("No se pudo conectar con Ollama: " + e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                boolean ok = response.isSuccessful();
                int code = response.code();
                response.close();
                mainHandler.post(() -> {
                    if (ok) {
                        callback.onSuccess("Conexion exitosa con Ollama");
                    } else {
                        callback.onError("El servidor respondio con codigo: " + code);
                    }
                });
            }
        });
    }

    public void enviarMensaje(List<ChatMessage> historial, String nuevoMensaje, OllamaCallback callback) {
        enviarMensaje(null, historial, nuevoMensaje, callback);
    }

    public void enviarMensaje(Context context, List<ChatMessage> historial, String nuevoMensaje, OllamaCallback callback) {
        try {
            JSONObject rootJson = new JSONObject();
            rootJson.put("model", MODEL_NAME);
            rootJson.put("stream", false);

            JSONArray messagesArray = new JSONArray();

            // Mensaje del sistema con instrucciones tecnicas basicas
            JSONObject sysObj = new JSONObject();
            sysObj.put("role", "system");
            String systemPrompt = "Eres el asistente de LogiDesign AI para webs de negocios locales. " +
                    "Pide un solo dato por mensaje en este orden: nicho, nombre del negocio, telefono, direccion y servicios. " +
                    "Al tener los 5 datos, muestra un resumen y agrega: [LOGIDESIGN_WEB_READY:nicho|nombre|telefono|direccion|servicios]";
            sysObj.put("content", systemPrompt);
            messagesArray.put(sysObj);

            // Historial previo
            for (ChatMessage msg : historial) {
                JSONObject msgObj = new JSONObject();
                msgObj.put("role", msg.getType() == ChatMessage.TYPE_USER ? "user" : "assistant");
                msgObj.put("content", msg.getText());
                messagesArray.put(msgObj);
            }

            // Nuevo mensaje
            JSONObject newMsgObj = new JSONObject();
            newMsgObj.put("role", "user");
            newMsgObj.put("content", nuevoMensaje);
            messagesArray.put(newMsgObj);

            rootJson.put("messages", messagesArray);

            RequestBody body = RequestBody.create(rootJson.toString(), JSON_MEDIA_TYPE);
            String targetUrl = getChatUrl(context);
            Request request = new Request.Builder()
                    .url(targetUrl)
                    .post(body)
                    .build();

            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    mainHandler.post(() -> callback.onError("Error conectando con Ollama en tu PC: " + e.getMessage()));
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        mainHandler.post(() -> callback.onError("Ollama respondio codigo: " + response.code()));
                        return;
                    }

                    try {
                        String bodyStr = response.body().string();
                        JSONObject resJson = new JSONObject(bodyStr);
                        JSONObject messageObj = resJson.getJSONObject("message");
                        String contenido = messageObj.getString("content").trim();
                        mainHandler.post(() -> callback.onSuccess(contenido));
                    } catch (Exception ex) {
                        mainHandler.post(() -> callback.onError("Error procesando respuesta de Ollama: " + ex.getMessage()));
                    }
                }
            });

        } catch (Exception e) {
            mainHandler.post(() -> callback.onError("Error al armar la peticion: " + e.getMessage()));
        }
    }
}
