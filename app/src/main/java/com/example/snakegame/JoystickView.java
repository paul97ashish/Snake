package com.example.snakegame;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class JoystickView extends View {

    private Paint outerCirclePaint;
    private Paint innerCirclePaint;
    private float centerX;
    private float centerY;
    private float outerRadius;
    private float innerRadius;
    private float innerCircleX;
    private float innerCircleY;

    private OnMoveListener onMoveListener;

    public interface OnMoveListener {
        void onMove(int angle, int strength);
    }

    public JoystickView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        outerCirclePaint = new Paint();
        outerCirclePaint.setColor(Color.LTGRAY);
        outerCirclePaint.setAlpha(128);

        innerCirclePaint = new Paint();
        innerCirclePaint.setColor(Color.DKGRAY);
        innerCirclePaint.setAlpha(200);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        centerX = w / 2f;
        centerY = h / 2f;
        outerRadius = Math.min(w, h) / 2f * 0.8f;
        innerRadius = outerRadius * 0.4f;
        innerCircleX = centerX;
        innerCircleY = centerY;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawCircle(centerX, centerY, outerRadius, outerCirclePaint);
        canvas.drawCircle(innerCircleX, innerCircleY, innerRadius, innerCirclePaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        double distance = Math.sqrt(Math.pow(x - centerX, 2) + Math.pow(y - centerY, 2));

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                if (distance <= outerRadius) {
                    innerCircleX = x;
                    innerCircleY = y;
                } else {
                    innerCircleX = (float) (centerX + (x - centerX) * outerRadius / distance);
                    innerCircleY = (float) (centerY + (y - centerY) * outerRadius / distance);
                }

                double angle = Math.toDegrees(Math.atan2(centerY - y, x - centerX));
                if (angle < 0) {
                    angle += 360;
                }
                int strength = (int) (distance / outerRadius * 100);
                if (onMoveListener != null) {
                    onMoveListener.onMove((int) angle, Math.min(strength, 100));
                }
                break;
            case MotionEvent.ACTION_UP:
                innerCircleX = centerX;
                innerCircleY = centerY;
                if (onMoveListener != null) {
                    onMoveListener.onMove(0, 0);
                }
                break;
        }
        invalidate();
        return true;
    }

    public void setOnMoveListener(OnMoveListener listener) {
        this.onMoveListener = listener;
    }
}
