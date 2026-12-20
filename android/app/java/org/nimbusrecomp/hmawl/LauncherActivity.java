// SPDX-License-Identifier: GPL-3.0-only
package org.nimbusrecomp.hmawl;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/** The disc stays with the player. The app keeps a local copy of the selected native core. */
public class LauncherActivity extends Activity {
    static final String ID = "GYWEE9", TITLE = "Harvest Moon: A Wonderful Life";
    static final int BG = 0xFF102425, CARD = 0xFF193436, TEXT = 0xFFE8ECF4, SUB = 0xFFB7CEC5, ACCENT = 0xFFF6C665,
            GOOD = 0xFF57D38C, BAD = 0xFFFF7A6B;
    static final int PICK_DISC = 1, PICK_CORE = 2;

    SharedPreferences prefs;
    TextView discRow, coreRow, rendererRow, note;
    Button play;
    boolean copying;
    boolean started;   // a game was started from here: the note says how it ended

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("launcher", MODE_PRIVATE);
        LinearLayout root = column(32);
        root.setBackgroundColor(BG);

        LinearLayout head = card();
        LinearLayout titles = column(0);
        titles.addView(text(TITLE, 24, TEXT, true));
        titles.addView(text("GameCube   /   USA   /   GYWEE9", 14, SUB, false));
        head.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout plays = column(0);
        play = button("▶  PLAY", v -> start());
        play.setTextSize(20);
        plays.addView(play);
        head.addView(plays);
        root.addView(head);

        LinearLayout setup = card();
        setup.setOrientation(LinearLayout.VERTICAL);
        setup.addView(text("SETUP", 13, SUB, false));
        discRow = text("", 16, TEXT, false);
        coreRow = text("", 16, TEXT, false);
        rendererRow = text("", 16, TEXT, false);
        setup.addView(discRow);
        setup.addView(rendererRow);
        setup.addView(coreRow);
        LinearLayout picks = row();
        picks.addView(button("Choose disc…", v -> pick(PICK_DISC)));
        picks.addView(button("Choose core…", v -> pick(PICK_CORE)));
        setup.addView(picks);
        root.addView(setup);

        note = text("Save at the diary by your bed. Choose Continue at the title screen to load your farm.", 14, SUB, false);
        root.addView(note);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.addView(root);
        setContentView(scroll);
        refresh();
        play.requestFocus();
    }

    @Override protected void onResume() {
        super.onResume();
        if (started) { started = false; note.setText(howItEnded()); }
        refresh();
    }

    String game() { return ID; }

    void refresh() {
        String disc = prefs.getString("disc." + game(), null);
        String discId = disc != null ? prefs.getString("discid." + game(), "") : "";
        boolean discOk = disc != null && game().equals(discId);
        discRow.setText((discOk ? "✓ Disc: " + discId + " (" + TITLE + ")" : "✗ Disc: " + (disc == null ? "no disc chosen" : "that disc is " + discId)));
        discRow.setTextColor(discOk ? GOOD : BAD);
        File core = Paths.core(this, game());
        boolean coreOk = core.isFile() && isArm64Elf(core);
        coreRow.setText(coreOk ? "✓ Game: core you supplied (" + (core.length() >> 20) + " MB)" : "✗ Game: no core: choose this game's Android core (.so)");
        coreRow.setTextColor(coreOk ? GOOD : BAD);
        rendererRow.setText("✓ Renderer: Eye of Providence " + getString(R.string.eop_version) + " (included)");
        rendererRow.setTextColor(GOOD);
        boolean ready = discOk && coreOk && !copying;
        play.setEnabled(ready);
        style(play, ready);
    }

    void pick(int what) {
        if (copying) return;
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        startActivityForResult(i, what);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (request == PICK_DISC) {
            String id = discId(uri);
            if (!ID.equals(id)) {
                note.setText("Choose the USA revision 0 disc (GYWEE9) in ISO or GCM format.");
                return;
            }
            try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException e) {
                note.setText("Choose the disc from storage that grants persistent read access.");
                return;
            }
            prefs.edit().putString("disc." + ID, uri.toString()).putString("discid." + ID, id).apply();
            note.setText("Disc selected. Choose the matching Android core.");
        } else if (request == PICK_CORE && !copying) {
            File to = Paths.core(this, ID);
            copying = true;
            note.setText("Importing the arm64 core…");
            new Thread(() -> {
                String msg;
                File tmp = null;
                try {
                    tmp = File.createTempFile("import-", ".part", to.getParentFile());
                    try (InputStream in = getContentResolver().openInputStream(uri);
                         OutputStream out = new FileOutputStream(tmp)) {
                        if (in == null) throw new java.io.IOException("Cannot open the selected file");
                        byte[] buf = new byte[1 << 20];
                        int n;
                        while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
                    }
                    if (!isArm64Elf(tmp)) throw new java.io.IOException("Choose an Android arm64 shared library");
                    android.system.Os.rename(tmp.getAbsolutePath(), to.getAbsolutePath());
                    msg = "Core imported (" + (to.length() >> 20) + " MiB).";
                } catch (Exception e) {
                    msg = "Import failed. " + e.getMessage();
                } finally {
                    if (tmp != null) tmp.delete();
                }
                final String m = msg;
                runOnUiThread(() -> {
                    copying = false;
                    if (!isDestroyed()) { note.setText(m); refresh(); }
                });
            }, "import-core").start();
        }
        refresh();
    }

    /** The game ID in the disc header (its first six bytes), or null for anything that is not a GameCube disc. */
    String discId(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            byte[] h = new byte[0x20];
            new java.io.DataInputStream(in).readFully(h);
            if (h[6] != 0 || h[7] != 0) return null;
            // GameCube magic at 0x1C
            if ((h[0x1C] & 0xFF) != 0xC2 || (h[0x1D] & 0xFF) != 0x33 || (h[0x1E] & 0xFF) != 0x9F || (h[0x1F] & 0xFF) != 0x3D) return null;
            return new String(h, 0, 6, StandardCharsets.US_ASCII);
        } catch (Exception e) {
            return null;
        }
    }

    static boolean isArm64Elf(File f) {
        try (InputStream in = new java.io.FileInputStream(f)) {
            byte[] h = new byte[20];
            return in.read(h) == 20 && h[0] == 0x7F && h[1] == 'E' && h[2] == 'L' && h[3] == 'F' && h[4] == 2 && h[5] == 1
                && h[16] == 3 && h[17] == 0 && h[18] == (byte) 0xB7 && h[19] == 0;
        } catch (Exception e) {
            return false;
        }
    }

    void start() {
        if (!play.isEnabled() || copying) return;
        String g = game();
        Intent i = new Intent(this, GameActivity.class);
        i.putExtra("game", g);
        i.putExtra("disc", prefs.getString("disc." + g, ""));
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        Paths.log(this).delete();
        writePerformanceRows();
        started = true;
        note.setText("Starting " + TITLE + "…");
        startActivity(i);
    }

    /** The performance overlay is on by default, as on the desktop (Eye of Providence's own settings file). */
    void writePerformanceRows() {
        File perf = new File(Paths.dir(new File(Paths.work(this), "eop/user")), "performance.ini");
        if (perf.isFile()) return;
        try (OutputStream out = new FileOutputStream(perf)) {
            out.write("fps=1\nspeed=1\nmaximum=1\nload=1\nframetime=1\nvi=1\nresolution=1\n".getBytes(StandardCharsets.US_ASCII));
        } catch (Exception ignored) { }
    }

    /** Read the host's exit message when the player returns to the launcher. */
    String howItEnded() {
        try {
            List<String> lines = Files.readAllLines(Paths.log(this).toPath(), StandardCharsets.UTF_8);
            for (int i = lines.size() - 1; i >= 0; i--)   // the host's crash report, when there is one
                if (lines.get(i).startsWith("crash: ")) return "The game stopped: " + lines.get(i).substring(7);
            for (int i = lines.size() - 1; i >= 0 && i >= lines.size() - 40; i--) {
                String l = lines.get(i);
                if (l.startsWith("kami-gc: stopped after")) return "Game closed.";
                if (l.startsWith("kami-gc: ") && !l.contains("JAudio") && !l.contains("EFB peeks")) return "The game stopped: " + l.substring("kami-gc: ".length());
            }
        } catch (Exception ignored) { }
        return "Game closed.";
    }

    // --- looks
    LinearLayout column(int pad) { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(pad, pad, pad, pad); return l; }
    LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); return l; }
    LinearLayout card() {
        LinearLayout l = row();
        l.setPadding(28, 24, 28, 24);
        GradientDrawable g = new GradientDrawable(); g.setColor(CARD); g.setCornerRadius(24);
        l.setBackground(g);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 24);
        l.setLayoutParams(lp);
        return l;
    }
    TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(sp); t.setTextColor(color); t.setPadding(0, 6, 0, 6);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }
    Button button(String s, View.OnClickListener l) {
        Button b = new Button(this); b.setText(s); b.setAllCaps(false); b.setOnClickListener(l); b.setFocusable(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 8, 12, 8);
        b.setLayoutParams(lp);
        style(b, false);
        return b;
    }
    void style(Button b, boolean on) {
        GradientDrawable g = new GradientDrawable(); g.setCornerRadius(16);
        g.setColor(on ? ACCENT : CARD);
        g.setStroke(3, on ? ACCENT : 0xFF366060);
        b.setBackground(g);
        b.setTextColor(on ? 0xFF1A1205 : (b.isEnabled() ? TEXT : SUB));
        b.setOnFocusChangeListener((v, has) -> { GradientDrawable d = (GradientDrawable) v.getBackground(); d.setStroke(has ? 6 : 3, has ? Color.WHITE : (on ? ACCENT : 0xFF366060)); });
    }
}
