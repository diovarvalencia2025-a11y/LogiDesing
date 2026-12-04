package com.logidesignai;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ActividadDeBienvenida extends AppCompatActivity {

    private VideoView vistaVideoDeBienvenida;
    private View cubiertaDelVideo;
    private boolean abriendoPantallaPrincipal = false;
    private final Handler programadorDeBienvenida = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle estadoGuardado) {
        super.onCreate(estadoGuardado);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.splashContainer), (v, espaciosDelSistema) -> {
            Insets margenesDeBarras = espaciosDelSistema.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(margenesDeBarras.left, margenesDeBarras.top, margenesDeBarras.right, margenesDeBarras.bottom);
            return espaciosDelSistema;
        });

        vistaVideoDeBienvenida = findViewById(R.id.videoViewSplash);
        cubiertaDelVideo = findViewById(R.id.videoCoverView);

        // Click en cualquier parte para navegar de inmediato
        View contenedor = findViewById(R.id.splashContainer);
        if (contenedor != null) contenedor.setOnClickListener(v -> abrirPantallaPrincipal());
        if (cubiertaDelVideo != null) cubiertaDelVideo.setOnClickListener(v -> abrirPantallaPrincipal());
        if (vistaVideoDeBienvenida != null) vistaVideoDeBienvenida.setOnClickListener(v -> abrirPantallaPrincipal());

        // Temporizador de seguridad de 3 segundos para garantizar transicion
        programadorDeBienvenida.postDelayed(this::abrirPantallaPrincipal, 3000);

        reproducirVideoDeBienvenida();
    }

    private void reproducirVideoDeBienvenida() {
        try {
            Uri uriDelVideo = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.splash_video);
            vistaVideoDeBienvenida.setVideoURI(uriDelVideo);

            // Mostrar video al primer fotograma
            vistaVideoDeBienvenida.setOnInfoListener((reproductor, codigoDelEvento, datoAdicional) -> {
                if (codigoDelEvento == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                    desvanecerCubierta();
                    return true;
                }
                return false;
            });

            // Respaldo si no llega el evento
            programadorDeBienvenida.postDelayed(this::desvanecerCubierta, 1200);

            // Al terminar pasar al chat
            vistaVideoDeBienvenida.setOnCompletionListener(reproductor -> abrirPantallaPrincipal());

            // Si falla pasar al chat
            vistaVideoDeBienvenida.setOnErrorListener((reproductor, codigoDelEvento, datoAdicional) -> {
                abrirPantallaPrincipal();
                return true;
            });

            vistaVideoDeBienvenida.setOnPreparedListener(reproductor -> {
                try {
                    reproductor.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
                    vistaVideoDeBienvenida.start();
                } catch (Exception errorIgnorado) {
                    vistaVideoDeBienvenida.start();
                }
            });

        } catch (Exception e) {
            abrirPantallaPrincipal();
        }
    }

    private void desvanecerCubierta() {
        if (cubiertaDelVideo != null && cubiertaDelVideo.getVisibility() == View.VISIBLE) {
            cubiertaDelVideo.animate()
                    .alpha(0f)
                    .setDuration(180)
                    .withEndAction(() -> cubiertaDelVideo.setVisibility(View.GONE))
                    .start();
        }
    }

    private synchronized void abrirPantallaPrincipal() {
        // El toque, el video y el temporizador pueden pedir la misma transici?n.
        if (abriendoPantallaPrincipal) return;
        abriendoPantallaPrincipal = true;

        programadorDeBienvenida.removeCallbacksAndMessages(null);

        Intent intencion = new Intent(ActividadDeBienvenida.this, ActividadPrincipal.class);
        startActivity(intencion);
        // Transicion suave al chat
        overridePendingTransition(android.R.anim.fade_in, 0);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        programadorDeBienvenida.removeCallbacksAndMessages(null);
    }
}
