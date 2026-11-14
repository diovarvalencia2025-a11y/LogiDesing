package com.diovar.logidesignai;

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

public class GeminiService {

    private static final String API_KEY = BuildConfig.GEMINI_API_KEY;
    private static final String ENDPOINT_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + API_KEY;
    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final Handler mainHandler;

    public interface GeminiCallback {
        void onSuccess(String responseText);
        void onError(String errorMessage);
    }

    public GeminiService() {
        this.httpClient = new OkHttpClient();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void enviarMensaje(List<ChatMessage> historial, String nuevoMensaje, GeminiCallback callback) {
        enviarMensaje(historial, nuevoMensaje, null, null, callback);
    }

    public void enviarMensaje(List<ChatMessage> historial, String nuevoMensaje, String imageBase64, String mimeType, GeminiCallback callback) {
        try {
            JSONObject rootJson = new JSONObject();

            // Configuracion del prompt base para el modelo
            JSONObject systemInstruction = new JSONObject();
            JSONArray sysParts = new JSONArray();
            JSONObject sysText = new JSONObject();
            String systemPrompt = "Eres el asistente de LogiDesign AI para webs de negocios locales. " +
                    "Pide un solo dato por mensaje en este orden: nicho, nombre del negocio, telefono, direccion y servicios. " +
                    "Al tener los 5 datos, muestra un resumen y agrega: [LOGIDESIGN_WEB_READY:nicho|nombre|telefono|direccion|servicios]";
            sysText.put("text", systemPrompt);
            sysParts.put(sysText);
            systemInstruction.put("parts", sysParts);
            rootJson.put("systemInstruction", systemInstruction);

            // Historial de la conversacion
            JSONArray contentsArray = new JSONArray();

            for (ChatMessage msg : historial) {
                JSONObject msgObj = new JSONObject();
                msgObj.put("role", msg.getType() == ChatMessage.TYPE_USER ? "user" : "model");
                JSONArray parts = new JSONArray();
                JSONObject partText = new JSONObject();
                partText.put("text", msg.getText());
                parts.put(partText);
                msgObj.put("parts", parts);
                contentsArray.put(msgObj);
            }

            // Mensaje actual del usuario
            JSONObject currentMsgObj = new JSONObject();
            currentMsgObj.put("role", "user");
            JSONArray curParts = new JSONArray();

            // Adjuntar imagen si existe
            if (imageBase64 != null && !imageBase64.isEmpty()) {
                JSONObject inlineData = new JSONObject();
                inlineData.put("mimeType", mimeType != null ? mimeType : "image/jpeg");
                inlineData.put("data", imageBase64);
                JSONObject partImg = new JSONObject();
                partImg.put("inlineData", inlineData);
                curParts.put(partImg);
            }

            JSONObject curPartText = new JSONObject();
            curPartText.put("text", nuevoMensaje);
            curParts.put(curPartText);
            currentMsgObj.put("parts", curParts);
            contentsArray.put(currentMsgObj);

            rootJson.put("contents", contentsArray);

            RequestBody body = RequestBody.create(rootJson.toString(), JSON_MEDIA_TYPE);
            Request request = new Request.Builder()
                    .url(ENDPOINT_URL)
                    .post(body)
                    .build();

            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    mainHandler.post(() -> callback.onError("Error de conexion: " + e.getMessage()));
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        mainHandler.post(() -> callback.onError("Respuesta del servidor: " + response.code()));
                        return;
                    }

                    try {
                        String responseBody = response.body().string();
                        JSONObject resJson = new JSONObject(responseBody);
                        JSONArray candidates = resJson.optJSONArray("candidates");
                        if (candidates != null && candidates.length() > 0) {
                            JSONObject candidate = candidates.getJSONObject(0);
                            JSONObject content = candidate.getJSONObject("content");
                            JSONArray parts = content.getJSONArray("parts");
                            StringBuilder sb = new StringBuilder();
                            for (int i = 0; i < parts.length(); i++) {
                                JSONObject p = parts.getJSONObject(i);
                                if (p.has("text")) {
                                    sb.append(p.getString("text"));
                                }
                            }
                            String respuestaTexto = sb.toString().trim();
                            mainHandler.post(() -> callback.onSuccess(respuestaTexto));
                        } else {
                            mainHandler.post(() -> callback.onError("No se pudo obtener la respuesta de la IA."));
                        }
                    } catch (Exception ex) {
                        mainHandler.post(() -> callback.onError("Error al procesar respuesta: " + ex.getMessage()));
                    }
                }
            });

        } catch (Exception e) {
            mainHandler.post(() -> callback.onError("Error al preparar la solicitud: " + e.getMessage()));
        }
    }
}
