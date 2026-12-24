package org.hotd2re.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;

import org.libsdl.app.SDLActivity;

public class GameActivity extends SDLActivity {
    private View pause, reload;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (mLayout == null) return;  // SDL failed to load and is showing its own error
        // Picture only: touches pass through to the game, which treats the icon's square as reload.
        reload = new ReloadIcon(this);
        mLayout.addView(reload, new RelativeLayout.LayoutParams(-1, -1));
        float dp = getResources().getDisplayMetrics().density;
        RelativeLayout.LayoutParams top = new RelativeLayout.LayoutParams((int) (56 * dp), (int) (44 * dp));
        top.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        top.addRule(RelativeLayout.CENTER_HORIZONTAL);
        top.topMargin = (int) (6 * dp);
        pause = new PauseButton(this);
        mLayout.addView(pause, top);
        showButtons(false);
    }

    private void showButtons(boolean show) {
        if (pause == null) return;
        pause.setVisibility(show ? View.VISIBLE : View.GONE);
        reload.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    /** The game reports when a match is on screen (Platform::SetTouchState). */
    @Override
    protected boolean onUnhandledMessage(int command, Object param) {
        if (command != COMMAND_USER) return false;
        showButtons(param instanceof Integer && (Integer) param != 0);
        return true;
    }

    private static final class PauseButton extends View {
        PauseButton(Context context) {
            super(context);
            setContentDescription("Pausar");
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
            bar.setColor(0x50EDE9DF);
            for (float x : new float[] { 0.39f, 0.54f }) {
                canvas.drawRoundRect(new RectF(w * x, h * 0.28f, w * (x + 0.07f), h * 0.72f), w * 0.02f, w * 0.02f, bar);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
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
            // The same square as TouchGuns::OnFingerDown.
            float w = getWidth(), h = getHeight(), side = h * 0.2f;
            float cx = Math.max(side / 2, (w - h * 4 / 3) / 2 - side * 0.45f), cy = h * 0.82f;
            int cell = Math.max(1, (int) (side / ART.length));
            int left = Math.round(cx - cell * ART.length / 2f), top = Math.round(cy - cell * ART.length / 2f);
            Paint pixel = new Paint();
            for (int y = 0; y < ART.length; ++y) {
                for (int x = 0; x < ART[y].length(); ++x) {
                    int rgb = color(ART[y].charAt(x));
                    if (rgb < 0) continue;
                    pixel.setColor(0xE6000000 | rgb);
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
