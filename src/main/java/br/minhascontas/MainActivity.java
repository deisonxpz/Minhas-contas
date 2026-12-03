package br.minhascontas;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.addJavascriptInterface(new Ponte(this), "Android");
        web.setWebViewClient(new WebViewClient());
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");

        Notificador.criarCanal(this);
        Notificador.agendar(this);
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.voltar ? window.voltar() : false", v -> {
            if (!"true".equals(v)) finish();
        });
    }

    /** Ponte entre a tela (JavaScript) e o Android. */
    static class Ponte {
        private final Context c;
        Ponte(Context c) { this.c = c.getApplicationContext(); }

        @JavascriptInterface
        public void salvar(String json) {
            c.getSharedPreferences(Notificador.PREFS, 0).edit().putString("dados", json).apply();
        }

        @JavascriptInterface
        public String carregar() {
            return c.getSharedPreferences(Notificador.PREFS, 0).getString("dados", "");
        }

        @JavascriptInterface
        public void testar() {
            Notificador.verificar(c, true);
        }
    }
}
