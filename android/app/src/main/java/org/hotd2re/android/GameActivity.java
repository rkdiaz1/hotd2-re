package org.hotd2re.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;

import org.libsdl.app.SDLActivity;

public class GameActivity extends SDLActivity {
    private static final int BONE = 0xEDE9DF, RED = 0x8F2026, BRASS = 0xD4A455, DARK = 0x101315;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (mLayout == null) return;  // SDL failed to load and is showing its own error
        // Picture only: touches pass through to the game, which treats this corner as reload.
        mLayout.addView(new ReloadIcon(this), new RelativeLayout.LayoutParams(-1, -1));
        float dp = getResources().getDisplayMetrics().density;
        RelativeLayout.LayoutParams top = new RelativeLayout.LayoutParams((int) (64 * dp), (int) (48 * dp));
        top.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        top.addRule(RelativeLayout.CENTER_HORIZONTAL);
        top.topMargin = (int) (6 * dp);
        mLayout.addView(new PauseButton(this), top);
    }

    private static Paint paint(int rgb, int alpha) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(alpha << 24 | rgb);
        return p;
    }

    private static final class PauseButton extends View {
        PauseButton(Context context) {
            super(context);
            setContentDescription("Pausar");
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            for (float x : new float[] { 0.34f, 0.56f }) {
                RectF bar = new RectF(w * x, h * 0.2f, w * (x + 0.1f), h * 0.8f);
                canvas.drawRoundRect(bar, w * 0.025f, w * 0.025f, paint(BONE, 130));
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                SDLActivity.onNativeKeyDown(KeyEvent.KEYCODE_ESCAPE);
                SDLActivity.onNativeKeyUp(KeyEvent.KEYCODE_ESCAPE);
            }
            return true;  // consumed: pausing must not also fire a shot
        }
    }

    /** Three shells inside two chasing arrows, in the menus' colours. */
    private static final class ReloadIcon extends View {
        ReloadIcon(Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float side = getHeight() * 0.22f, r = side * 0.38f;
            canvas.save();
            canvas.translate(side / 2, getHeight() - side / 2);
            canvas.drawCircle(0, 0, side * 0.45f, paint(DARK, 110));

            Paint ring = paint(BONE, 170);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(side * 0.045f);
            for (int turn = 0; turn < 2; ++turn) {
                canvas.drawArc(new RectF(-r, -r, r, r), 20, 130, false, ring);
                Path head = new Path();  // at the end of the arc, pointing clockwise
                head.moveTo(-r * 1.22f, r * 0.52f);
                head.lineTo(-r * 0.74f, r * 0.42f);
                head.lineTo(-r * 0.76f, r * 0.91f);
                head.close();
                canvas.drawPath(head, paint(BONE, 170));
                canvas.rotate(180);
            }

            float width = side * 0.11f;
            for (int i = -1; i <= 1; ++i) {
                float x = i * side * 0.15f - width / 2;
                canvas.drawRoundRect(new RectF(x, -side * 0.21f, x + width, side * 0.12f), width / 2, width / 2, paint(RED, 220));
                canvas.drawRect(x, -side * 0.12f, x + width, side * 0.12f, paint(RED, 220));
                canvas.drawRect(x, side * 0.12f, x + width, side * 0.2f, paint(BRASS, 220));
            }
            canvas.restore();
        }
    }

    @Override
    protected String[] getLibraries() {
        return new String[] { "SDL3", "main" };
    }

    @Override
    protected String[] getArguments() {
        return new String[] { "game", "--renderer", "sdlgpu", "--input", "touch", "--audio", "--no-update-check", "--trace" };
    }
}
