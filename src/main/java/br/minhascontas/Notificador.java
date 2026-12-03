package br.minhascontas;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class Notificador {
    static final String PREFS = "contas";
    static final String CANAL = "lembretes";
    static final int DIAS_ANTES = 3;

    static void criarCanal(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel ch = new NotificationChannel(CANAL, "Lembretes de contas", NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("Avisa quando uma conta está para vencer ou atrasada");
        nm.createNotificationChannel(ch);
    }

    /** Agenda a verificação todo dia às 9h. */
    static void agendar(Context c) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        PendingIntent pi = PendingIntent.getBroadcast(c, 0, new Intent(c, AlarmeReceiver.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 9);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_MONTH, 1);
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pi);
    }

    /** Olha as contas salvas e mostra uma notificação com as que precisam de atenção. */
    static void verificar(Context c, boolean teste) {
        criarCanal(c);
        String json = c.getSharedPreferences(PREFS, 0).getString("dados", "");
        NumberFormat brl = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        List<String> linhas = new ArrayList<>();
        int urgentes = 0;
        LocalDate hoje = LocalDate.now();
        try {
            JSONArray contas = new JSONObject(json).getJSONArray("bills");
            for (int i = 0; i < contas.length(); i++) {
                JSONObject b = contas.getJSONObject(i);
                LocalDate venc;
                if ("u".equals(b.optString("tipo"))) {
                    String d = b.optString("data", "");
                    if (d.isEmpty()) continue;
                    venc = LocalDate.parse(d);
                } else {
                    YearMonth ym = YearMonth.from(hoje);
                    venc = ym.atDay(Math.min(b.optInt("dia", 1), ym.lengthOfMonth()));
                }
                String chave = String.format(Locale.US, "%d-%02d", venc.getYear(), venc.getMonthValue());
                JSONObject pagos = b.optJSONObject("pagos");
                if (pagos != null && pagos.has(chave)) continue;

                long dias = ChronoUnit.DAYS.between(hoje, venc);
                String quando;
                if (dias < 0) quando = "ATRASADA";
                else if (dias == 0) quando = "vence HOJE";
                else if (dias == 1) quando = "vence amanhã";
                else if (dias <= DIAS_ANTES) quando = "vence em " + dias + " dias";
                else continue;
                if (dias <= 0) urgentes++;
                linhas.add(b.optString("nome") + " (" + brl.format(b.optDouble("valor", 0)) + ") — " + quando);
            }
        } catch (Exception e) {
            // sem contas salvas ainda
        }

        String titulo;
        if (linhas.isEmpty()) {
            if (!teste) return;
            titulo = "Tudo em dia ✓";
            linhas.add("Nenhuma conta vencendo nos próximos " + DIAS_ANTES + " dias.");
        } else if (urgentes > 0) {
            titulo = urgentes == 1 ? "1 conta precisa ser paga hoje!" : urgentes + " contas precisam ser pagas hoje!";
        } else {
            titulo = linhas.size() == 1 ? "1 conta vence em breve" : linhas.size() + " contas vencem em breve";
        }

        PendingIntent abrir = PendingIntent.getActivity(c, 1, new Intent(c, MainActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n = new Notification.Builder(c, CANAL)
                .setSmallIcon(R.drawable.ic_notif)
                .setContentTitle(titulo)
                .setContentText(linhas.get(0))
                .setStyle(new Notification.BigTextStyle().bigText(String.join("\n", linhas)))
                .setContentIntent(abrir)
                .setAutoCancel(true)
                .build();
        c.getSystemService(NotificationManager.class).notify(1, n);
    }
}
