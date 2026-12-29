package com.apkaja.apkopener;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.widget.Toast;

/** Menerima hasil pemasangan dari PackageInstaller (sesi commit). */
public class InstallResultReceiver extends BroadcastReceiver {

    public static final String ACTION_RESULT = "com.apkaja.apkopener.INSTALL_RESULT";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
        String msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            try {
                Intent confirm = intent.getParcelableExtra(Intent.EXTRA_INTENT);
                if (confirm != null) {
                    if (!(context instanceof android.app.Activity)) confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(confirm);
                }
            } catch (Exception e) {
                Toast.makeText(context.getApplicationContext(), "Tidak bisa membuka konfirmasi pemasangan.", Toast.LENGTH_LONG).show();
            }
        } else if (status == PackageInstaller.STATUS_SUCCESS) {
            Toast.makeText(context.getApplicationContext(), "APK berhasil diinstal.", Toast.LENGTH_LONG).show();
        } else {
            String s = "Pemasangan gagal/dibatalkan";
            if (status == PackageInstaller.STATUS_FAILURE_ABORTED) s = "Pemasangan dibatalkan";
            else if (status == PackageInstaller.STATUS_FAILURE_BLOCKED) s = "Pemasangan diblokir perangkat";
            else if (status == PackageInstaller.STATUS_FAILURE_CONFLICT) s = "Konflik dengan aplikasi yang sudah terpasang (paket sama, tanda tangan berbeda)";
            else if (status == PackageInstaller.STATUS_FAILURE_INCOMPATIBLE) s = "Tidak kompatibel dengan perangkat ini";
            else if (status == PackageInstaller.STATUS_FAILURE_INVALID) s = "File APK tidak valid";
            else if (status == PackageInstaller.STATUS_FAILURE_STORAGE) s = "Penyimpanan tidak cukup";
            if (msg != null && msg.length() > 0 && msg.length() < 160) s = s + ": " + msg;
            Toast.makeText(context.getApplicationContext(), s, Toast.LENGTH_LONG).show();
        }
    }
}