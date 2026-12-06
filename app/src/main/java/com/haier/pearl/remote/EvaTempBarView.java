package com.haier.pearl.remote;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

/**
 * Draws the 15-segment horizontal EVA-01 temperature progress bar (16C..30C).
 */
public class EvaTempBarView extends View {

    private static final int SEGMENTS = 15;
    private final Paint litPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private int tempC = 24;
    private boolean power = true;

    public EvaTempBarView(Context context) {
        super(context);
        init();
    }

    public EvaTempBarView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public EvaTempBarView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        litPaint.setStyle(Paint.Style.FILL);
        litPaint.setColor(0xFFF4B829);

        dimPaint.setStyle(Paint.Style.FILL);
        dimPaint.setColor(0xFF4A3F5C);
    }

    public void setTemp(int tempC, boolean power) {
        this.tempC = tempC;
        this.power = power;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        float d = getResources().getDisplayMetrics().density;
        float gap = 2.5f * d;
        float segW = (w - gap * (SEGMENTS - 1)) / SEGMENTS;
        int litCount = power ? (tempC - HaierState.MIN_TEMP_C + 1) : 0;

        for (int i = 0; i < SEGMENTS; i++) {
            float left = i * (segW + gap);
            canvas.drawRect(left, 0, left + segW, h, (i < litCount) ? litPaint : dimPaint);
        }
    }
}
