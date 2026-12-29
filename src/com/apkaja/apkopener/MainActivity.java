package com.apkaja.apkopener;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.util.Locale;

/**
 * Pembuka File APK - APK Aja (com.apkaja.apkopener)
 * Memilih file .apk dari penyimpanan, menampilkan detail (nama, paket, versi, minSdk, targetSdk,
 * ukuran, izin, sidik jari sertifikat SHA-256), lalu menawarkan instalasi lewat PackageInstaller.
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF0A1A14;
    private static final int CARD = 0xFF13291F;
    private static final int ACCENT = 0xFF3DD68C;
    private static final int GOLD = 0xFFE9C46A;
    private static final int TEXT = 0xFFF1F8F4;
    private static final int MUTED = 0xFF93B3A3;
    private static final int DARK = 0xFF06271A;

    private static final int REQ_OPEN = 1001;

    private File tempFile;
    private String tempPath = null;
    private TextView tvName, tvBig, tvDetail, tvStatus;
    private ImageView iconView;
    private TextView btnInstall, btnPick;

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable round(int fill, int stroke, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(r));
        if (stroke != 0) g.setStroke(dp(1.2f), stroke);
        return g;
    }

    private TextView label(String s, int color, float size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        tempFile = new File(getCacheDir(), "dipilih.apk");

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(24));
        sv.addView(root);

        root.addView(label("Pembuka File APK", GOLD, 23, true));
        root.addView(label("Lihat isi APK: paket, versi, izin, tanda tangan \u2022 lalu instal", MUTED, 12, false));

        // Pilih file
        LinearLayout c0 = new LinearLayout(this);
        c0.setOrientation(LinearLayout.VERTICAL);
        c0.setBackground(round(CARD, 0, 22));
        c0.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams c0lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        c0lp.topMargin = dp(18);
        root.addView(c0, c0lp);
        btnPick = label("Pilih File APK", DARK, 17, true);
        btnPick.setGravity(Gravity.CENTER);
        btnPick.setBackground(round(ACCENT, 0, 14));
        c0.addView(btnPick, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)));
        btnPick.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pilih(); }
        });
        TextView tip = label("APK bisa berasal dari folder Unduhan, kartu SD, Google Drive, atau aplikasi lain yang punya file .apk.", MUTED, 12, false);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(8);
        c0.addView(tip, tlp);

        // Kartu info
        LinearLayout c1 = new LinearLayout(this);
        c1.setOrientation(LinearLayout.VERTICAL);
        c1.setBackground(round(CARD, 0, 22));
        c1.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams c1lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        c1lp.topMargin = dp(14);
        root.addView(c1, c1lp);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        c1.addView(head);
        iconView = new ImageView(this);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(56), dp(56));
        head.addView(iconView, ilp);
        LinearLayout colHead = new LinearLayout(this);
        colHead.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams chlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        chlp.leftMargin = dp(12);
        head.addView(colHead, chlp);
        tvName = label("Belum ada file dipilih", TEXT, 18, true);
        tvBig = label("Pilih file .apk untuk melihat detailnya.", MUTED, 13, false);
        colHead.addView(tvName);
        colHead.addView(tvBig);

        tvDetail = label("", TEXT, 13.5f, false);
        tvDetail.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(14);
        c1.addView(tvDetail, dlp);

        btnInstall = label("Instal APK Ini", DARK, 17, true);
        btnInstall.setGravity(Gravity.CENTER);
        btnInstall.setBackground(round(GOLD, 0, 14));
        LinearLayout.LayoutParams inlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54));
        inlp.topMargin = dp(14);
        c1.addView(btnInstall, inlp);
        btnInstall.setVisibility(View.GONE);
        btnInstall.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { instal(); }
        });

        tvStatus = label("", MUTED, 12, false);
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stlp.topMargin = dp(8);
        c1.addView(tvStatus, stlp);

        LinearLayout note = new LinearLayout(this);
        note.setOrientation(LinearLayout.VERTICAL);
        note.setBackground(round(CARD, 0, 18));
        note.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = dp(14);
        root.addView(note, nlp);
        note.addView(label("Cara pakai & izin", TEXT, 14, true));
        TextView n1 = label("\u2022 Ketuk \u201cPilih File APK\u201d, cari file berekstensi .apk (mis. di folder Download), lalu pilih.\n"
                + "\u2022 Aplikasi membaca informasi paket dari file secara lokal. Semua proses offline; tidak ada data yang dikirim keluar.\n"
                + "\u2022 Untuk memasang, Android meminta izin \u201cInstal aplikasi tidak dikenal\u201d (Install unknown apps) khusus untuk aplikasi ini. Buka izin tersebut saat diminta, lalu kembali dan tekan Instal.\n"
                + "\u2022 File sementara di cache dihapus saat aplikasi ditutup.", MUTED, 12.5f, false);
        n1.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams n1lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        n1lp.topMargin = dp(6);
        note.addView(n1, n1lp);

        TextView footer = label("APK Aja \u2022 apkaja.com \u2022 v1.0.0", 0xFF4F7A65, 11, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(18);
        root.addView(footer, flp);

        setContentView(sv);
    }

    private void pilih() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, REQ_OPEN);
        } catch (Exception e) {
            Toast.makeText(this, "Tidak ada pengelola file yang bisa dibuka.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != REQ_OPEN || res != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try {
            if (tempFile.exists()) tempFile.delete();
            InputStream in = getContentResolver().openInputStream(uri);
            if (in == null) throw new Exception("stream null");
            OutputStream out = new FileOutputStream(tempFile);
            byte[] buf = new byte[16384];
            int n;
            long total = 0;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > 500L * 1024 * 1024) {
                    out.close();
                    in.close();
                    tempFile.delete();
                    Toast.makeText(this, "File lebih dari 500 MB, tidak didukung.", Toast.LENGTH_LONG).show();
                    return;
                }
                out.write(buf, 0, n);
            }
            out.close();
            in.close();
            tempPath = tempFile.getAbsolutePath();
            bacaInfo();
        } catch (Exception e) {
            tvName.setText("Gagal membaca file");
            tvBig.setText("Pilih file .apk lain.");
            tvDetail.setText("Penyebab: " + e.getMessage());
            btnInstall.setVisibility(View.GONE);
        }
    }

    private void bacaInfo() {
        PackageManager pm = getPackageManager();
        PackageInfo info;
        int flags = PackageManager.GET_PERMISSIONS;
        if (Build.VERSION.SDK_INT >= 28) flags |= PackageManager.GET_SIGNING_CERTIFICATES;
        else flags |= PackageManager.GET_SIGNATURES;
        try {
            info = pm.getPackageArchiveInfo(tempPath, flags);
        } catch (Throwable t) {
            info = null;
        }
        if (info == null) {
            tvName.setText("Bukan APK yang valid");
            tvBig.setText("File tidak bisa dibaca sebagai APK.");
            tvDetail.setText("Kemungkinan: file rusak, hanya sebagian yang terunduh, atau formatnya bukan APK (mis. XAPK/AAB). Coba unduh ulang file.");
            btnInstall.setVisibility(View.GONE);
            iconView.setImageDrawable(null);
            return;
        }
        ApplicationInfo ai = info.applicationInfo;
        if (ai != null) {
            ai.sourceDir = tempPath;
            ai.publicSourceDir = tempPath;
        }
        String labelStr = null;
        try {
            CharSequence cs = ai != null ? ai.loadLabel(pm) : null;
            if (cs != null) labelStr = cs.toString();
        } catch (Throwable ignored) {
        }
        if (labelStr == null || labelStr.trim().isEmpty()) labelStr = info.packageName;
        try {
            if (ai != null) iconView.setImageDrawable(ai.loadIcon(pm));
        } catch (Throwable ignored) {
        }

        tvName.setText(labelStr);
        tvBig.setText(info.packageName);
        tvBig.setTextColor(ACCENT);

        StringBuilder sb = new StringBuilder();
        sb.append("Paket: ").append(info.packageName).append("\n");
        String ver = info.versionName == null ? "-" : info.versionName;
        long vc = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
        sb.append("Versi: ").append(ver).append(" (versionCode ").append(vc).append(")\n");
        if (ai != null) {
            sb.append("minSdk: Android ").append(ai.minSdkVersion).append(" (API ").append(ai.minSdkVersion).append(")");
            sb.append(" \u2022 targetSdk: ").append(ai.targetSdkVersion).append("\n");
        }
        sb.append("Ukuran file: ").append(ukuran(tempFile.length())).append("\n");

        // Sidik jari sertifikat
        Signature[] sigs = null;
        try {
            if (Build.VERSION.SDK_INT >= 28) {
                SigningInfo si = info.signingInfo;
                if (si != null) {
                    sigs = si.hasMultipleSigners() ? si.getApkContentsSigners() : si.getSigningCertificateHistory();
                }
            } else {
                sigs = info.signatures;
            }
        } catch (Throwable ignored) {
        }
        if (sigs != null && sigs.length > 0) {
            sb.append("Sertifikat: ").append(sigs.length).append(" penanda tangan\n");
            sb.append("SHA-256: ").append(sha256(sigs[0].toByteArray())).append("\n");
        } else {
            sb.append("Sertifikat: tidak terbaca\n");
        }

        String[] perms = info.requestedPermissions;
        int[] levels = info.requestedPermissionsFlags;
        sb.append("\nIzin yang diminta (").append(perms == null ? 0 : perms.length).append("):\n");
        if (perms == null || perms.length == 0) {
            sb.append("\u2022 Tidak ada izin khusus.\n");
        } else {
            for (int i = 0; i < perms.length; i++) {
                String nm = perms[i];
                int dot = nm.lastIndexOf('.');
                String shortName = nm.substring(dot + 1);
                sb.append("\u2022 ").append(nm).append("  [").append(shortName).append("]\n");
            }
        }
        tvDetail.setText(sb.toString().trim());
        tvStatus.setText("");
        btnInstall.setVisibility(View.VISIBLE);
    }

    private static String ukuran(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb);
        return String.format(Locale.US, "%.2f MB", kb / 1024.0);
    }

    private static String sha256(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(data);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < d.length; i++) {
                if (i > 0) sb.append(':');
                sb.append(String.format("%02X", d[i]));
            }
            return sb.toString();
        } catch (Exception e) {
            return "-";
        }
    }

    private void instal() {
        if (tempPath == null || !tempFile.exists()) {
            Toast.makeText(this, "Pilih file APK dulu.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            tvStatus.setText("Izinkan \u201cInstal aplikasi tidak dikenal\u201d untuk Pembuka File APK, lalu kembali dan tekan Instal lagi.");
            try {
                Intent i = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } catch (Exception e) {
                Toast.makeText(this, "Buka Setelan > Aplikasi > Akses khusus > Instal aplikasi tidak dikenal.", Toast.LENGTH_LONG).show();
            }
            return;
        }
        try {
            PackageInstaller pi = getPackageManager().getPackageInstaller();
            PackageInstaller.SessionParams params = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
            params.setAppPackageName(getPackageManager().getPackageArchiveInfo(tempPath, 0).packageName);
            int sid = pi.createSession(params);
            PackageInstaller.Session session = pi.openSession(sid);
            InputStream in = new java.io.FileInputStream(tempFile);
            OutputStream out = session.openWrite("apk", 0, tempFile.length());
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            session.fsync(out);
            out.close();
            in.close();

            Intent intent = new Intent(InstallResultReceiver.ACTION_RESULT);
            intent.setPackage(getPackageName());
            int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 31) piFlags |= PendingIntent.FLAG_MUTABLE;
            PendingIntent pending = PendingIntent.getBroadcast(this, sid, intent, piFlags);
            session.commit(pending.getIntentSender());
            session.close();
            tvStatus.setText("Menunggu konfirmasi pemasangan dari sistem...");
        } catch (Exception e) {
            tvStatus.setText("Gagal memulai instalasi: " + e.getMessage());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (tempFile != null && tempFile.exists()) tempFile.delete();
        } catch (Exception ignored) {
        }
    }
}