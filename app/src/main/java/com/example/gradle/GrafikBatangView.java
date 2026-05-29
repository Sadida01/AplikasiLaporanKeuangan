package com.example.gradle;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import java.util.List;

public class GrafikBatangView extends View {

    List<String> labels;
    List<Long> pemasukan, pengeluaran;

    Paint paintPemasukan = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint paintPengeluaran = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint paintText = new Paint(Paint.ANTI_ALIAS_FLAG);
    Paint paintGrid = new Paint(Paint.ANTI_ALIAS_FLAG);

    public GrafikBatangView(Context c, AttributeSet a) {
        super(c, a);
        paintPemasukan.setColor(0xFF10B981);
        paintPengeluaran.setColor(0xFFEF4444);
        paintText.setColor(0xFF94A3B8);
        paintText.setTextSize(28f);
        paintText.setTextAlign(Paint.Align.CENTER);
        paintGrid.setColor(0x22FFFFFF);
        paintGrid.setStrokeWidth(1f);
    }

    public void setData(List<String> labels, List<Long> pemasukan, List<Long> pengeluaran) {
        this.labels = labels;
        this.pemasukan = pemasukan;
        this.pengeluaran = pengeluaran;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (labels == null || labels.isEmpty()) return;

        int w = getWidth();
        int h = getHeight();
        int paddingLeft = 20, paddingRight = 20;
        int paddingTop = 20, paddingBottom = 50;
        int chartH = h - paddingTop - paddingBottom;
        int n = labels.size();

        long maxVal = 1;
        for (int i = 0; i < n; i++) {
            maxVal = Math.max(maxVal, pemasukan.get(i));
            maxVal = Math.max(maxVal, pengeluaran.get(i));
        }

        // Grid lines
        for (int g = 0; g <= 4; g++) {
            float y = paddingTop + chartH - (chartH * g / 4f);
            canvas.drawLine(paddingLeft, y, w - paddingRight, y, paintGrid);
        }

        float groupW = (float)(w - paddingLeft - paddingRight) / n;
        float barW = groupW * 0.3f;

        for (int i = 0; i < n; i++) {
            float groupX = paddingLeft + i * groupW;

            // Bar pemasukan
            float hp = (float) pemasukan.get(i) / maxVal * chartH;
            float left1 = groupX + groupW * 0.1f;
            float right1 = left1 + barW;
            float top1 = paddingTop + chartH - hp;
            canvas.drawRoundRect(left1, top1, right1, paddingTop + chartH, 8, 8, paintPemasukan);

            // Bar pengeluaran
            float he = (float) pengeluaran.get(i) / maxVal * chartH;
            float left2 = groupX + groupW * 0.5f;
            float right2 = left2 + barW;
            float top2 = paddingTop + chartH - he;
            canvas.drawRoundRect(left2, top2, right2, paddingTop + chartH, 8, 8, paintPengeluaran);

            // Label
            canvas.drawText(labels.get(i), groupX + groupW / 2, h - 10, paintText);
        }
    }
}