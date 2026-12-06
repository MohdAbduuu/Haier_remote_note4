package com.haier.pearl.remote;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

/**
 * Draws the EVA-01 Hero Card geometric background: dark plum left field,
 * lightning-angled indigo divider, purple right field with subtle diagonal
 * EVA hatch lines, top-right telemetry ruler, outer border, and neon green
 * L-brackets at top-left and bottom-right.
 */
public class EvaHeroBgView extends View {

    private final Paint leftPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stripePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hatchPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bracketPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rulerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path rightPath = new Path();
    private final Path stripePath = new Path();

    public EvaHeroBgView(Context context) {
        super(context);
        init();
    }

    public EvaHeroBgView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public EvaHeroBgView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float d = getResources().getDisplayMetrics().density;

        leftPaint.setStyle(Paint.Style.FILL);
        leftPaint.setColor(0xFF1C152B);

        rightPaint.setStyle(Paint.Style.FILL);
        rightPaint.setColor(0xFF4C225E);

        stripePaint.setStyle(Paint.Style.FILL);
        stripePaint.setColor(0xFF605EA8);

        hatchPaint.setStyle(Paint.Style.STROKE);
        hatchPaint.setStrokeWidth(1.5f * d);
        hatchPaint.setColor(0x28120F1B);

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1f * d);
        borderPaint.setColor(0xFF5B4F78);

        bracketPaint.setStyle(Paint.Style.STROKE);
        bracketPaint.setStrokeWidth(2.2f * d);
        bracketPaint.setColor(0xFF9FE855);

        rulerPaint.setStyle(Paint.Style.STROKE);
        rulerPaint.setStrokeWidth(1.2f * d);
        rulerPaint.setColor(0x88B8A8D8);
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

        // 1. Dark plum base fill
        canvas.drawRect(0, 0, w, h, leftPaint);

        // 2. Lightning-angled EVA divider coordinates (matching reference mockup)
        float xTop = w * 0.62f;
        float xMid1 = w * 0.45f;
        float yMid1 = h * 0.68f;
        float xMid2 = w * 0.54f;
        float yMid2 = h * 0.68f;
        float xBot = w * 0.49f;
        float sw = 6f * d; // indigo accent stripe thickness

        // Indigo edge stripe along the zigzag
        stripePath.reset();
        stripePath.moveTo(xTop, 0);
        stripePath.lineTo(xTop + sw, 0);
        stripePath.lineTo(xMid1 + sw, yMid1);
        stripePath.lineTo(xMid2 + sw, yMid2);
        stripePath.lineTo(xBot + sw, h);
        stripePath.lineTo(xBot, h);
        stripePath.lineTo(xMid2 - sw * 0.25f, yMid2 + sw * 0.35f);
        stripePath.lineTo(xMid1 - sw * 0.25f, yMid1 + sw * 0.35f);
        stripePath.close();

        // Purple right field polygon
        rightPath.reset();
        rightPath.moveTo(xTop + sw, 0);
        rightPath.lineTo(w, 0);
        rightPath.lineTo(w, h);
        rightPath.lineTo(xBot + sw, h);
        rightPath.lineTo(xMid2 + sw, yMid2);
        rightPath.lineTo(xMid1 + sw, yMid1);
        rightPath.close();

        canvas.drawPath(stripePath, stripePaint);
        canvas.drawPath(rightPath, rightPaint);

        // 3. Subtle diagonal hatch lines clipped inside the purple right panel
        canvas.save();
        canvas.clipPath(rightPath);
        float step = 12f * d;
        for (float x = xMid1 - h; x < w + h; x += step) {
            canvas.drawLine(x, h, x + h * 0.42f, 0, hatchPaint);
        }
        canvas.restore();

        // 4. Vertical EVA ruler scale along top-right
        float rx = w - 12f * d;
        float ryTop = 14f * d;
        float ryBot = 58f * d;
        canvas.drawLine(rx, ryTop, rx, ryBot, rulerPaint);
        for (int i = 0; i <= 4; i++) {
            float ty = ryTop + ((ryBot - ryTop) * i / 4f);
            float tLen = (i == 0 || i == 4) ? 7f * d : 4.5f * d;
            canvas.drawLine(rx - tLen, ty, rx, ty, rulerPaint);
        }

        // 5. Outer subtle border
        float halfB = 0.5f * d;
        canvas.drawRect(halfB, halfB, w - halfB, h - halfB, borderPaint);

        // 6. Bright EVA Green corner L-brackets (top-left & bottom-right)
        float b = 1.1f * d;
        float len = 18f * d;
        // Top-left
        canvas.drawLine(b, b, b + len, b, bracketPaint);
        canvas.drawLine(b, b, b, b + len, bracketPaint);
        // Bottom-right
        canvas.drawLine(w - b, h - b, w - b - len, h - b, bracketPaint);
        canvas.drawLine(w - b, h - b, w - b, h - b - len, bracketPaint);
    }
}
