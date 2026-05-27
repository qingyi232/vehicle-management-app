package com.vehicle.recognition.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * 简易饼图控件 - 展示识别类型分布
 */
public class PieChartView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final List<PieSlice> slices = new ArrayList<>();

    private static final int[] COLORS = {
            Color.parseColor("#4CAF50"),  // 绿
            Color.parseColor("#2196F3"),  // 蓝
            Color.parseColor("#FF9800"),  // 橙
            Color.parseColor("#9C27B0"),  // 紫
    };

    public PieChartView(Context context) {
        super(context);
        init();
    }

    public PieChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PieChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        textPaint.setColor(Color.parseColor("#333333"));
        textPaint.setTextSize(32f);
    }

    public void setData(String[] labels, int[] values) {
        slices.clear();
        int total = 0;
        for (int v : values) total += v;
        if (total == 0) {
            invalidate();
            return;
        }
        for (int i = 0; i < labels.length; i++) {
            float angle = (float) values[i] / total * 360f;
            slices.add(new PieSlice(labels[i], values[i], angle, COLORS[i % COLORS.length]));
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (slices.isEmpty()) return;

        int w = getWidth();
        int h = getHeight();
        float chartSize = Math.min(w * 0.5f, h * 0.8f);
        float cx = chartSize / 2 + 20;
        float cy = h / 2f;
        float radius = chartSize / 2 - 10;

        oval.set(cx - radius, cy - radius, cx + radius, cy + radius);

        float startAngle = -90;
        for (PieSlice slice : slices) {
            paint.setColor(slice.color);
            canvas.drawArc(oval, startAngle, slice.angle, true, paint);
            startAngle += slice.angle;
        }

        // 图例
        float legendX = cx + radius + 30;
        float legendY = cy - (slices.size() * 40f) / 2f + 20;
        for (PieSlice slice : slices) {
            paint.setColor(slice.color);
            canvas.drawRect(legendX, legendY - 12, legendX + 24, legendY + 12, paint);
            textPaint.setTextSize(28f);
            canvas.drawText(slice.label + " " + slice.value, legendX + 32, legendY + 8, textPaint);
            legendY += 44;
        }
    }

    private static class PieSlice {
        String label;
        int value;
        float angle;
        int color;

        PieSlice(String label, int value, float angle, int color) {
            this.label = label;
            this.value = value;
            this.angle = angle;
            this.color = color;
        }
    }
}
