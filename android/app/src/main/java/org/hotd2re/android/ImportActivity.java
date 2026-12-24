package org.hotd2re.android;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.os.Build;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Starts the game, or first imports the player's own game folder from a ZIP file. */
public class ImportActivity extends Activity {
    private static final int PICK_ZIP = 1;
    private TextView status;
    private Button pick;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (new File(getExternalFilesDir(null), "game/Hod2.exe").isFile()) {
            File log = new File(getExternalFilesDir(null), "hotd2.log");
            if (log.isFile()) showLastRun(log);
            else startGame();
            return;
        }
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        status = new TextView(this);
        status.setText("Escolha um ZIP com a pasta \"game\" (com Hod2.exe) da sua copia do jogo.");
        status.setGravity(Gravity.CENTER);
        pick = new Button(this);
        pick.setText("Escolher ZIP");
        pick.setOnClickListener(v -> startActivityForResult(
            new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip"),
            PICK_ZIP));
        layout.addView(status);
        layout.addView(pick, new LinearLayout.LayoutParams(-2, -2));
        setContentView(layout);
    }

    /** Test builds: after a run, show what it logged so a failure can be reported from the phone. */
    private void showLastRun(File log) {
        StringBuilder report = new StringBuilder();
        if (Build.VERSION.SDK_INT >= 30) {
            List<ApplicationExitInfo> exits = getSystemService(ActivityManager.class)
                .getHistoricalProcessExitReasons(null, 0, 1);
            if (!exits.isEmpty()) {
                ApplicationExitInfo exit = exits.get(0);
                report.append("saida: motivo=").append(exit.getReason()).append(" status=").append(exit.getStatus())
                      .append(" ").append(exit.getDescription()).append("\n\n");
            }
        }
        File[] entries = new File(getExternalFilesDir(null), "game").listFiles();
        if (entries != null) {
            report.append("game/:");
            for (File entry : entries) {
                long[] total = new long[2];
                measure(entry, total);
                report.append(" ").append(entry.getName()).append("=").append(total[0]).append("/")
                      .append(total[1] >> 20).append("MB");
            }
            report.append("\n\n");
        }
        try (RandomAccessFile file = new RandomAccessFile(log, "r")) {
            byte[] tail = new byte[(int) Math.min(file.length(), 6000)];
            file.seek(file.length() - tail.length);
            file.readFully(tail);
            report.append(new String(tail, StandardCharsets.UTF_8));
        } catch (IOException e) {
            report.append(e.getMessage());
        }
        String text = report.toString();

        Button play = new Button(this);
        play.setText("Jogar");
        play.setOnClickListener(v -> startGame());
        Button copyLog = new Button(this);
        copyLog.setText("Copiar log");
        copyLog.setOnClickListener(v -> getSystemService(ClipboardManager.class)
            .setPrimaryClip(ClipData.newPlainText("hotd2.log", text)));
        LinearLayout buttons = new LinearLayout(this);
        buttons.addView(play);
        buttons.addView(copyLog);
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextIsSelectable(true);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(view);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 48, 48, 48);
        layout.addView(buttons);
        layout.addView(scroll);
        setContentView(layout);
    }

    private static void measure(File file, long[] total) {
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) measure(child, total);
        } else {
            total[0]++;
            total[1] += file.length();
        }
    }

    private void startGame() {
        try {
            File scenes = new File(getExternalFilesDir(null), "scenes");
            scenes.mkdirs();
            for (String name : getAssets().list("scenes")) {
                try (InputStream in = getAssets().open("scenes/" + name)) {
                    copy(in, new File(scenes, name));
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("cannot copy scene files", e);
        }
        try {
            writeFontAtlas(new File(getExternalFilesDir(null), "uifont.bin"));
        } catch (IOException e) {
            throw new IllegalStateException("cannot write the menu font", e);
        }
        startActivity(new Intent(this, GameActivity.class));
        finish();
    }

    /** The menus' font: a 16 x 6 grid of 80 x 96 cells for ASCII 32..126, one face for titles and one for text. */
    private static void writeFontAtlas(File target) throws IOException {
        final int width = 1280, height = 576;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        int[] pixels = new int[width * height];
        try (OutputStream out = new FileOutputStream(target)) {
            for (int weight : new int[] { 800, 600 }) {
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                paint.setColor(Color.WHITE);
                paint.setTextSize(64);
                paint.setTypeface(Typeface.create(Typeface.create("sans-serif-condensed", Typeface.NORMAL), weight, false));
                Paint.FontMetrics metrics = paint.getFontMetrics();
                bitmap.eraseColor(Color.TRANSPARENT);
                ByteBuffer header = ByteBuffer.allocate(4 + 95 * 4).order(ByteOrder.LITTLE_ENDIAN);
                header.putInt(Math.min(92, (int) Math.ceil(metrics.descent - metrics.ascent)));
                for (int slot = 0; slot < 95; ++slot) {
                    String glyph = String.valueOf((char) (32 + slot));
                    header.putFloat(Math.min(76f, paint.measureText(glyph)));
                    canvas.drawText(glyph, slot % 16 * 80 + 2, slot / 16 * 96 + 2 - metrics.ascent, paint);
                }
                out.write(header.array());
                bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
                byte[] coverage = new byte[pixels.length];
                for (int i = 0; i < pixels.length; ++i) coverage[i] = (byte) (pixels[i] >>> 24);
                out.write(coverage);
            }
        } finally {
            bitmap.recycle();
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (request != PICK_ZIP || result != RESULT_OK || data == null) return;
        pick.setEnabled(false);
        status.setText("Importando... mantenha o app aberto.");
        Uri uri = data.getData();
        new Thread(() -> {
            String error = null;
            try {
                extract(uri);
            } catch (Exception e) {
                error = e.getMessage();
            }
            final String message = error;
            runOnUiThread(() -> {
                if (message == null) {
                    startGame();
                } else {
                    status.setText("Falha: " + message);
                    pick.setEnabled(true);
                }
            });
        }).start();
    }

    /** Extracts only what is under a "game" folder, wherever that folder sits inside the ZIP. */
    private void extract(Uri uri) throws IOException {
        File root = getExternalFilesDir(null);
        String prefix = new File(root, "game").getCanonicalPath() + File.separator;
        File marker = null, partial = null;
        try (ZipInputStream zip = new ZipInputStream(getContentResolver().openInputStream(uri))) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null; ) {
                String path = "/" + entry.getName().replace('\\', '/');
                int at = path.toLowerCase(java.util.Locale.ROOT).indexOf("/game/");
                if (at < 0 || entry.isDirectory()) continue;
                File out = new File(root, "game/" + path.substring(at + 6));
                if (!out.getCanonicalPath().startsWith(prefix)) throw new IOException("caminho invalido no ZIP");
                out.getParentFile().mkdirs();
                // Hod2.exe marks a finished import, so it gets its real name last.
                if (path.substring(at + 6).equalsIgnoreCase("Hod2.exe")) {
                    marker = out = new File(root, "game/Hod2.exe");
                    partial = new File(root, "game/Hod2.exe.part");
                    copy(zip, partial);
                } else {
                    copy(zip, out);
                }
            }
        }
        if (marker == null || !partial.renameTo(marker)) throw new IOException("game/Hod2.exe nao encontrado no ZIP");
    }

    private static void copy(InputStream in, File target) throws IOException {
        try (OutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[1 << 16];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
        }
    }
}
