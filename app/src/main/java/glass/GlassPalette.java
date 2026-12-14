package glass;

import android.content.Context;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import utils.ColorUtils;

public final class GlassPalette {

    private static final int TAG_TEXT = 0x7F0F0010;
    private static final int TAG_HINT = 0x7F0F0011;
    private static final int TAG_FILTER = 0x7F0F0012;
    private static final int MAX_TINT_DEPTH = 8;

    private GlassPalette() {}

    public static boolean isLight(int color) {
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        return (r * 299 + g * 587 + b * 114) / 1000 >= 150;
    }

    public static int surface(Context ctx) {
        if (ctx == null) {
            return Color.WHITE;
        }
        String theme = ColorUtils.getActualTheme(ctx);
        if (ColorUtils.THEME_DARK.equals(theme)) {
            return ColorUtils.DARK_ITEM_BG_COLOR;
        }
        if (ColorUtils.THEME_QINGXIA.equals(theme)) {
            return ColorUtils.QINGXIA_ITEM_BG_COLOR;
        }
        return Color.WHITE;
    }

    public static int ink(Context ctx) {
        return ctx == null ? 0xFF000000 : ColorUtils.getTextColor(ctx);
    }

    public static int hint(Context ctx) {
        return ctx == null ? 0xFF666666 : ColorUtils.getHintColor(ctx);
    }

    public static void tint(View view, int inkColor, int hintColor) {
        tint(view, inkColor, hintColor, 0, false);
    }

    private static void tint(View view, int inkColor, int hintColor, int depth, boolean inList) {
        if (view == null || depth > MAX_TINT_DEPTH) {
            return;
        }
        boolean list = inList || isRecyclerView(view);
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            if (text.getTag(TAG_TEXT) == null) {
                text.setTag(TAG_TEXT, Integer.valueOf(text.getCurrentTextColor()));
            }
            text.setTextColor(inkColor);
            if (text.getTag(TAG_HINT) == null) {
                text.setTag(TAG_HINT, Integer.valueOf(text.getCurrentHintTextColor()));
            }
            text.setHintTextColor(hintColor);
        } else if (view instanceof ImageView) {
            if (!list) {
                ImageView image = (ImageView) view;
                if (image.getTag(TAG_FILTER) == null) {
                    image.setTag(TAG_FILTER, new OriginalFilter(image.getColorFilter()));
                }
                image.setColorFilter(inkColor, PorterDuff.Mode.SRC_IN);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                tint(group.getChildAt(i), inkColor, hintColor, depth + 1, list);
            }
        }
    }

    private static boolean isRecyclerView(View view) {
        for (Class<?> c = view.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            if (c.getName().contains("RecyclerView")) {
                return true;
            }
        }
        return false;
    }

    public static void clearTint(View view) {
        clearTint(view, 0);
    }

    private static void clearTint(View view, int depth) {
        if (view == null || depth > MAX_TINT_DEPTH) {
            return;
        }
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            Object color = text.getTag(TAG_TEXT);
            if (color instanceof Integer) {
                text.setTextColor(((Integer) color).intValue());
            }
            text.setTag(TAG_TEXT, null);
            Object hint = text.getTag(TAG_HINT);
            if (hint instanceof Integer) {
                text.setHintTextColor(((Integer) hint).intValue());
            }
            text.setTag(TAG_HINT, null);
        } else if (view instanceof ImageView) {
            ImageView image = (ImageView) view;
            Object filter = image.getTag(TAG_FILTER);
            if (filter instanceof OriginalFilter) {
                ColorFilter original = ((OriginalFilter) filter).filter;
                if (original != null) {
                    image.setColorFilter(original);
                } else {
                    image.clearColorFilter();
                }
            }
            image.setTag(TAG_FILTER, null);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                clearTint(group.getChildAt(i), depth + 1);
            }
        }
    }

    public static int surfaceOpaque(Context ctx) {
        return surface(ctx) | 0xFF000000;
    }

    public static int alpha(int color, int percent) {
        int a = GlassMetrics.clamp(Math.round(percent * 2.55f), 0, 255);
        return (color & 0xFFFFFF) | (a << 24);
    }

    private static final class OriginalFilter {
        final ColorFilter filter;

        OriginalFilter(ColorFilter filter) {
            this.filter = filter;
        }
    }
}
