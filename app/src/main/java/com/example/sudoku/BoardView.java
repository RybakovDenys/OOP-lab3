package com.example.sudoku;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.AttrRes;
import androidx.annotation.Nullable;
import androidx.core.graphics.ColorUtils;
import com.example.sudoku.model.Grid;
import com.example.sudoku.model.SudokuGame;
import com.google.android.material.color.MaterialColors;
import java.util.Collections;
import java.util.Set;

public class BoardView extends View {
    public interface OnCellSelectedListener {
        void onCellSelected(int index);
    }

    private static final float MAX_SIZE_DP = 560f;

    private final Paint fillPaint = new Paint();
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private SudokuGame game;
    private int selected = -1;
    private Set<Integer> conflicts = Collections.emptySet();
    private Set<Integer> mistakes = Collections.emptySet();
    private OnCellSelectedListener listener;

    public BoardView(Context context) {
        this(context, null);
    }

    public BoardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        textPaint.setTextAlign(Paint.Align.CENTER);
        linePaint.setStyle(Paint.Style.STROKE);
    }

    public void setOnCellSelectedListener(OnCellSelectedListener listener) {
        this.listener = listener;
    }

    public void setState(SudokuGame game, int selected, Set<Integer> conflicts,
                         Set<Integer> mistakes) {
        this.game = game;
        this.selected = selected;
        this.conflicts = conflicts;
        this.mistakes = mistakes;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int size = width;
        if (MeasureSpec.getMode(heightSpec) != MeasureSpec.UNSPECIFIED) {
            size = Math.min(size, MeasureSpec.getSize(heightSpec));
        }
        size = Math.min(size, (int) (MAX_SIZE_DP * getResources().getDisplayMetrics().density));
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (game == null) {
            return;
        }
        float cell = getWidth() / (float) Grid.SIZE;
        int onSurface = color(com.google.android.material.R.attr.colorOnSurface, Color.BLACK);
        int primary = color(com.google.android.material.R.attr.colorPrimary, Color.BLUE);
        int error = color(com.google.android.material.R.attr.colorError, Color.RED);

        drawBackgrounds(canvas, cell, primary, error);
        drawGrid(canvas, cell, onSurface);
        drawDigits(canvas, cell, onSurface, primary, error);
    }

    private void drawBackgrounds(Canvas canvas, float cell, int primary, int error) {
        fillPaint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < Grid.CELLS; i++) {
            int tint = 0;
            if (mistakes.contains(i)) {
                tint = ColorUtils.setAlphaComponent(error, 70);
            } else if (i == selected) {
                tint = ColorUtils.setAlphaComponent(primary, 90);
            } else if (selected >= 0 && Grid.sharesUnit(selected, i)) {
                tint = ColorUtils.setAlphaComponent(primary, 30);
            }
            if (tint != 0) {
                fillPaint.setColor(tint);
                float left = Grid.col(i) * cell;
                float top = Grid.row(i) * cell;
                canvas.drawRect(left, top, left + cell, top + cell, fillPaint);
            }
        }
    }

    private void drawGrid(Canvas canvas, float cell, int lineColor) {
        float density = getResources().getDisplayMetrics().density;
        linePaint.setColor(lineColor);
        float total = cell * Grid.SIZE;
        for (int i = 0; i <= Grid.SIZE; i++) {
            boolean thick = i % Grid.BOX == 0;
            linePaint.setStrokeWidth((thick ? 2.5f : 0.8f) * density);
            float pos = i * cell;
            canvas.drawLine(pos, 0, pos, total, linePaint);
            canvas.drawLine(0, pos, total, pos, linePaint);
        }
    }

    private void drawDigits(Canvas canvas, float cell, int onSurface, int primary, int error) {
        textPaint.setTextSize(cell * 0.6f);
        float baseline = (textPaint.descent() + textPaint.ascent()) / 2f;
        for (int i = 0; i < Grid.CELLS; i++) {
            int value = game.get(i);
            if (value == 0) {
                continue;
            }
            if (game.isGiven(i)) {
                textPaint.setTypeface(Typeface.DEFAULT_BOLD);
                textPaint.setColor(onSurface);
            } else {
                textPaint.setTypeface(Typeface.DEFAULT);
                textPaint.setColor(conflicts.contains(i) ? error : primary);
            }
            float x = Grid.col(i) * cell + cell / 2f;
            float y = Grid.row(i) * cell + cell / 2f - baseline;
            canvas.drawText(String.valueOf(value), x, y, textPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            return true;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            float cell = getWidth() / (float) Grid.SIZE;
            int col = (int) (event.getX() / cell);
            int row = (int) (event.getY() / cell);
            if (col >= 0 && col < Grid.SIZE && row >= 0 && row < Grid.SIZE && listener != null) {
                listener.onCellSelected(row * Grid.SIZE + col);
            }
            performClick();
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private int color(@AttrRes int attr, int fallback) {
        return MaterialColors.getColor(this, attr, fallback);
    }
}
