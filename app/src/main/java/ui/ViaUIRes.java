package ui;

import android.content.Context;
import android.content.res.Resources;
import android.util.TypedValue;

import utils.DimenUtils;

import xposed.Hook;

public final class ViaUIRes {

    private ViaUIRes() {}

    public static final int VIA_ATTR_TEXT_PRIMARY = 0x7f040027;
    public static final int VIA_ATTR_TEXT_SECONDARY = 0x7f040028;
    public static final int VIA_ATTR_TEXT_HINT = 0x7f040026;

    public static final int VIA_ATTR_TEXT_PRIMARY_741 = 0x7f040028;
    public static final int VIA_ATTR_TEXT_SECONDARY_741 = 0x7f040029;
    public static final int VIA_ATTR_TEXT_HINT_741 = 0x7f040027;

    public static final int VIA_ATTR_TEXT_PRIMARY_761 = 0x7f040029;
    public static final int VIA_ATTR_TEXT_SECONDARY_761 = 0x7f04002a;
    public static final int VIA_ATTR_TEXT_HINT_761 = 0x7f040028;

    private static int sAttrTableVersion = -2;

    private static int attrTableVersion(Context ctx) {
        int cached = sAttrTableVersion;
        if (cached != -2) return cached;
        if (ctx != null) {
            int detected = -1;
            try {
                mapping.ViaVersionDetector.VersionInfo info =
                        mapping.ViaVersionDetector.detectViaVersion(ctx);
                if (info != null && mapping.ViaVersionDetector.isVersionSupported(info.versionCode))
                    detected = info.versionCode;
            } catch (Throwable ignored) {
            }
            sAttrTableVersion =
                    detected >= 0
                            ? detected
                            : mapping.ViaClassMapping.getActiveMappingVersionCode(ctx);
            return sAttrTableVersion;
        }
        return mapping.ViaClassMapping.getActiveMappingVersionCode(ctx);
    }

    public static int attrTextPrimary() {
        int version = attrTableVersion(Hook.getStaticContext());
        if (version >= 20261210) return VIA_ATTR_TEXT_PRIMARY_761;
        return version >= 20261113 ? VIA_ATTR_TEXT_PRIMARY_741 : VIA_ATTR_TEXT_PRIMARY;
    }

    public static int attrTextSecondary() {
        int version = attrTableVersion(Hook.getStaticContext());
        if (version >= 20261210) return VIA_ATTR_TEXT_SECONDARY_761;
        return version >= 20261113 ? VIA_ATTR_TEXT_SECONDARY_741 : VIA_ATTR_TEXT_SECONDARY;
    }

    public static int attrTextHint() {
        int version = attrTableVersion(Hook.getStaticContext());
        if (version >= 20261210) return VIA_ATTR_TEXT_HINT_761;
        return version >= 20261113 ? VIA_ATTR_TEXT_HINT_741 : VIA_ATTR_TEXT_HINT;
    }

    public static final int VIA_ATTR_TEXT_DEFAULT = 0x7f040021;
    public static final int VIA_ATTR_TINT = 0x7f040023;
    public static final int VIA_ATTR_ACCENT = 0x7f040022;
    public static final int VIA_ATTR_ACCENT_761 = 0x7f040023;
    public static final int VIA_ATTR_TINT_761 = 0x7f040024;

    public static int attrAccent() {
        return attrAccent(Hook.getStaticContext());
    }

    private static int attrAccent(Context ctx) {
        return attrTableVersion(ctx) >= 20261210 ? VIA_ATTR_ACCENT_761 : VIA_ATTR_ACCENT;
    }

    public static int attrTint() {
        return attrTableVersion(Hook.getStaticContext()) >= 20261210
                ? VIA_ATTR_TINT_761
                : VIA_ATTR_TINT;
    }

    public static final int VIA_PRESSED_COLOR = 0x30808080;
    public static final int VIA_ACCENT_TEXT_COLOR = 0xFFD64146;
    public static final int VIA_SEARCH_BG_COLOR = 0x20808080;
    public static final int VIA_CORNER_RADIUS_DP = 18;

    public static void animateListRefresh(android.view.View target) {
        if (target == null || target.getVisibility() != android.view.View.VISIBLE) {
            return;
        }
        target.animate().cancel();
        target.setAlpha(0.1f);
        target.setTranslationY(DimenUtils.dp(target.getContext(), 14));
        target.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(200)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
    }

    public static int accentColor(Context ctx) {
        int fallback = utils.ColorUtils.isDark(ctx) ? 0xFF617ac1 : 0xFF6f8de1;
        int color = resolveAttrColor(ctx, attrAccent(ctx), fallback);
        if (android.graphics.Color.alpha(color) < 0x10) {
            return fallback;
        }
        return color;
    }

    public static int resolveAttrColor(Context ctx, int attrId, int fallbackColor) {
        try {
            TypedValue tv = new TypedValue();
            if (!ctx.getTheme().resolveAttribute(attrId, tv, true)) {
                return fallbackColor;
            }
            if (tv.resourceId != 0) {
                Resources res = ctx.getResources();
                if (android.os.Build.VERSION.SDK_INT >= 23) {
                    return res.getColor(tv.resourceId, ctx.getTheme());
                }
                return res.getColor(tv.resourceId);
            }
            if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT
                    && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return tv.data;
            }
        } catch (Throwable t) {
        }
        return fallbackColor;
    }
}
