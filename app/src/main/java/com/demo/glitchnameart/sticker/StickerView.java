package com.demo.glitchnameart.sticker;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.MotionEvent;
import android.widget.ImageView;

import androidx.core.view.MotionEventCompat;

import com.demo.glitchnameart.R;


public class StickerView extends ImageView {
    private static final float BITMAP_SCALE = 0.7f;
    private static final String TAG = "StickerView";
    private final float pointerLimitDis;
    private final float pointerZoomCoeff;
    private final long stickerId;
    private float MAX_SCALE;
    private float MIN_SCALE;
    private Bitmap deleteBitmap;
    private int deleteBitmapHeight;
    private int deleteBitmapWidth;
    private DisplayMetrics dm;
    private Rect dst_delete;
    private Rect dst_flipV;
    private Rect dst_resize;
    private Rect dst_top;
    private Bitmap flipVBitmap;
    private int flipVBitmapHeight;
    private int flipVBitmapWidth;
    private double halfDiagonalLength;
    private boolean isHorizonMirror;
    private boolean isInEdit;
    private boolean isInResize;
    private boolean isInSide;
    private boolean isPointerDown;
    private float lastLength;
    private float lastRotateDegree;
    private float lastX;
    private float lastY;
    private Paint localPaint;
    private Bitmap mBitmap;
    private int mScreenHeight;
    private int mScreenwidth;
    private Matrix matrix;
    private PointF mid;
    private float oldDis;
    private OperationListener operationListener;
    private float oringinWidth;
    private Bitmap resizeBitmap;
    private int resizeBitmapHeight;
    private int resizeBitmapWidth;
    private Bitmap topBitmap;
    private int topBitmapHeight;
    private int topBitmapWidth;


    public StickerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mid = new PointF();
        this.isPointerDown = false;
        this.pointerLimitDis = 20.0f;
        this.pointerZoomCoeff = 0.09f;
        this.isInResize = false;
        this.matrix = new Matrix();
        this.isInEdit = true;
        this.MIN_SCALE = 0.5f;
        this.MAX_SCALE = 1.2f;
        this.oringinWidth = 0.0f;
        this.isHorizonMirror = false;
        this.stickerId = 0L;
        init();
    }

    public StickerView(Context context) {
        super(context);
        this.mid = new PointF();
        this.isPointerDown = false;
        this.pointerLimitDis = 20.0f;
        this.pointerZoomCoeff = 0.09f;
        this.isInResize = false;
        this.matrix = new Matrix();
        this.isInEdit = true;
        this.MIN_SCALE = 0.5f;
        this.MAX_SCALE = 1.2f;
        this.oringinWidth = 0.0f;
        this.isHorizonMirror = false;
        this.stickerId = 0L;
        init();
    }

    public StickerView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mid = new PointF();
        this.isPointerDown = false;
        this.pointerLimitDis = 20.0f;
        this.pointerZoomCoeff = 0.09f;
        this.isInResize = false;
        this.matrix = new Matrix();
        this.isInEdit = true;
        this.MIN_SCALE = 0.5f;
        this.MAX_SCALE = 1.2f;
        this.oringinWidth = 0.0f;
        this.isHorizonMirror = false;
        this.stickerId = 0L;
        init();
    }

    private void init() {
        this.dst_delete = new Rect();
        this.dst_resize = new Rect();
        this.dst_flipV = new Rect();
        this.dst_top = new Rect();
        this.localPaint = new Paint();
        this.localPaint.setColor(-1);
        this.localPaint.setAntiAlias(true);
        this.localPaint.setDither(true);
        this.localPaint.setStyle(Paint.Style.STROKE);
        this.localPaint.setStrokeWidth(2.0f);
        this.dm = getResources().getDisplayMetrics();
        this.mScreenwidth = this.dm.widthPixels;
        this.mScreenHeight = this.dm.heightPixels;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (this.mBitmap != null) {
            float[] arrayOfFloat = new float[9];
            this.matrix.getValues(arrayOfFloat);
            float f1 = (0.0f * arrayOfFloat[0]) + (0.0f * arrayOfFloat[1]) + arrayOfFloat[2];
            float f2 = (0.0f * arrayOfFloat[3]) + (0.0f * arrayOfFloat[4]) + arrayOfFloat[5];
            float f3 = (arrayOfFloat[0] * this.mBitmap.getWidth()) + (0.0f * arrayOfFloat[1]) + arrayOfFloat[2];
            float f4 = (arrayOfFloat[3] * this.mBitmap.getWidth()) + (0.0f * arrayOfFloat[4]) + arrayOfFloat[5];
            float f5 = (0.0f * arrayOfFloat[0]) + (arrayOfFloat[1] * this.mBitmap.getHeight()) + arrayOfFloat[2];
            float f6 = (0.0f * arrayOfFloat[3]) + (arrayOfFloat[4] * this.mBitmap.getHeight()) + arrayOfFloat[5];
            float f7 = (arrayOfFloat[0] * this.mBitmap.getWidth()) + (arrayOfFloat[1] * this.mBitmap.getHeight()) + arrayOfFloat[2];
            float f8 = (arrayOfFloat[3] * this.mBitmap.getWidth()) + (arrayOfFloat[4] * this.mBitmap.getHeight()) + arrayOfFloat[5];
            canvas.save();
            canvas.drawBitmap(this.mBitmap, this.matrix, null);
            this.dst_delete.left = (int) (f3 - (this.deleteBitmapWidth / 2));
            this.dst_delete.right = (int) ((this.deleteBitmapWidth / 2) + f3);
            this.dst_delete.top = (int) (f4 - (this.deleteBitmapHeight / 2));
            this.dst_delete.bottom = (int) ((this.deleteBitmapHeight / 2) + f4);
            this.dst_resize.left = (int) (f7 - (this.resizeBitmapWidth / 2));
            this.dst_resize.right = (int) ((this.resizeBitmapWidth / 2) + f7);
            this.dst_resize.top = (int) (f8 - (this.resizeBitmapHeight / 2));
            this.dst_resize.bottom = (int) ((this.resizeBitmapHeight / 2) + f8);
            this.dst_top.left = (int) (f1 - (this.flipVBitmapWidth / 2));
            this.dst_top.right = (int) ((this.flipVBitmapWidth / 2) + f1);
            this.dst_top.top = (int) (f2 - (this.flipVBitmapHeight / 2));
            this.dst_top.bottom = (int) ((this.flipVBitmapHeight / 2) + f2);
            this.dst_flipV.left = (int) (f5 - (this.topBitmapWidth / 2));
            this.dst_flipV.right = (int) ((this.topBitmapWidth / 2) + f5);
            this.dst_flipV.top = (int) (f6 - (this.topBitmapHeight / 2));
            this.dst_flipV.bottom = (int) ((this.topBitmapHeight / 2) + f6);
            if (this.isInEdit) {
                canvas.drawLine(f1, f2, f3, f4, this.localPaint);
                canvas.drawLine(f3, f4, f7, f8, this.localPaint);
                canvas.drawLine(f5, f6, f7, f8, this.localPaint);
                canvas.drawLine(f5, f6, f1, f2, this.localPaint);
                canvas.drawBitmap(this.deleteBitmap, (Rect) null, this.dst_delete, (Paint) null);
                canvas.drawBitmap(this.resizeBitmap, (Rect) null, this.dst_resize, (Paint) null);
                canvas.drawBitmap(this.flipVBitmap, (Rect) null, this.dst_flipV, (Paint) null);
            }
            canvas.restore();
        }
    }

    @Override
    public void setImageResource(int resId) {
        setBitmap(BitmapFactory.decodeResource(getResources(), resId));
    }

    public void SetStickBitmap(Bitmap bit) {
        setBitmap(bit);
    }

    public void setBitmap(Bitmap bitmap) {
        this.matrix.reset();
        this.mBitmap = bitmap;
        setDiagonalLength();
        initBitmaps();
        int w = this.mBitmap.getWidth();
        int h = this.mBitmap.getHeight();
        this.oringinWidth = w;
        float initScale = (this.MIN_SCALE + this.MAX_SCALE) / 4.0f;
        this.matrix.postScale(initScale, initScale, w / 2, h / 2);
        this.matrix.postTranslate((this.mScreenwidth / 2) - (w / 2), (this.mScreenwidth / 2) - (h / 2));
        invalidate();
    }

    private void setDiagonalLength() {
        this.halfDiagonalLength = Math.hypot(this.mBitmap.getWidth(), this.mBitmap.getHeight()) / 2.0d;
    }

    private void initBitmaps() {
        if (this.mBitmap.getWidth() >= this.mBitmap.getHeight()) {
            float minWidth = this.mScreenwidth / 8;
            if (this.mBitmap.getWidth() < minWidth) {
                this.MIN_SCALE = 1.0f;
            } else {
                this.MIN_SCALE = (1.0f * minWidth) / this.mBitmap.getWidth();
            }
            if (this.mBitmap.getWidth() > this.mScreenwidth) {
                this.MAX_SCALE = 1.0f;
            } else {
                this.MAX_SCALE = (this.mScreenwidth * 1.0f) / this.mBitmap.getWidth();
            }
        } else {
            float minHeight = this.mScreenwidth / 8;
            if (this.mBitmap.getHeight() < minHeight) {
                this.MIN_SCALE = 1.0f;
            } else {
                this.MIN_SCALE = (1.0f * minHeight) / this.mBitmap.getHeight();
            }
            if (this.mBitmap.getHeight() > this.mScreenwidth) {
                this.MAX_SCALE = 1.0f;
            } else {
                this.MAX_SCALE = (this.mScreenwidth * 1.0f) / this.mBitmap.getHeight();
            }
        }
        int w = (getResources().getDisplayMetrics().widthPixels * 102) / 1080;
        this.topBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.icon_delete);
        this.topBitmap = Bitmap.createScaledBitmap(this.topBitmap, w, w, true);
        this.deleteBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.icon_delete);
        this.deleteBitmap = Bitmap.createScaledBitmap(this.deleteBitmap, w, w, true);
        this.flipVBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.icon_flip);
        this.flipVBitmap = Bitmap.createScaledBitmap(this.flipVBitmap, w, w, true);
        this.resizeBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.icon_resize);
        this.resizeBitmap = Bitmap.createScaledBitmap(this.resizeBitmap, w, w, true);
        this.deleteBitmapWidth = (int) (this.deleteBitmap.getWidth() * BITMAP_SCALE);
        this.deleteBitmapHeight = (int) (this.deleteBitmap.getHeight() * BITMAP_SCALE);
        this.resizeBitmapWidth = (int) (this.resizeBitmap.getWidth() * BITMAP_SCALE);
        this.resizeBitmapHeight = (int) (this.resizeBitmap.getHeight() * BITMAP_SCALE);
        this.flipVBitmapWidth = (int) (this.flipVBitmap.getWidth() * BITMAP_SCALE);
        this.flipVBitmapHeight = (int) (this.flipVBitmap.getHeight() * BITMAP_SCALE);
        this.topBitmapWidth = (int) (this.topBitmap.getWidth() * BITMAP_SCALE);
        this.topBitmapHeight = (int) (this.topBitmap.getHeight() * BITMAP_SCALE);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float scale;
        int action = MotionEventCompat.getActionMasked(event);
        boolean handled = true;
        switch (action) {
            case 0:
                if (isInButton(event, this.dst_delete)) {
                    if (this.operationListener != null) {
                        this.operationListener.onDeleteClick();
                        break;
                    }
                } else if (isInResize(event)) {
                    this.isInResize = true;
                    this.lastRotateDegree = rotationToStartPoint(event);
                    midPointToStartPoint(event);
                    this.lastLength = diagonalLength(event);
                    break;
                } else if (isInButton(event, this.dst_flipV)) {
                    PointF localPointF = new PointF();
                    midDiagonalPoint(localPointF);
                    this.matrix.postScale(-1.0f, 1.0f, localPointF.x, localPointF.y);
                    this.isHorizonMirror = !this.isHorizonMirror;
                    invalidate();
                    break;
                } else if (!isInButton(event, this.dst_top)) {
                    if (isInBitmap(event)) {
                        this.isInSide = true;
                        this.lastX = event.getX(0);
                        this.lastY = event.getY(0);
                        break;
                    } else {
                        handled = false;
                        break;
                    }
                }
                break;
            case 1:
            case 3:
                this.isInResize = false;
                this.isInSide = false;
                this.isPointerDown = false;
                break;
            case 2:
                if (this.isPointerDown) {
                    float disNew = spacing(event);
                    if (disNew == 0.0f || disNew < 20.0f) {
                        scale = 1.0f;
                    } else {
                        scale = (((disNew / this.oldDis) - 1.0f) * 0.09f) + 1.0f;
                    }
                    float scaleTemp = (Math.abs(this.dst_flipV.left - this.dst_resize.left) * scale) / this.oringinWidth;
                    if ((scaleTemp <= this.MIN_SCALE && scale < 1.0f) || (scaleTemp >= this.MAX_SCALE && scale > 1.0f)) {
                        scale = 1.0f;
                    } else {
                        this.lastLength = diagonalLength(event);
                    }
                    this.matrix.postScale(scale, scale, this.mid.x, this.mid.y);
                    invalidate();
                    break;
                } else if (this.isInResize) {
                    this.matrix.postRotate((rotationToStartPoint(event) - this.lastRotateDegree) * 2.0f, this.mid.x, this.mid.y);
                    this.lastRotateDegree = rotationToStartPoint(event);
                    float scale2 = diagonalLength(event) / this.lastLength;
                    if ((diagonalLength(event) / this.halfDiagonalLength <= this.MIN_SCALE && scale2 < 1.0f) || (diagonalLength(event) / this.halfDiagonalLength >= this.MAX_SCALE && scale2 > 1.0f)) {
                        scale2 = 1.0f;
                        if (!isInResize(event)) {
                            this.isInResize = false;
                        }
                    } else {
                        this.lastLength = diagonalLength(event);
                    }
                    this.matrix.postScale(scale2, scale2, this.mid.x, this.mid.y);
                    invalidate();
                    break;
                } else if (this.isInSide) {
                    float x = event.getX(0);
                    float y = event.getY(0);
                    this.matrix.postTranslate(x - this.lastX, y - this.lastY);
                    this.lastX = x;
                    this.lastY = y;
                    invalidate();
                    break;
                }
                break;
            case 5:
                if (spacing(event) > 20.0f) {
                    this.oldDis = spacing(event);
                    this.isPointerDown = true;
                    midPointToStartPoint(event);
                } else {
                    this.isPointerDown = false;
                }
                this.isInSide = false;
                this.isInResize = false;
                break;
        }
        if (handled && this.operationListener != null) {
            this.operationListener.onEdit(this);
        }
        return handled;
    }

    public StickerPropertyModel calculate(StickerPropertyModel model) {
        float[] v = new float[9];
        this.matrix.getValues(v);
        float tx = v[2];
        float ty = v[5];
        Log.d(TAG, "tx : " + tx + " ty : " + ty);
        float scalex = v[0];
        float skewy = v[3];
        float rScale = (float) Math.sqrt((scalex * scalex) + (skewy * skewy));
        Log.d(TAG, "rScale : " + rScale);
        float rAngle = (float) Math.round(Math.atan2(v[1], v[0]) * 57.29577951308232d);
        Log.d(TAG, "rAngle : " + rAngle);
        PointF localPointF = new PointF();
        midDiagonalPoint(localPointF);
        Log.d(TAG, " width  : " + (this.mBitmap.getWidth() * rScale) + " height " + (this.mBitmap.getHeight() * rScale));
        float minX = localPointF.x;
        float minY = localPointF.y;
        Log.d(TAG, "midX : " + minX + " midY : " + minY);
        model.setDegree((float) Math.toRadians(rAngle));
        float precentWidth = (this.mBitmap.getWidth() * rScale) / this.mScreenwidth;
        model.setScaling(precentWidth);
        model.setxLocation(minX / this.mScreenwidth);
        model.setyLocation(minY / this.mScreenwidth);
        model.setStickerId(this.stickerId);
        if (this.isHorizonMirror) {
            model.setHorizonMirror(1);
        } else {
            model.setHorizonMirror(2);
        }
        return model;
    }

    private boolean isInBitmap(MotionEvent event) {
        float[] arrayOfFloat1 = new float[9];
        this.matrix.getValues(arrayOfFloat1);
        float f1 = (0.0f * arrayOfFloat1[0]) + (0.0f * arrayOfFloat1[1]) + arrayOfFloat1[2];
        float f2 = (0.0f * arrayOfFloat1[3]) + (0.0f * arrayOfFloat1[4]) + arrayOfFloat1[5];
        float f3 = (arrayOfFloat1[0] * this.mBitmap.getWidth()) + (0.0f * arrayOfFloat1[1]) + arrayOfFloat1[2];
        float f4 = (arrayOfFloat1[3] * this.mBitmap.getWidth()) + (0.0f * arrayOfFloat1[4]) + arrayOfFloat1[5];
        float f5 = (0.0f * arrayOfFloat1[0]) + (arrayOfFloat1[1] * this.mBitmap.getHeight()) + arrayOfFloat1[2];
        float f6 = (0.0f * arrayOfFloat1[3]) + (arrayOfFloat1[4] * this.mBitmap.getHeight()) + arrayOfFloat1[5];
        float f7 = (arrayOfFloat1[0] * this.mBitmap.getWidth()) + (arrayOfFloat1[1] * this.mBitmap.getHeight()) + arrayOfFloat1[2];
        float f8 = (arrayOfFloat1[3] * this.mBitmap.getWidth()) + (arrayOfFloat1[4] * this.mBitmap.getHeight()) + arrayOfFloat1[5];
        float[] arrayOfFloat2 = {f1, f3, f7, f5};
        float[] arrayOfFloat3 = {f2, f4, f8, f6};
        return pointInRect(arrayOfFloat2, arrayOfFloat3, event.getX(0), event.getY(0));
    }

    private boolean pointInRect(float[] xRange, float[] yRange, float x, float y) {
        double a1 = Math.hypot(xRange[0] - xRange[1], yRange[0] - yRange[1]);
        double a2 = Math.hypot(xRange[1] - xRange[2], yRange[1] - yRange[2]);
        double a3 = Math.hypot(xRange[3] - xRange[2], yRange[3] - yRange[2]);
        double a4 = Math.hypot(xRange[0] - xRange[3], yRange[0] - yRange[3]);
        double b1 = Math.hypot(x - xRange[0], y - yRange[0]);
        double b2 = Math.hypot(x - xRange[1], y - yRange[1]);
        double b3 = Math.hypot(x - xRange[2], y - yRange[2]);
        double b4 = Math.hypot(x - xRange[3], y - yRange[3]);
        double u1 = ((a1 + b1) + b2) / 2.0d;
        double u2 = ((a2 + b2) + b3) / 2.0d;
        double u3 = ((a3 + b3) + b4) / 2.0d;
        double u4 = ((a4 + b4) + b1) / 2.0d;
        double s = a1 * a2;
        double ss = Math.sqrt((u1 - a1) * u1 * (u1 - b1) * (u1 - b2)) + Math.sqrt((u2 - a2) * u2 * (u2 - b2) * (u2 - b3)) + Math.sqrt((u3 - a3) * u3 * (u3 - b3) * (u3 - b4)) + Math.sqrt((u4 - a4) * u4 * (u4 - b4) * (u4 - b1));
        return Math.abs(s - ss) < 0.5d;
    }

    private boolean isInButton(MotionEvent event, Rect rect) {
        int left = rect.left;
        int right = rect.right;
        int top = rect.top;
        int bottom = rect.bottom;
        return event.getX(0) >= ((float) left) && event.getX(0) <= ((float) right) && event.getY(0) >= ((float) top) && event.getY(0) <= ((float) bottom);
    }

    private boolean isInResize(MotionEvent event) {
        int left = this.dst_resize.left - 20;
        int top = this.dst_resize.top - 20;
        int right = this.dst_resize.right + 20;
        int bottom = this.dst_resize.bottom + 20;
        return event.getX(0) >= ((float) left) && event.getX(0) <= ((float) right) && event.getY(0) >= ((float) top) && event.getY(0) <= ((float) bottom);
    }

    private void midPointToStartPoint(MotionEvent event) {
        float[] arrayOfFloat = new float[9];
        this.matrix.getValues(arrayOfFloat);
        float f1 = (arrayOfFloat[0] * 0.0f) + (arrayOfFloat[1] * 0.0f) + arrayOfFloat[2];
        float f2 = (arrayOfFloat[3] * 0.0f) + (arrayOfFloat[4] * 0.0f) + arrayOfFloat[5];
        float f3 = f1 + event.getX(0);
        float f4 = f2 + event.getY(0);
        this.mid.set(f3 / 2.0f, f4 / 2.0f);
    }

    private void midDiagonalPoint(PointF paramPointF) {
        float[] arrayOfFloat = new float[9];
        this.matrix.getValues(arrayOfFloat);
        float f1 = (arrayOfFloat[0] * 0.0f) + (arrayOfFloat[1] * 0.0f) + arrayOfFloat[2];
        float f2 = (arrayOfFloat[3] * 0.0f) + (arrayOfFloat[4] * 0.0f) + arrayOfFloat[5];
        float f3 = (arrayOfFloat[0] * this.mBitmap.getWidth()) + (arrayOfFloat[1] * this.mBitmap.getHeight()) + arrayOfFloat[2];
        float f4 = (arrayOfFloat[3] * this.mBitmap.getWidth()) + (arrayOfFloat[4] * this.mBitmap.getHeight()) + arrayOfFloat[5];
        float f5 = f1 + f3;
        float f6 = f2 + f4;
        paramPointF.set(f5 / 2.0f, f6 / 2.0f);
    }

    private float rotationToStartPoint(MotionEvent event) {
        float[] arrayOfFloat = new float[9];
        this.matrix.getValues(arrayOfFloat);
        float x = (arrayOfFloat[0] * 0.0f) + (arrayOfFloat[1] * 0.0f) + arrayOfFloat[2];
        float y = (arrayOfFloat[3] * 0.0f) + (arrayOfFloat[4] * 0.0f) + arrayOfFloat[5];
        double arc = Math.atan2(event.getY(0) - y, event.getX(0) - x);
        return (float) Math.toDegrees(arc);
    }

    private float diagonalLength(MotionEvent event) {
        float diagonalLength = (float) Math.hypot(event.getX(0) - this.mid.x, event.getY(0) - this.mid.y);
        return diagonalLength;
    }

    private float spacing(MotionEvent event) {
        if (event.getPointerCount() == 2) {
            float x = event.getX(0) - event.getX(1);
            float y = event.getY(0) - event.getY(1);
            return (float) Math.sqrt((x * x) + (y * y));
        }
        return 0.0f;
    }

    public void setOperationListener(OperationListener operationListener) {
        this.operationListener = operationListener;
    }

    public void setInEdit(boolean isInEdit) {
        this.isInEdit = isInEdit;
        invalidate();
    }

    public interface OperationListener {
        void onDeleteClick();

        void onEdit(StickerView stickerView);

        void onTop(StickerView stickerView);
    }
}
