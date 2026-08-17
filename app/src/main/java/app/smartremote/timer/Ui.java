package app.smartremote.timer;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Ui {
    static final int BG = Color.rgb(246, 247, 249);
    static final int CARD = Color.WHITE;
    static final int TEXT = Color.rgb(24, 27, 31);
    static final int MUTED = Color.rgb(132, 139, 148);
    static final int ACCENT = Color.rgb(20, 181, 190);
    static final int ACCENT_SOFT = Color.rgb(224, 247, 248);
    static final int DANGER = Color.rgb(230, 73, 73);

    private Ui() { }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable bg(int color, float radiusDp, Context context) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(context, (int) radiusDp));
        return drawable;
    }

    static GradientDrawable stroke(int color, int stroke, int strokeColor,
                                   float radiusDp, Context context) {
        GradientDrawable drawable = bg(color, radiusDp, context);
        drawable.setStroke(dp(context, stroke), strokeColor);
        return drawable;
    }

    static TextView text(Context context, String value, float size, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    static Button button(Context context, String value, int background, int foreground) {
        Button button = new Button(context);
        button.setText(value);
        button.setTextSize(16);
        button.setTextColor(foreground);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(context, 52));
        button.setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10));
        button.setBackground(bg(background, 18, context));
        button.setStateListAnimator(null);
        return button;
    }

    static Button powerButton(Context context, int background, int foreground) {
        return new PowerButton(context, background, foreground);
    }

    private static final class PowerButton extends Button {
        private final Paint icon = new Paint(Paint.ANTI_ALIAS_FLAG);

        PowerButton(Context context, int background, int foreground) {
            super(context);
            setText("");
            setContentDescription("电源");
            setMinHeight(dp(context, 52));
            setPadding(0, 0, 0, 0);
            setBackground(bg(background, 60, context));
            setStateListAnimator(null);
            icon.setColor(foreground);
            icon.setStyle(Paint.Style.STROKE);
            icon.setStrokeCap(Paint.Cap.ROUND);
            icon.setStrokeWidth(dp(context, 4));
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f + dp(getContext(), 2);
            float radius = Math.min(getWidth(), getHeight()) * 0.23f;
            RectF oval = new RectF(cx - radius, cy - radius, cx + radius, cy + radius);
            canvas.drawArc(oval, -48f, 276f, false, icon);
            canvas.drawLine(cx, cy - radius - dp(getContext(), 6), cx, cy, icon);
        }
    }

    static LinearLayout row(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    static LinearLayout card(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(context, 18), dp(context, 16), dp(context, 18), dp(context, 16));
        card.setBackground(bg(CARD, 24, context));
        return card;
    }

    static LinearLayout.LayoutParams matchWrap(Context context, int top) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(context, top);
        return params;
    }

    static LinearLayout.LayoutParams weight(Context context, int margin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(dp(context, margin), 0, dp(context, margin), 0);
        return params;
    }

    static void press(View view, View.OnClickListener listener) {
        view.setClickable(true);
        view.setFocusable(true);
        view.setOnClickListener(listener);
    }
}
