package com.oneui.fontviewer.ui.core.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.AppBarLayout;

import com.oneui.fontviewer.R;

public class OneUiRecyclerView extends RecyclerView {

    private static final float CORNER_RADIUS_DP = 26f;

    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path mPath = new Path();
    private final RectF mCard = new RectF();
    private final Rect mVisibleRect = new Rect();
    private final float mRadius;

    private AppBarLayout mAppBarLayout;

    // تغيّر موضع الـ App bar يُحرّك هذه القائمة دون إعادة رسمها (تُنقل فقط)، فيبقى القناع القديم بزواياه
    // السفلية في مكانها الخاطئ. لذلك نطلب إعادة الرسم عند كل تغيّر ليُحسب القناع من جديد.
    private final AppBarLayout.OnOffsetChangedListener mOffsetListener =
            (appBarLayout, verticalOffset) -> invalidate();

    public OneUiRecyclerView(@NonNull Context context, AttributeSet attrs) {
        super(context, attrs);

        TypedValue roundedCornerColorValue = new TypedValue();
        context.getTheme().resolveAttribute(R.attr.roundedCornerColor, roundedCornerColorValue, true);
        int roundedCornerColor = roundedCornerColorValue.resourceId != 0
                ? ContextCompat.getColor(context, roundedCornerColorValue.resourceId)
                : roundedCornerColorValue.data;

        mPaint.setColor(roundedCornerColor);
        mPaint.setStyle(Paint.Style.FILL);

        mRadius = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, CORNER_RADIUS_DP, getResources().getDisplayMetrics());
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!isInEditMode()) {
            View appBar = getRootView().findViewById(R.id.toolbarlayout_app_bar);
            if (appBar instanceof AppBarLayout) {
                mAppBarLayout = (AppBarLayout) appBar;
                mAppBarLayout.addOnOffsetChangedListener(mOffsetListener);
            }
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (mAppBarLayout != null) {
            mAppBarLayout.removeOnOffsetChangedListener(mOffsetListener);
            mAppBarLayout = null;
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        super.dispatchDraw(canvas);

        // الحافة السفلية "المرئية" فعلاً: عند تمدد الـ App bar تُدفع القائمة للأسفل فتخرج حافتها الحقيقية
        // (getHeight) خارج الشاشة ويقصّها الحاوي بخط مستقيم، فكانت زوايا البطاقة السفلية تُرسم خارج الشاشة
        // وتظهر الحافة حادة. نرسم الزوايا عند الحافة المرئية بدل ذلك.
        // الحافة العلوية تبقى 0 كما كانت، لأنها لا تُقصّ أبداً.
        float visibleBottom = getHeight();
        if (getLocalVisibleRect(mVisibleRect)) {
            visibleBottom = Math.max(0f, Math.min((float) mVisibleRect.bottom, (float) getHeight()));
        }

        mCard.set(getPaddingLeft(), 0, getWidth() - getPaddingRight(), visibleBottom);

        mPath.reset();
        mPath.setFillType(Path.FillType.EVEN_ODD);
        mPath.addRect(0, 0, getWidth(), getHeight(), Path.Direction.CW);
        mPath.addRoundRect(mCard, mRadius, mRadius, Path.Direction.CW);

        canvas.drawPath(mPath, mPaint);
    }
}
