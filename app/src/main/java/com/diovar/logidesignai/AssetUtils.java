package com.diovar.logidesignai;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class AssetUtils {

    public static String leerAsset(Context context, String filePath) {
        try (InputStream is = context.getAssets().open(filePath);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int readBytes;
            while ((readBytes = is.read(buffer)) != -1) {
                baos.write(buffer, 0, readBytes);
            }
            return baos.toString(StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
}
