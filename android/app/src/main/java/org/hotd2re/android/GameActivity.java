package org.hotd2re.android;

import android.content.pm.ActivityInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import org.libsdl.app.SDLActivity;

import java.util.function.IntConsumer;

public class GameActivity extends SDLActivity {
    private static final int EDIT_BUTTONS = COMMAND_USER + 1;
    private static final int PAUSE = 0, RELOAD = 1;

    private final View[] buttons = new View[2];
    private ButtonEditor editor;

    /** Reported to the touch input: the reload button's centre (fractions of the window) and side (window heights). */
    private native void nativeSetReload(float x, float y, float side);

    /** One button's placement: centre as fractions of the screen, size factor, opacity. */
    private static final class Place {
        float x, y, scale, alpha;
    }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (mLayout == null) return;  // SDL failed to load and is showing its own error
        // The reload icon is a picture only: touches pass through to the game, which treats its square as reload.
        buttons[PAUSE] = new PauseButton(this, true);
        buttons[RELOAD] = new ReloadIcon(this);
        mLayout.addView(buttons[RELOAD], new RelativeLayout.LayoutParams(1, 1));
        mLayout.addView(buttons[PAUSE], new RelativeLayout.LayoutParams(1, 1));
        mLayout.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (r - l != or - ol || b - t != ob - ot) v.post(this::applyLayout);
        });
        showButtons(0);
    }

    /** bits: 1 the pause button, 2 the reload button (hidden with auto reload). */
    private void showButtons(int bits) {
        for (int which = 0; which < buttons.length; ++which)
            if (buttons[which] != null) buttons[which].setVisibility((bits & (1 << which)) != 0 ? View.VISIBLE : View.GONE);
    }

    private Place defaults(int which, int width, int height) {
        Place place = new Place();
        float dp = getResources().getDisplayMetrics().density;
        place.scale = 1;
        if (which == PAUSE) {
            place.x = 0.5f;
            place.y = 28 * dp / height;
            place.alpha = 0.35f;
        } else {  // left of the ammunition, a little above the bottom
            float side = height * 0.2f;
            place.x = Math.max(side / 2, (width - height * 4f / 3) / 2 - side * 0.45f) / width;
            place.y = 0.82f;
            place.alpha = 0.9f;
        }
        return place;
    }

    private Place load(int which, int width, int height) {
        SharedPreferences prefs = getSharedPreferences("buttons", MODE_PRIVATE);
        Place place = defaults(which, width, height);
        place.x = prefs.getFloat("x" + which, place.x);
        place.y = prefs.getFloat("y" + which, place.y);
        place.scale = prefs.getFloat("scale" + which, place.scale);
        place.alpha = prefs.getFloat("alpha" + which, place.alpha);
        return place;
    }

    private int[] size(int which, float scale, int height) {
        float dp = getResources().getDisplayMetrics().density;
        if (which == PAUSE) return new int[] { Math.round(56 * dp * scale), Math.round(44 * dp * scale) };
        int side = Math.round(height * 0.2f * scale);
        return new int[] { side, side };
    }

    private void place(View view, int which, Place at, int width, int height) {
        int[] size = size(which, at.scale, height);
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(size[0], size[1]);
        params.leftMargin = Math.round(at.x * width - size[0] / 2f);
        params.topMargin = Math.round(at.y * height - size[1] / 2f);
        // Negative far margins keep a button at the edge from being squeezed.
        params.rightMargin = -size[0];
        params.bottomMargin = -size[1];
        view.setLayoutParams(params);
        view.setAlpha(at.alpha);
    }

    private void applyLayout() {
        int width = mLayout.getWidth(), height = mLayout.getHeight();
        if (width == 0 || height == 0) return;
        for (int which = 0; which < buttons.length; ++which)
            place(buttons[which], which, load(which, width, height), width, height);
        Place reload = load(RELOAD, width, height);
        nativeSetReload(reload.x, reload.y, 0.2f * reload.scale);
    }

    /** The game reports when a match is on screen, or asks for the button editor (Platform). */
    @Override
    protected boolean onUnhandledMessage(int command, Object param) {
        if (command == COMMAND_USER) {
            showButtons(param instanceof Integer ? (Integer) param : 0);
            return true;
        }
        if (command == EDIT_BUTTONS) {
            if (editor == null && mLayout.getWidth() > 0) {
                editor = new ButtonEditor(mLayout.getWidth(), mLayout.getHeight());
                mLayout.addView(editor, new RelativeLayout.LayoutParams(-1, -1));
            }
            return true;
        }
        return false;
    }

    private void closeEditor() {
        mLayout.removeView(editor);
        editor = null;
    }

    // Either landscape side, following the sensor even with auto-rotate off; never portrait. SDL would otherwise
    // replace the manifest's choice when it creates its window.
    @Override
    public void setOrientationBis(int w, int h, boolean resizable, String hint) {
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (editor != null && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
            if (event.getAction() == KeyEvent.ACTION_UP) closeEditor();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    /** Drag a button to move it; the sliders set the selected one's size and opacity. */
    private final class ButtonEditor extends RelativeLayout {
        private final int width, height;
        private final Place[] draft = new Place[2];
        private final View[] copies = new View[2];
        private final TextView title;
        private final SeekBar sizeBar, alphaBar;
        private int selected = RELOAD;
        private float grabX, grabY;

        ButtonEditor(int width, int height) {
            super(GameActivity.this);
            this.width = width;
            this.height = height;
            setBackgroundColor(0xC0000000);
            setClickable(true);  // nothing reaches the game underneath

            float dp = getResources().getDisplayMetrics().density;
            LinearLayout panel = new LinearLayout(getContext());
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setBackgroundColor(0xF0141A1E);
            int pad = (int) (12 * dp);
            panel.setPadding(pad, pad, pad, pad);
            title = label("");
            panel.addView(title);
            panel.addView(label("Tamanho"));
            sizeBar = bar(150, progress -> draft[selected].scale = 0.5f + progress / 100f);
            panel.addView(sizeBar);
            panel.addView(label("Opacidade"));
            alphaBar = bar(90, progress -> draft[selected].alpha = 0.1f + progress / 100f);
            panel.addView(alphaBar);
            LinearLayout row = new LinearLayout(getContext());
            row.setGravity(Gravity.CENTER);
            row.addView(action("Salvar", this::save));
            row.addView(action("Padr\u00e3o", this::reset));
            row.addView(action("Cancelar", GameActivity.this::closeEditor));
            panel.addView(row);
            RelativeLayout.LayoutParams middle = new RelativeLayout.LayoutParams((int) (320 * dp), -2);
            middle.addRule(CENTER_IN_PARENT);
            addView(panel, middle);

            for (int which = 0; which < 2; ++which) {
                final int index = which;
                draft[which] = load(which, width, height);
                copies[which] = which == PAUSE ? new PauseButton(getContext(), false) : new ReloadIcon(getContext());
                copies[which].setOnTouchListener((view, event) -> drag(index, event));
                addView(copies[which], new RelativeLayout.LayoutParams(1, 1));
                place(copies[which], which, draft[which], width, height);
            }
            select(RELOAD);
        }

        private TextView label(String text) {
            TextView view = new TextView(getContext());
            view.setText(text);
            view.setTextColor(0xFFEDE9DF);
            view.setGravity(Gravity.CENTER);
            return view;
        }

        private Button action(String text, Runnable run) {
            Button button = new Button(getContext());
            button.setText(text);
            button.setOnClickListener(v -> run.run());
            return button;
        }

        private SeekBar bar(int max, IntConsumer change) {
            SeekBar bar = new SeekBar(getContext());
            bar.setMax(max);
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seek, int progress, boolean fromUser) {
                    if (!fromUser) return;
                    change.accept(progress);
                    place(copies[selected], selected, draft[selected], width, height);
                }

                @Override
                public void onStartTrackingTouch(SeekBar seek) {}

                @Override
                public void onStopTrackingTouch(SeekBar seek) {}
            });
            return bar;
        }

        private void select(int which) {
            selected = which;
            for (int i = 0; i < 2; ++i) copies[i].setBackgroundColor(i == which ? 0x60FFD24A : 0x30FFFFFF);
            title.setText((which == PAUSE ? "Bot\u00e3o de pausa" : "Bot\u00e3o de reload") + " - arraste para mover");
            sizeBar.setProgress(Math.round((draft[which].scale - 0.5f) * 100));
            alphaBar.setProgress(Math.round((draft[which].alpha - 0.1f) * 100));
        }

        private boolean drag(int which, MotionEvent event) {
            Place at = draft[which];
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                select(which);
                grabX = event.getRawX() - at.x * width;
                grabY = event.getRawY() - at.y * height;
            } else if (event.getActionMasked() == MotionEvent.ACTION_MOVE) {
                at.x = Math.max(0, Math.min(1, (event.getRawX() - grabX) / width));
                at.y = Math.max(0, Math.min(1, (event.getRawY() - grabY) / height));
                place(copies[which], which, at, width, height);
            }
            return true;
        }

        private void save() {
            SharedPreferences.Editor edit = getSharedPreferences("buttons", MODE_PRIVATE).edit().clear();
            for (int which = 0; which < 2; ++which) {
                edit.putFloat("x" + which, draft[which].x).putFloat("y" + which, draft[which].y)
                    .putFloat("scale" + which, draft[which].scale).putFloat("alpha" + which, draft[which].alpha);
            }
            edit.apply();
            applyLayout();
            closeEditor();
        }

        private void reset() {
            for (int which = 0; which < 2; ++which) {
                draft[which] = defaults(which, width, height);
                place(copies[which], which, draft[which], width, height);
            }
            select(selected);
        }
    }

    private static final class PauseButton extends View {
        private final boolean live;  // false: the editor's preview

        PauseButton(Context context, boolean live) {
            super(context);
            this.live = live;
            setContentDescription("Pausar");
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
            bar.setColor(0xFFEDE9DF);  // the view's alpha sets the opacity
            for (float x : new float[] { 0.39f, 0.54f }) {
                canvas.drawRoundRect(new RectF(w * x, h * 0.28f, w * (x + 0.07f), h * 0.72f), w * 0.02f, w * 0.02f, bar);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (live && event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                // The same key as the phone's Back button, held for a few frames so the game sees it.
                SDLActivity.onNativeKeyDown(KeyEvent.KEYCODE_BACK);
                postDelayed(() -> SDLActivity.onNativeKeyUp(KeyEvent.KEYCODE_BACK), 100);
            }
            return true;  // consumed: pausing must not also fire a shot
        }
    }

    /** Pixel art: three bullets inside two chasing arrows, left of the ammunition. */
    private static final class ReloadIcon extends View {
        private static final String[] ART = {
            "........................................",
            "..................kkkk..................",
            "..............kkkkLLLLkkkk..............",
            "............kkLLLLMMMMLLLLkk............",
            "..........kkLLMMMMMMMMMMMMLLkk..........",
            ".........kLLMMMDDDDDDDDDDMMMLLk...k.....",
            "........kLMMMDDDkkkkkkkkDDDMMMLk.kLk....",
            ".......kLMMDDkkk........kkkDDMMLkLLk....",
            "......kLMMDDk..............kDDMMLLLk....",
            ".....kLMMDkk................kkDMMLLLk...",
            "....kLMMDk.........kk........kMMMLLLk...",
            "....kLMDDk........kppk......kMMMMMLLk...",
            "...kLMMDk........kPpqQk....kMMMMMMMLk...",
            "...kLMDk....kk...kPpqQk...kkkkkkMMMLLk..",
            "..kLMMDk...kppk.kPPpqQQk.kppk...kkkkLk..",
            "..kLMDDk..kPpqQkkPPpqQQkkPpqQk......k...",
            "...kkkk...kPpqQkkddddddkkPpqQk..........",
            ".........kPPpqQQkYyBBbbkPPpqQQk.........",
            ".........kPPpqQQkYyBBbbkPPpqQQk.........",
            ".........kddddddkYyBBbbkddddddk.........",
            ".........kYyBBbbkYyBBbbkYyBBbbk.........",
            ".........kYyBBbbkYyBBbbkYyBBbbk.........",
            ".........kYyBBbbkddddddkYyBBbbk.........",
            "..k......kYyBBbbkYyBBbbkYyBBbbk..kkkk...",
            ".kLkkkk..kYyBBbbkkkkkkkkYyBBbbk.kDDMLk..",
            ".kLLLMMkkkddddddk......kddddddk.kDMMLk..",
            "..kLLMMMMMYyBBbbk......kYyBBbbk.kDMLk...",
            "..kLLMMMMMkkkkkk........kkkkkk.kDMMLk...",
            "..kLLLMMMk....................kDDMLk....",
            "..kLLLLMkk....................kDMMLk....",
            "...kLLLMMDkk................kkDMMLk.....",
            "...kLLkLMMDDk..............kDDMMLk......",
            "...kLk.kLMMDDkkk........kkkDDMMLk.......",
            "....k...kLMMMDDDkkkkkkkkDDDMMMLk........",
            ".........kLLMMMDDDDDDDDDDMMMLLk.........",
            "..........kkLLMMMMMMMMMMMMLLkk..........",
            "............kkLLLLMMMMLLLLkk............",
            "..............kkkkLLLLkkkk..............",
            "..................kkkk..................",
            "........................................",
        };

        ReloadIcon(Context context) {
            super(context);
        }

        private static int color(char c) {
            switch (c) {
                case 'k': return 0x100A0C;
                case 'L': return 0xFF6E54;
                case 'M': return 0xCC2830;
                case 'D': return 0x7E1624;
                case 'p': return 0xFFD6AA;
                case 'P': return 0xEC9660;
                case 'q': return 0xC4683E;
                case 'Q': return 0x8A4430;
                case 'd': return 0x5C3E1C;
                case 'Y': return 0xFFF0AA;
                case 'y': return 0xF0C45C;
                case 'B': return 0xCE9838;
                case 'b': return 0x926424;
                default: return -1;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int cell = Math.max(1, getWidth() / ART.length);
            int left = (getWidth() - cell * ART.length) / 2, top = (getHeight() - cell * ART.length) / 2;
            Paint pixel = new Paint();
            for (int y = 0; y < ART.length; ++y) {
                for (int x = 0; x < ART[y].length(); ++x) {
                    int rgb = color(ART[y].charAt(x));
                    if (rgb < 0) continue;
                    pixel.setColor(0xFF000000 | rgb);
                    canvas.drawRect(left + x * cell, top + y * cell, left + (x + 1) * cell, top + (y + 1) * cell, pixel);
                }
            }
        }
    }

    @Override
    protected String[] getLibraries() {
        return new String[] { "SDL3", "main" };
    }

    @Override
    protected String[] getArguments() {
        return new String[] { "game", "--renderer", "sdlgpu", "--input", "touch", "--audio", "--no-update-check" };
    }
}
