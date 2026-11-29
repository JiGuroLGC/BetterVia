package com.jiguro.bettervia;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class ViaSliderRow extends LinearLayout {

    public interface OnSliderChangeListener {
        void onSliderChanged(int value);

        void onSliderCommitted(int value);
    }

    public interface ValueFormatter {
        String format(int value);
    }

    private static final int PADDING_H_DP = 16;
    private static final int PADDING_V_DP = 12;
    private static final int TITLE_TEXT_SP = 14;
    private static final int VALUE_TEXT_SP = 12;
    private static final int HINT_TEXT_SP = 13;
    private static final int VALUE_MIN_WIDTH_DP = 32;
    private static final int VALUE_GAP_DP = 16;
    private static final int SLIDER_HEIGHT_DP = 24;
    private static final int SLIDER_MARGIN_TOP_DP = 2;
    private static final int TRACK_HEIGHT_DP = 2;
    private static final int THUMB_SIZE_DP = 11;
    private static final int HINT_MARGIN_TOP_DP = 12;
    private static final int HINT_PADDING_DP = 16;
    private static final int HINT_MIN_HEIGHT_DP = 36;
    private static final int HINT_RADIUS_DP = 8;
    private static final int TRACK_COLOR = 0xFFDFDFDF;
    private static final int TRACK_COLOR_DARK = 0x33FFFFFF;
    private static final int HINT_BG_COLOR = 0x30808080;

    private final TextView titleView;
    private final TextView valueView;
    private final SeekBar seekBar;
    private final TextView hintView;

    private int minValue;
    private int maxValue;
    private int step = 1;
    private String suffix = "";
    private ValueFormatter formatter;
    private OnSliderChangeListener listener;
    private boolean suppressCallback;

    public ViaSliderRow(Context ctx) {
        super(ctx);
        setOrientation(VERTICAL);
        setPadding(
                ViaUIRes.dp(ctx, PADDING_H_DP),
                ViaUIRes.dp(ctx, PADDING_V_DP),
                ViaUIRes.dp(ctx, PADDING_H_DP),
                ViaUIRes.dp(ctx, PADDING_V_DP));
        setBackground(SettingsUI.createRippleDrawable(ctx));
        setDescendantFocusability(FOCUS_BLOCK_DESCENDANTS);

        titleView = new TextView(ctx);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, TITLE_TEXT_SP);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        addView(titleView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        LinearLayout line = new LinearLayout(ctx);
        line.setOrientation(HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);

        valueView = new TextView(ctx);
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, VALUE_TEXT_SP);
        valueView.setGravity(Gravity.CENTER);
        valueView.setMinWidth(ViaUIRes.dp(ctx, VALUE_MIN_WIDTH_DP));
        valueView.setSingleLine(true);
        LayoutParams valueLp =
                new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        valueLp.rightMargin = ViaUIRes.dp(ctx, VALUE_GAP_DP);
        line.addView(valueView, valueLp);

        seekBar = new SeekBar(ctx);
        seekBar.setSplitTrack(false);
        seekBar.setPadding(0, 0, 0, 0);
        seekBar.setThumbOffset(0);
        LayoutParams sliderLp = new LayoutParams(0, ViaUIRes.dp(ctx, SLIDER_HEIGHT_DP), 1.0f);
        line.addView(seekBar, sliderLp);

        LayoutParams lineLp =
                new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lineLp.topMargin = ViaUIRes.dp(ctx, SLIDER_MARGIN_TOP_DP);
        addView(line, lineLp);

        hintView = new TextView(ctx);
        hintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, HINT_TEXT_SP);
        hintView.setMaxLines(3);
        hintView.setEllipsize(TextUtils.TruncateAt.END);
        hintView.setPadding(
                ViaUIRes.dp(ctx, HINT_PADDING_DP),
                ViaUIRes.dp(ctx, HINT_PADDING_DP),
                ViaUIRes.dp(ctx, HINT_PADDING_DP),
                ViaUIRes.dp(ctx, HINT_PADDING_DP));
        hintView.setMinHeight(ViaUIRes.dp(ctx, HINT_MIN_HEIGHT_DP));
        GradientDrawable hintBg = new GradientDrawable();
        hintBg.setShape(GradientDrawable.RECTANGLE);
        hintBg.setCornerRadius(ViaUIRes.dp(ctx, HINT_RADIUS_DP));
        hintBg.setColor(HINT_BG_COLOR);
        hintView.setBackground(hintBg);
        LayoutParams hintLp =
                new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        hintLp.topMargin = ViaUIRes.dp(ctx, HINT_MARGIN_TOP_DP);
        hintView.setVisibility(View.GONE);
        addView(hintView, hintLp);

        seekBar.setOnTouchListener(
                new OnTouchListener() {
                    private float downX;
                    private float downY;
                    private boolean disallowed;

                    @Override
                    public boolean onTouch(View v, MotionEvent event) {
                        switch (event.getActionMasked()) {
                            case MotionEvent.ACTION_DOWN:
                                downX = event.getX();
                                downY = event.getY();
                                disallowed = requestParentDisallow(v, true);
                                break;
                            case MotionEvent.ACTION_MOVE:
                                if (disallowed) {
                                    int slop =
                                            ViewConfiguration.get(getContext())
                                                    .getScaledTouchSlop();
                                    float dx = Math.abs(event.getX() - downX);
                                    float dy = Math.abs(event.getY() - downY);
                                    if (dy > slop && dy > dx) {
                                        requestParentDisallow(v, false);
                                        disallowed = false;
                                    }
                                }
                                break;
                            case MotionEvent.ACTION_UP:
                            case MotionEvent.ACTION_CANCEL:
                                if (disallowed) {
                                    requestParentDisallow(v, false);
                                    disallowed = false;
                                }
                                break;
                            default:
                                break;
                        }
                        return false;
                    }

                    private boolean requestParentDisallow(View view, boolean disallow) {
                        ViewParent parent = view.getParent();
                        if (parent == null) {
                            return false;
                        }
                        parent.requestDisallowInterceptTouchEvent(disallow);
                        return disallow;
                    }
                });

        seekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                        updateValueText();
                        if (suppressCallback || !fromUser || listener == null) {
                            return;
                        }
                        listener.onSliderChanged(getValue());
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar bar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar bar) {
                        if (suppressCallback || listener == null) {
                            return;
                        }
                        listener.onSliderCommitted(getValue());
                    }
                });
        applyThemeColors();
    }

    public void setTitle(CharSequence title) {
        titleView.setText(title);
    }

    public void setHint(CharSequence hint) {
        if (hint == null || hint.length() == 0) {
            hintView.setVisibility(View.GONE);
            return;
        }
        hintView.setText(hint);
        hintView.setVisibility(View.VISIBLE);
    }

    public void setSuffix(String suffix) {
        this.suffix = suffix == null ? "" : suffix;
        updateValueText();
    }

    public void setValueFormatter(ValueFormatter formatter) {
        this.formatter = formatter;
        updateValueText();
    }

    public void configure(int min, int max, int step, int value) {
        this.minValue = min;
        this.maxValue = max > min ? max : min + 1;
        this.step = step > 0 ? step : 1;
        seekBar.setMax((this.maxValue - this.minValue) / this.step);
        setValue(value);
    }

    public int getValue() {
        return minValue + seekBar.getProgress() * step;
    }

    public void setValue(int value) {
        int clamped = Math.max(minValue, Math.min(maxValue, value));
        int progress = (clamped - minValue) / step;
        suppressCallback = true;
        seekBar.setProgress(progress);
        suppressCallback = false;
        syncTrackLevel();
        updateValueText();
    }

    public void setOnSliderChangeListener(OnSliderChangeListener l) {
        this.listener = l;
    }

    public void applyThemeColors() {
        Context ctx = getContext();
        int accent =
                ViaUIRes.resolveAttrColor(
                        ctx,
                        ViaUIRes.VIA_ATTR_ACCENT,
                        Hook.isDarkTheme(ctx)
                                ? ThemeColors.DARK_SWITCH_ON_COLOR
                                : ThemeColors.SWITCH_FILL_COLOR);
        titleView.setTextColor(Hook.getTextColorStatic(ctx));
        valueView.setTextColor(Hook.getHintColorStatic(ctx));
        hintView.setTextColor(Hook.getTextColorStatic(ctx));

        float trackHeight = ViaUIRes.dp(ctx, TRACK_HEIGHT_DP);
        int trackColor = Hook.isDarkTheme(ctx) ? TRACK_COLOR_DARK : TRACK_COLOR;
        seekBar.setProgressDrawable(new TrackDrawable(trackColor, accent, trackHeight));
        int thumbSize = ViaUIRes.dp(ctx, THUMB_SIZE_DP);
        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setColor(accent);
        thumb.setSize(thumbSize, thumbSize);
        seekBar.setThumb(thumb);
        seekBar.setThumbOffset(0);
        syncTrackLevel();
    }

    private void syncTrackLevel() {
        Drawable progressDrawable = seekBar.getProgressDrawable();
        if (progressDrawable == null) {
            return;
        }
        int max = seekBar.getMax();
        int progress = seekBar.getProgress();
        progressDrawable.setLevel(max <= 0 ? 0 : Math.round(10000f * progress / max));
    }

    private void updateValueText() {
        int value = getValue();
        String text = formatter == null ? null : formatter.format(value);
        if (text == null) {
            text = String.valueOf(value) + suffix;
        }
        valueView.setText(text);
    }

    private static final class TrackDrawable extends Drawable {

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final int trackColor;
        private final int progressColor;
        private final float trackHeight;
        private int level;

        TrackDrawable(int trackColor, int progressColor, float trackHeight) {
            this.trackColor = trackColor;
            this.progressColor = progressColor;
            this.trackHeight = trackHeight > 1f ? trackHeight : 1f;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) {
                return;
            }
            float cy = (bounds.top + bounds.bottom) / 2f;
            float top = cy - trackHeight / 2f;
            float bottom = cy + trackHeight / 2f;
            float radius = trackHeight / 2f;
            rect.set(bounds.left, top, bounds.right, bottom);
            paint.setColor(trackColor);
            canvas.drawRoundRect(rect, radius, radius, paint);

            float filled = bounds.width() * (level / 10000f);
            if (filled <= 0f) {
                return;
            }
            filled = Math.max(filled, trackHeight);
            rect.set(bounds.left, top, bounds.left + Math.min(filled, bounds.width()), bottom);
            paint.setColor(progressColor);
            canvas.drawRoundRect(rect, radius, radius, paint);
        }

        @Override
        protected boolean onLevelChange(int l) {
            level = l;
            invalidateSelf();
            return true;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter cf) {
            paint.setColorFilter(cf);
        }

        @SuppressWarnings("deprecation")
        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }

        @Override
        public int getIntrinsicHeight() {
            return (int) Math.ceil(trackHeight);
        }

        @Override
        public int getIntrinsicWidth() {
            return 0;
        }
    }
}
