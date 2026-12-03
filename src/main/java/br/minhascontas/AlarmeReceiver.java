package br.minhascontas;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Recebe o alarme diário (9h) e o aviso de celular ligado. */
public class AlarmeReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) {
            Notificador.agendar(c);
        } else {
            Notificador.verificar(c, false);
        }
    }
}
