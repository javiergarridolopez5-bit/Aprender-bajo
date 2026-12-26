package com.aprendebajo.app;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.WindowManager;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Collections;

/** Muestra la app web incluida en assets/www y le da acceso al micrófono. */
public class MainActivity extends Activity {
    // Dirección https reservada para contenido local: el micrófono exige un origen seguro
    private static final String HOST = "appassets.androidplatform.net";
    private static final int PIDE_MICRO = 1, PIDE_ARCHIVO = 2;

    private WebView web;
    private PermissionRequest micro;
    private ValueCallback<Uri[]> archivo;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        web.setWebViewClient(new Paginas());
        web.setWebChromeClient(new Permisos());
        web.loadUrl("https://" + HOST + "/index.html");
    }

    private class Paginas extends WebViewClient {
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
            Uri u = r.getUrl();
            if (!HOST.equals(u.getHost())) return null;
            String ruta = u.getPath() == null || u.getPath().equals("/") ? "/index.html" : u.getPath();
            String tipo = ruta.endsWith(".html") ? "text/html" : ruta.endsWith(".js") ? "text/javascript" : "application/octet-stream";
            try {
                return new WebResourceResponse(tipo, "utf-8", getAssets().open("www" + ruta));
            } catch (IOException e) {
                return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found",
                        Collections.<String, String>emptyMap(), new ByteArrayInputStream(new byte[0]));
            }
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
            if (HOST.equals(r.getUrl().getHost())) return false;
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl()));
            } catch (ActivityNotFoundException ignored) {
            }
            return true;
        }
    }

    private class Permisos extends WebChromeClient {
        @Override
        public void onPermissionRequest(PermissionRequest p) {
            boolean audio = false;
            for (String q : p.getResources()) audio |= PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(q);
            if (!audio || !HOST.equals(p.getOrigin().getHost())) {
                p.deny();
            } else if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                conceder(p);
            } else {
                micro = p;
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, PIDE_MICRO);
            }
        }

        @Override
        public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> respuesta, FileChooserParams datos) {
            if (archivo != null) archivo.onReceiveValue(null);
            archivo = respuesta;
            if (datos.isCaptureEnabled() && abrir(new Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION))) return true;
            Intent elegir = new Intent(Intent.ACTION_GET_CONTENT)
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("*/*")
                    .putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"audio/*", "video/*"});
            if (abrir(elegir)) return true;
            archivo = null;
            return false;
        }
    }

    private void conceder(PermissionRequest p) {
        p.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
    }

    private boolean abrir(Intent i) {
        try {
            startActivityForResult(i, PIDE_ARCHIVO);
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            return false;
        }
    }

    @Override
    public void onRequestPermissionsResult(int codigo, String[] permisos, int[] dados) {
        super.onRequestPermissionsResult(codigo, permisos, dados);
        if (codigo != PIDE_MICRO || micro == null) return;
        if (dados.length > 0 && dados[0] == PackageManager.PERMISSION_GRANTED) conceder(micro);
        else micro.deny();
        micro = null;
    }

    @Override
    protected void onActivityResult(int codigo, int resultado, Intent datos) {
        super.onActivityResult(codigo, resultado, datos);
        if (codigo != PIDE_ARCHIVO || archivo == null) return;
        Uri u = resultado == RESULT_OK && datos != null ? datos.getData() : null;
        archivo.onReceiveValue(u == null ? null : new Uri[]{u});
        archivo = null;
    }

    /** Atrás cierra primero la lección abierta y luego su grupo. */
    @Override
    public void onBackPressed() {
        web.evaluateJavascript("(function(){try{return goBack()?1:0}catch(e){return 0}})()", r -> {
            if (!"1".equals(r)) finish();
        });
    }

    /** En segundo plano se apagan el micrófono y el sonido. */
    @Override
    protected void onPause() {
        web.evaluateJavascript("try{refOff();stop();stopMic();if(P&&P.run)setMode(P.mode)}catch(e){}", null);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
