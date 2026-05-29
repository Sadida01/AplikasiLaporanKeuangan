package com.example.gradle;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import java.util.*;

public class GrafikLingkaranView extends View {

    LinkedHashMap<String, Long> data;
    int[] colors = {
            0xFFEF4444, 0xFFF97316, 0xFFEAB308, 0xFF22C55E,
            0xFF3B82F6, 0xFF8B5CF6, 0xFFEC4899, 0xFF14B8A6
    };

    Paint paintSlice = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint paintText = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint paintCenter = new Paint(Paint.ANTI_ALIAS_FLAG);

    public GrafikLingkaranView(Context c, AttributeSet a) {
        super(c, a);
        paintText.setColor(0xFFFFFFFF);
        paintText.setTextSize(26f);
        paintText.setTextAlign(Paint.Align.CENTER);
        paintCenter.setColor(0xFF1E293B);
    }

    public void setData(LinkedHashMap<String, Long> data) {
        this.data = data;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (data == null || data.isEmpty()) return;

        int w = getWidth(), h = getHeight();
        int chartH = (int)(h * 0.72f);
        float cx = w / 2f, cy = chartH / 2f;
        float radius = Math.min(cx, cy) - 20;

        long total = 0;
        for (long v : data.values()) total += v;
        if (total == 0) return;

        float startAngle = -90f;
        int idx = 0;

        List<String> keys = new ArrayList<>(data.keySet());
        for (String key : keys) {
            long val = data.get(key);
            float sweep = (float) val / total * 360f;

            paintSlice.setColor(colors[idx % colors.length]);
            canvas.drawArc(cx - radius, cy - radius, cx + radius, cy + radius,
                    startAngle, sweep, true, paintSlice);

            startAngle += sweep;
            idx++;
        }

        // Lubang tengah (donut)
        canvas.drawCircle(cx, cy, radius * 0.55f, paintCenter);

        // Legend
        Paint paintLegend = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintLegend.setTextSize(24f);
        int legendY = chartH + 20;
        int col = 0;
        idx = 0;
        for (String key : keys) {
            paintLegend.setColor(colors[idx % colors.length]);
            int lx = (col % 2 == 0) ? 20 : w / 2 + 10;
            canvas.drawRect(lx, legendY, lx + 18, legendY + 18, paintLegend);
            paintLegend.setColor(0xFF94A3B8);
            int pct = (int)((float) data.get(key) / total * 100);
            canvas.drawText(key + " " + pct + "%", lx + 22, legendY + 15, paintLegend);
            if (col % 2 == 1) legendY += 28;
            col++;
            idx++;
        }
    }
}