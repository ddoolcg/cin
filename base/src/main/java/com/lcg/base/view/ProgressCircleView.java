/*
 * File Name: MarketProgressArc.java
 * History:
 * Created by wangyl on 2013-11-1
 */
package com.lcg.base.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;

import com.lcg.mylibrary.utils.UIUtils;

public class ProgressCircleView extends View {
    //
    private final static int progressColor = 0xFFFF8800;
    private final static int bgColor = 0xFFF8F8F8;
    //
    private final static int START_PROGRESS = -90;
    private static final int SET_PROGRESS_END_TIME = 1000;
    private static final float RATIO = 360f;

    private int mDrawableForegroudResId;
    private Drawable mDrawableForegroud;// 图片
    private RectF mArcRect;// 用于画圆形的区域
    private Paint mPaint, mTextPaint;// 用户画进度条的画笔
    private boolean mUserCenter = false;
    private OnProgressChangeListener mProgressChangeListener;// 进度改变的监听
    private float mStartProgress;// 动画的起始进度
    private float mCurrentProgress;// 当前进度
    private float mEndProgress;// 目标进度
    private long mStartTime, mEndTime;
    private int mStrokeWidth;

    public ProgressCircleView(Context context) {
        super(context);
        init();
    }

    public ProgressCircleView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ProgressCircleView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    private void init() {
        mStrokeWidth = UIUtils.dip2px(12);

        mPaint = new Paint();
        mPaint.setAntiAlias(true);
        mPaint.setStyle(Paint.Style.STROKE);
        mPaint.setStrokeWidth(mStrokeWidth);
        mPaint.setColor(progressColor);
        mTextPaint = new Paint();
        mTextPaint.setAntiAlias(true);
        mTextPaint.setColor(progressColor);
        mArcRect = new RectF();
    }

    public void setProgressChangeListener(OnProgressChangeListener listener) {
        mProgressChangeListener = listener;
    }

    public void setForegroundResource(int resId) {
        if (mDrawableForegroudResId == resId) {
            return;
        }
        mDrawableForegroudResId = resId;
        mDrawableForegroud = getContext().getResources().getDrawable(
                mDrawableForegroudResId);
        invalidateSafe();
    }

    /**
     * 设置进度条的颜色
     */
    public void setProgressColor(int progressColor) {
        mPaint.setColor(progressColor);
    }

    /**
     * 设置文字颜色
     */
    public void setTextColor(int progressColor) {
        mTextPaint.setColor(progressColor);
    }

    /**
     * 设置进度，第二个参数是否采用平滑进度
     */
    public void setProgress(float progress, boolean smooth) {
        mEndProgress = progress;
        if (mEndProgress == 0) {
            mCurrentProgress = 0;
        }
        mStartProgress = mCurrentProgress;
        mStartTime = System.currentTimeMillis();
        if (smooth) {
            mEndTime = SET_PROGRESS_END_TIME;
        } else {
            mEndTime = 0;
        }
        invalidateSafe();
    }

    private void invalidateSafe() {
        if (UIUtils.getMainThreadId() == Thread.currentThread().getId()) {
            postInvalidate();
        } else {
            invalidate();
        }
    }

    /**
     * 测量
     */
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width;
        int height;

        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);

        if (widthMode == MeasureSpec.EXACTLY) {// 如果是精确的
            width = widthSize;
        } else {// 采用图片的大小
            width = mDrawableForegroud == null ? 0 : mDrawableForegroud
                    .getIntrinsicWidth();
            if (widthMode == MeasureSpec.AT_MOST) {
                width = Math.min(width, widthSize);
            }
        }

        if (heightMode == MeasureSpec.EXACTLY) {// 如果是精确的
            height = heightSize;
        } else {// 采用图片的大小
            height = mDrawableForegroud == null ? 0 : mDrawableForegroud
                    .getIntrinsicHeight();
            if (heightMode == MeasureSpec.AT_MOST) {
                height = Math.min(height, heightSize);
            }
        }
        // 计算出进度条的区域
        int i = mStrokeWidth / 2 + 1;
        mArcRect.left = i;
        mArcRect.top = i;
        mArcRect.right = width - i;
        mArcRect.bottom = height - i;
        mTextPaint.setTextSize(width / 5f);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (mDrawableForegroud != null) {// 先把图片画出来
            mDrawableForegroud.setBounds(0, 0, getMeasuredWidth(),
                    getMeasuredHeight());
            mDrawableForegroud.draw(canvas);
        } else {
            int color = mPaint.getColor();
            mPaint.setColor(bgColor);
            canvas.drawArc(mArcRect, START_PROGRESS, 360, mUserCenter, mPaint);
            mPaint.setColor(color);
        }
        // 再画进度
        drawArc(canvas);
    }

    protected void drawArc(Canvas canvas) {
        float factor;
        long currentTime = System.currentTimeMillis();
        if (mEndProgress == 100 || mEndTime <= 0) {
            factor = 1;
        } else {
            if (currentTime - mStartTime < 0) {
                factor = 0;
            } else if (currentTime - mStartTime > mEndTime) {
                factor = 1;
            } else {
                factor = (currentTime - mStartTime) / (float) mEndTime;
            }
        }
        mCurrentProgress = mStartProgress + factor
                * (mEndProgress - mStartProgress);
        float mSweep = mCurrentProgress * RATIO / 100;
        canvas.drawArc(mArcRect, START_PROGRESS, mSweep, mUserCenter, mPaint);
        String text;
        if (mCurrentProgress == 100) {
            text = "完成";
        } else {
            text = (int) mCurrentProgress + "%";
        }
        if (mCurrentProgress > 9) {
            canvas.drawText(text, mArcRect.centerX() - mArcRect.width() / 5,
                    mArcRect.centerY() + mArcRect.width() / 9, mTextPaint);
        } else {
            canvas.drawText(text, mArcRect.centerX() - mArcRect.width() / 7,
                    mArcRect.centerY() + mArcRect.width() / 9, mTextPaint);
        }
        if (factor != 1) {
            invalidate();
        }
        if (mCurrentProgress > 0) {
            notifyProgressChanged(mCurrentProgress);
        }
    }

    private void notifyProgressChanged(float currentProgress) {
        if (mProgressChangeListener != null) {
            mProgressChangeListener.onProgressChange(currentProgress);
        }
    }

    public interface OnProgressChangeListener {

        public void onProgressChange(float smoothProgress);
    }
}
