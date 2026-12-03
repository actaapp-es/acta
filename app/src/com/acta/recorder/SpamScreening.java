package com.acta.recorder;

import android.content.Intent;
import android.telecom.Call;
import android.telecom.CallScreeningService;

/**
 * Bloquea las llamadas de spam ANTES de que suene el teléfono. Funciona dentro de Acta
 * (al ser el marcador predeterminado): no se desvía a ninguna otra aplicación.
 */
public class SpamScreening extends CallScreeningService {

    @Override
    public void onScreenCall(Call.Details d) {
        CallResponse.Builder b = new CallResponse.Builder();
        try {
            if (d.getCallDirection() == Call.Details.DIRECTION_INCOMING && d.getHandle() != null) {
                String num = d.getHandle().getSchemeSpecificPart();
                if (Util.isSpam(this, num)) {
                    b.setDisallowCall(true).setRejectCall(true).setSkipNotification(true).setSkipCallLog(true);
                    try {
                        Db.get(this).insertSpam(num, Util.contactName(this, num), System.currentTimeMillis());
                        sendBroadcast(new Intent(Util.ACTION_UPDATED).setPackage(getPackageName()));
                    } catch (Throwable ignored) { }
                }
            }
        } catch (Throwable ignored) { }
        respondToCall(d, b.build());
    }
}
