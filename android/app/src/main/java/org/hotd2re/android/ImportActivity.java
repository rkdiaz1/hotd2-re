package org.hotd2re.android;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.os.Build;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.provider.DocumentsContract.Document;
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
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Starts the game, or first imports the player's own game folder from a ZIP file. */
public class ImportActivity extends Activity {
    private static final int PICK_ZIP = 1, PICK_FOLDER = 2;
    private static final String[] REQUIRED = { "cam", "coli", "evt", "mot", "pol", "Sound", "tex" };
    private TextView status;
    private LinearLayout choices;
    private int copied;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (new File(getExternalFilesDir(null), "game/Hod2.exe").isFile()) {
            File log = new File(getExternalFilesDir(null), "hotd2.log");
            if (!missing().isEmpty()) showImport();
            else if (log.isFile()) showLastRun(log);
            else startGame();
            return;
        }
        showImport();
    }

    private String missing() {
        StringBuilder names = new StringBuilder();
        for (String name : REQUIRED) {
            String[] children = new File(getExternalFilesDir(null), "game/" + name).list();
            if (children == null || children.length == 0) names.append(" ").append(name);
        }
        return names.toString();
    }

    private void showImport() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);
        status = new TextView(this);
        status.setGravity(Gravity.CENTER);
        boolean imported = new File(getExternalFilesDir(null), "game/Hod2.exe").isFile();
        status.setText(imported && !missing().isEmpty()
            ? "Importacao incompleta. Faltam as pastas:" + missing()
            : "Escolha a pasta \"game\" (com Hod2.exe) da sua copia do jogo, ou um ZIP dela.");
        choices = new LinearLayout(this);
        choices.setGravity(Gravity.CENTER);
        choices.addView(button("Escolher pasta", () ->
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), PICK_FOLDER)));
        choices.addView(button("Escolher ZIP", () -> startActivityForResult(
            new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip"),
            PICK_ZIP)));
        layout.addView(status);
        layout.addView(choices, new LinearLayout.LayoutParams(-2, -2));
        setContentView(layout);
    }

    private Button button(String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setOnClickListener(v -> action.run());
        return button;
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
        buttons.addView(button("Importar de novo", this::showImport));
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
        if ((request != PICK_ZIP && request != PICK_FOLDER) || result != RESULT_OK || data == null) return;
        choices.setVisibility(android.view.View.GONE);
        status.setText("Importando... mantenha o app aberto.");
        Uri uri = data.getData();
        copied = 0;
        new Thread(() -> {
            String error = null;
            try {
                if (request == PICK_ZIP) extract(uri);
                else importFolder(uri);
                if (!missing().isEmpty()) error = "faltam as pastas:" + missing();
            } catch (Exception e) {
                error = e.getMessage();
            }
            final String message = error;
            runOnUiThread(() -> {
                if (message == null) {
                    startGame();
                } else {
                    status.setText("Falha: " + message);
                    choices.setVisibility(android.view.View.VISIBLE);
                }
            });
        }).start();
    }

    /** One entry of a folder picked with the system's folder picker. */
    private static final class Node {
        String id, name;
        boolean folder;
    }

    private List<Node> children(Uri tree, String parentId) throws IOException {
        List<Node> nodes = new ArrayList<>();
        try (Cursor cursor = getContentResolver().query(
                DocumentsContract.buildChildDocumentsUriUsingTree(tree, parentId),
                new String[] { Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE },
                null, null, null)) {
            if (cursor == null) throw new IOException("nao foi possivel ler a pasta");
            while (cursor.moveToNext()) {
                Node node = new Node();
                node.id = cursor.getString(0);
                node.name = cursor.getString(1);
                node.folder = Document.MIME_TYPE_DIR.equals(cursor.getString(2));
                nodes.add(node);
            }
        }
        return nodes;
    }

    /** Finds the folder holding Hod2.exe: the picked one, or a "game" folder up to two levels below it. */
    private String findGame(Uri tree, String id, int depth) throws IOException {
        List<Node> nodes = children(tree, id);
        for (Node node : nodes)
            if (!node.folder && node.name.equalsIgnoreCase("Hod2.exe")) return id;
        for (Node node : nodes) {
            if (depth < 2 && node.folder && node.name.equalsIgnoreCase("game")) {
                String found = findGame(tree, node.id, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void importFolder(Uri tree) throws IOException {
        String id = findGame(tree, DocumentsContract.getTreeDocumentId(tree), 0);
        if (id == null) throw new IOException("Hod2.exe nao encontrado nessa pasta");
        File target = new File(getExternalFilesDir(null), "game");
        copyFolder(tree, id, target, true);
    }

    private void copyFolder(Uri tree, String id, File target, boolean top) throws IOException {
        if (!target.isDirectory() && !target.mkdirs()) throw new IOException("nao foi possivel criar " + target.getName());
        Node marker = null;
        for (Node node : children(tree, id)) {
            if (node.name.contains("/") || node.name.equals("..") || node.name.equals(".")) continue;
            if (top && !node.folder && node.name.equalsIgnoreCase("Hod2.exe")) marker = node;
            else if (node.folder) copyFolder(tree, node.id, new File(target, node.name), false);
            else copyDocument(tree, node.id, new File(target, node.name));
        }
        // Hod2.exe marks an import, so it is copied last and under its expected name.
        if (marker != null) copyDocument(tree, marker.id, new File(target, "Hod2.exe"));
    }

    private void copyDocument(Uri tree, String id, File target) throws IOException {
        try (InputStream in = getContentResolver().openInputStream(DocumentsContract.buildDocumentUriUsingTree(tree, id))) {
            copy(in, target);
        }
        if (++copied % 50 == 0) {
            final int count = copied;
            runOnUiThread(() -> status.setText("Importando... " + count + " arquivos"));
        }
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
