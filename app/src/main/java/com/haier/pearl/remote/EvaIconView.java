package com.haier.pearl.remote;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * Pure Canvas crisp vector icons for EVA-01 buttons and mode badges.
 * 100% API 19 compatible (zero VectorDrawable or external library dependencies).
 */
public class EvaIconView extends View {

    public static final int ICON_SNOWFLAKE = 0;
    public static final int ICON_FLAME = 1;
    public static final int ICON_DROP = 2;
    public static final int ICON_FAN = 3;
    public static final int ICON_AUTO = 4;
    public static final int ICON_BOLT = 5;
    public static final int ICON_SWING_V = 6;
    public static final int ICON_SWING_H = 7;
    public static final int ICON_MOON = 8;
    public static final int ICON_SPARKLES = 9;
    public static final int ICON_TIMER = 10;
    public static final int ICON_BULB = 11;
    public static final int ICON_POWER = 12;

    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();

    private int iconType = ICON_SNOWFLAKE;
    private int iconColor = 0xFF9E93BA;

    public EvaIconView(Context context) {
        super(context);
        init();
    }

    public EvaIconView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public EvaIconView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float d = getResources().getDisplayMetrics().density;
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(1.8f * d);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);

        fillPaint.setStyle(Paint.Style.FILL);
    }

    public void setIcon(int iconType, int color) {
        this.iconType = iconType;
        this.iconColor = color;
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
        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float r = Math.min(w, h) * 0.38f;
        float d = getResources().getDisplayMetrics().density;

        strokePaint.setColor(iconColor);
        strokePaint.setStrokeWidth((iconType == ICON_POWER ? 2.2f : 1.7f) * d);
        fillPaint.setColor(iconColor);

        switch (iconType) {
            case ICON_SNOWFLAKE:
                drawSnowflake(canvas, cx, cy, r);
                break;
            case ICON_FLAME:
                drawFlame(canvas, cx, cy, r);
                break;
            case ICON_DROP:
                drawDrop(canvas, cx, cy, r);
                break;
            case ICON_FAN:
                drawFan(canvas, cx, cy, r);
                break;
            case ICON_AUTO:
                drawAuto(canvas, cx, cy, r);
                break;
            case ICON_BOLT:
                drawBolt(canvas, cx, cy, r);
                break;
            case ICON_SWING_V:
                drawSwingV(canvas, cx, cy, r);
                break;
            case ICON_SWING_H:
                drawSwingH(canvas, cx, cy, r);
                break;
            case ICON_MOON:
                drawMoon(canvas, cx, cy, r);
                break;
            case ICON_SPARKLES:
                drawSparkles(canvas, cx, cy, r);
                break;
            case ICON_TIMER:
                drawTimer(canvas, cx, cy, r);
                break;
            case ICON_BULB:
                drawBulb(canvas, cx, cy, r);
                break;
            case ICON_POWER:
                drawPower(canvas, cx, cy, r);
                break;
            default:
                break;
        }
    }

    private void drawSnowflake(Canvas c, float cx, float cy, float r) {
        for (int i = 0; i < 3; i++) {
            double ang = Math.toRadians(i * 60.0);
            float dx = (float) (Math.cos(ang) * r);
            float dy = (float) (Math.sin(ang) * r);
            c.drawLine(cx - dx, cy - dy, cx + dx, cy + dy, strokePaint);
        }
        for (int i = 0; i < 6; i++) {
            double ang = Math.toRadians(i * 60.0);
            float bx = cx + (float) (Math.cos(ang) * r * 0.62f);
            float by = cy + (float) (Math.sin(ang) * r * 0.62f);
            double a1 = ang + Math.toRadians(45);
            double a2 = ang - Math.toRadians(45);
            float t = r * 0.28f;
            c.drawLine(bx, by, bx + (float) (Math.cos(a1) * t), by + (float) (Math.sin(a1) * t), strokePaint);
            c.drawLine(bx, by, bx + (float) (Math.cos(a2) * t), by + (float) (Math.sin(a2) * t), strokePaint);
        }
    }

    private void drawFlame(Canvas c, float cx, float cy, float r) {
        path.reset();
        path.moveTo(cx, cy - r);
        path.quadTo(cx + r * 0.9f, cy, cx + r * 0.55f, cy + r * 0.72f);
        path.quadTo(cx, cy + r * 1.1f, cx - r * 0.55f, cy + r * 0.72f);
        path.quadTo(cx - r * 0.9f, cy, cx, cy - r);
        path.close();
        c.drawPath(path, strokePaint);
    }

    private void drawDrop(Canvas c, float cx, float cy, float r) {
        path.reset();
        path.moveTo(cx, cy - r);
        path.quadTo(cx + r * 0.95f, cy + r * 0.2f, cx, cy + r);
        path.quadTo(cx - r * 0.95f, cy + r * 0.2f, cx, cy - r);
        path.close();
        c.drawPath(path, strokePaint);
    }

    private void drawFan(Canvas c, float cx, float cy, float r) {
        c.drawCircle(cx, cy, r * 0.20f, strokePaint);
        for (int i = 0; i < 3; i++) {
            double a = Math.toRadians(i * 120.0 - 90.0);
            float bx = cx + (float) (Math.cos(a) * r * 0.55f);
            float by = cy + (float) (Math.sin(a) * r * 0.55f);
            c.drawCircle(bx, by, r * 0.34f, strokePaint);
        }
    }

    private void drawAuto(Canvas c, float cx, float cy, float r) {
        rect.set(cx - r * 0.85f, cy - r * 0.85f, cx + r * 0.85f, cy + r * 0.85f);
        c.drawArc(rect, -60, 260, false, strokePaint);
        float ax = cx + r * 0.45f;
        float ay = cy - r * 0.78f;
        c.drawLine(ax, ay, ax - r * 0.35f, ay - r * 0.05f, strokePaint);
        c.drawLine(ax, ay, ax + r * 0.05f, ay + r * 0.35f, strokePaint);
    }

    private void drawBolt(Canvas c, float cx, float cy, float r) {
        path.reset();
        path.moveTo(cx + r * 0.15f, cy - r);
        path.lineTo(cx - r * 0.55f, cy + r * 0.1f);
        path.lineTo(cx + r * 0.05f, cy + r * 0.1f);
        path.lineTo(cx - r * 0.15f, cy + r);
        path.lineTo(cx + r * 0.55f, cy - r * 0.1f);
        path.lineTo(cx - r * 0.05f, cy - r * 0.1f);
        path.close();
        c.drawPath(path, strokePaint);
    }

    private void drawSwingV(Canvas c, float cx, float cy, float r) {
        c.drawLine(cx, cy - r * 0.85f, cx, cy + r * 0.85f, strokePaint);
        c.drawLine(cx, cy - r * 0.85f, cx - r * 0.35f, cy - r * 0.45f, strokePaint);
        c.drawLine(cx, cy - r * 0.85f, cx + r * 0.35f, cy - r * 0.45f, strokePaint);
        c.drawLine(cx, cy + r * 0.85f, cx - r * 0.35f, cy + r * 0.45f, strokePaint);
        c.drawLine(cx, cy + r * 0.85f, cx + r * 0.35f, cy + r * 0.45f, strokePaint);
    }

    private void drawSwingH(Canvas c, float cx, float cy, float r) {
        c.drawLine(cx - r * 0.85f, cy, cx + r * 0.85f, cy, strokePaint);
        c.drawLine(cx - r * 0.85f, cy, cx - r * 0.45f, cy - r * 0.35f, strokePaint);
        c.drawLine(cx - r * 0.85f, cy, cx - r * 0.45f, cy + r * 0.35f, strokePaint);
        c.drawLine(cx + r * 0.85f, cy, cx + r * 0.45f, cy - r * 0.35f, strokePaint);
        c.drawLine(cx + r * 0.85f, cy, cx + r * 0.45f, cy + r * 0.35f, strokePaint);
    }

    private void drawMoon(Canvas c, float cx, float cy, float r) {
        path.reset();
        rect.set(cx - r * 0.8f, cy - r * 0.8f, cx + r * 0.8f, cy + r * 0.8f);
        path.arcTo(rect, 35, 250, true);
        path.quadTo(cx - r * 0.15f, cy + r * 0.1f, cx + r * 0.65f, cy + r * 0.45f);
        c.drawPath(path, strokePaint);
    }

    private void drawSparkles(Canvas c, float cx, float cy, float r) {
        drawStar4(c, cx - r * 0.25f, cy - r * 0.2f, r * 0.55f);
        drawStar4(c, cx + r * 0.45f, cy + r * 0.4f, r * 0.35f);
    }

    private void drawStar4(Canvas c, float sx, float sy, float sr) {
        path.reset();
        path.moveTo(sx, sy - sr);
        path.quadTo(sx, sy, sx + sr, sy);
        path.quadTo(sx, sy, sx, sy + sr);
        path.quadTo(sx, sy, sx - sr, sy);
        path.quadTo(sx, sy, sx, sy - sr);
        path.close();
        c.drawPath(path, strokePaint);
    }

    private void drawTimer(Canvas c, float cx, float cy, float r) {
        c.drawCircle(cx, cy + r * 0.12f, r * 0.75f, strokePaint);
        c.drawLine(cx - r * 0.28f, cy - r * 0.9f, cx + r * 0.28f, cy - r * 0.9f, strokePaint);
        c.drawLine(cx, cy - r * 0.9f, cx, cy - r * 0.63f, strokePaint);
        c.drawLine(cx, cy + r * 0.12f, cx, cy - r * 0.30f, strokePaint);
        c.drawLine(cx, cy + r * 0.12f, cx + r * 0.34f, cy + r * 0.12f, strokePaint);
    }

    private void drawBulb(Canvas c, float cx, float cy, float r) {
        rect.set(cx - r * 0.55f, cy - r * 0.72f, cx + r * 0.55f, cy + r * 0.38f);
        c.drawArc(rect, 130, 280, false, strokePaint);
        c.drawLine(cx - r * 0.28f, cy + r * 0.32f, cx - r * 0.24f, cy + r * 0.62f, strokePaint);
        c.drawLine(cx + r * 0.28f, cy + r * 0.32f, cx + r * 0.24f, cy + r * 0.62f, strokePaint);
        c.drawLine(cx - r * 0.24f, cy + r * 0.62f, cx + r * 0.24f, cy + r * 0.62f, strokePaint);
        c.drawLine(cx - r * 0.18f, cy + r * 0.85f, cx + r * 0.18f, cy + r * 0.85f, strokePaint);
        // Rays
        c.drawLine(cx, cy - r * 1.05f, cx, cy - r * 0.9f, strokePaint);
        c.drawLine(cx - r * 0.88f, cy - r * 0.18f, cx - r * 0.72f, cy - r * 0.18f, strokePaint);
        c.drawLine(cx + r * 0.72f, cy - r * 0.18f, cx + r * 0.88f, cy - r * 0.18f, strokePaint);
    }

    private void drawPower(Canvas c, float cx, float cy, float r) {
        rect.set(cx - r * 0.82f, cy - r * 0.82f, cx + r * 0.82f, cy + r * 0.82f);
        c.drawArc(rect, -55, 290, false, strokePaint);
        c.drawLine(cx, cy - r * 0.98f, cx, cy - r * 0.05f, strokePaint);
    }
}
