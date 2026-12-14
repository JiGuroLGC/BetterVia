package glass;

import android.content.Context;

import utils.PrefsUtils;

import xposed.Hook;

public final class GlassPrefs {

    public static final String KEY_ENABLED = "glass_enabled";

    public static final String KEY_RADIUS = "glass_radius";

    public static final String KEY_CURVE = "glass_curve";

    public static final String KEY_SIDE = "glass_side";

    public static final String KEY_TOP = "glass_top";

    public static final String KEY_GAP = "glass_gap";

    public static final String KEY_OPACITY = "glass_opacity";

    public static final String KEY_FOLLOW_TRANSPARENT = "glass_follow_transparent";

    public static final String KEY_BLUR = "glass_blur";

    public static final String KEY_SAMPLING = "glass_sampling";

    public static final String KEY_SHADOW_TOP_SIZE = "glass_shadow_top_size";

    public static final String KEY_SHADOW_BOTTOM_SIZE = "glass_shadow_bottom_size";

    public static final String KEY_SHADOW_TOP_DENSITY = "glass_shadow_top_density";

    public static final String KEY_SHADOW_BOTTOM_DENSITY = "glass_shadow_bottom_density";

    public static final String KEY_MENU_WIDTH = "glass_menu_width";

    public static final String KEY_MENU_HEIGHT = "glass_menu_height";

    public static final String KEY_TOP_EXTRA = "glass_top_extra";

    public static final String KEY_BOTTOM_EXTRA = "glass_bottom_extra";

    public static final String KEY_SEARCH_HEIGHT = "glass_search_height";

    public static final String KEY_MENU_ANIM_IN = "glass_menu_anim_in";
    public static final String KEY_MENU_ANIM_OUT = "glass_menu_anim_out";
    public static final String KEY_MENU_ANIM_SCALE = "glass_menu_anim_scale";
    public static final String KEY_MENU_ANIM_OFFSET = "glass_menu_anim_offset";

    public static final String KEY_PANEL_ANIM_IN = "glass_panel_anim_in";
    public static final String KEY_PANEL_ANIM_OUT = "glass_panel_anim_out";
    public static final String KEY_PANEL_ANIM_SCALE = "glass_panel_anim_scale";
    public static final String KEY_PANEL_ANIM_OFFSET = "glass_panel_anim_offset";

    public static final String KEY_SEARCH_ANIM_IN = "glass_search_anim_in";
    public static final String KEY_SEARCH_ANIM_OUT = "glass_search_anim_out";
    public static final String KEY_SEARCH_ANIM_SCALE = "glass_search_anim_scale";
    public static final String KEY_SEARCH_ANIM_RISE = "glass_search_anim_rise";

    private static volatile int sRevision = 1;

    private GlassPrefs() {}

    public static int revision() {
        return sRevision;
    }

    public static boolean isEnabled(Context ctx) {
        return PrefsUtils.getPrefBoolean(ctx, KEY_ENABLED, false);
    }

    public static void setEnabled(Context ctx, boolean enabled) {
        PrefsUtils.putPrefBoolean(ctx, KEY_ENABLED, enabled);
        sRevision++;
    }

    public static int radius(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_RADIUS, 40), 20, 48);
    }

    public static int curve(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_CURVE, 0), 0, 100);
    }

    public static int side(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_SIDE, 16), 0, 40);
    }

    public static int top(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_TOP, 10), 0, 32);
    }

    public static int gap(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_GAP, 14), 0, 64);
    }

    public static int opacity(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_OPACITY, 100), 0, 100);
    }

    public static boolean followTransparent(Context ctx) {
        return PrefsUtils.getPrefBoolean(
                ctx, KEY_FOLLOW_TRANSPARENT, Hook.isViaVersionAtLeast(20261210));
    }

    public static void setFollowTransparent(Context ctx, boolean enabled) {
        PrefsUtils.putPrefBoolean(ctx, KEY_FOLLOW_TRANSPARENT, enabled);
        sRevision++;
    }

    public static boolean samplingEnabled(Context ctx) {
        return false;
    }

    public static void setSamplingEnabled(Context ctx, boolean enabled) {
        PrefsUtils.putPrefBoolean(ctx, KEY_SAMPLING, enabled);
        sRevision++;
    }

    public static int blur(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_BLUR, 20), 0, 64);
    }

    public static int shadowTopSize(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_SHADOW_TOP_SIZE, 40), 0, 80);
    }

    public static int shadowBottomSize(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_SHADOW_BOTTOM_SIZE, 60), 0, 80);
    }

    public static int menuWidth(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_MENU_WIDTH, 0), 0, 600);
    }

    public static int menuHeight(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_MENU_HEIGHT, 0), 0, 800);
    }

    public static int shadowTopDensity(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_SHADOW_TOP_DENSITY, 30), 0, 100);
    }

    public static int shadowBottomDensity(Context ctx) {
        return GlassMetrics.clamp(
                PrefsUtils.getPrefInt(ctx, KEY_SHADOW_BOTTOM_DENSITY, 30), 0, 100);
    }

    public static int topExtra(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_TOP_EXTRA, 4), 0, 24);
    }

    public static int bottomExtra(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_BOTTOM_EXTRA, 0), 0, 24);
    }

    public static int searchHeight(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_SEARCH_HEIGHT, 72), 60, 120);
    }

    public static int menuAnimIn(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_MENU_ANIM_IN, 100), 0, 600);
    }

    public static int menuAnimOut(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_MENU_ANIM_OUT, 100), 0, 600);
    }

    public static int menuAnimScale(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_MENU_ANIM_SCALE, 75), 50, 100);
    }

    public static int menuAnimOffset(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_MENU_ANIM_OFFSET, 0), 0, 40);
    }

    public static int panelAnimIn(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_PANEL_ANIM_IN, 100), 0, 600);
    }

    public static int panelAnimOut(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_PANEL_ANIM_OUT, 100), 0, 600);
    }

    public static int panelAnimScale(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_PANEL_ANIM_SCALE, 75), 50, 100);
    }

    public static int panelAnimOffset(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_PANEL_ANIM_OFFSET, 0), 0, 40);
    }

    public static int searchAnimIn(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_SEARCH_ANIM_IN, 320), 0, 600);
    }

    public static int searchAnimOut(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_SEARCH_ANIM_OUT, 420), 0, 600);
    }

    public static int searchAnimScale(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_SEARCH_ANIM_SCALE, 50), 50, 100);
    }

    public static int searchAnimRise(Context ctx) {
        return GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, KEY_SEARCH_ANIM_RISE, 100), 0, 100);
    }

    public static void setInt(Context ctx, String key, int value) {
        PrefsUtils.putPrefInt(ctx, key, value);
        sRevision++;
    }

    public static void resetAppearance(Context ctx) {
        PrefsUtils.putPrefInt(ctx, KEY_OPACITY, 100);
        PrefsUtils.putPrefInt(ctx, KEY_RADIUS, 40);
        PrefsUtils.putPrefInt(ctx, KEY_CURVE, 0);
        PrefsUtils.putPrefInt(ctx, KEY_SIDE, 16);
        PrefsUtils.putPrefInt(ctx, KEY_TOP, 10);
        PrefsUtils.putPrefInt(ctx, KEY_GAP, 14);
        PrefsUtils.putPrefInt(ctx, KEY_TOP_EXTRA, 4);
        PrefsUtils.putPrefInt(ctx, KEY_BOTTOM_EXTRA, 0);
        PrefsUtils.putPrefInt(ctx, KEY_SEARCH_HEIGHT, 72);
        PrefsUtils.putPrefInt(ctx, KEY_SHADOW_TOP_SIZE, 40);
        PrefsUtils.putPrefInt(ctx, KEY_SHADOW_TOP_DENSITY, 30);
        PrefsUtils.putPrefInt(ctx, KEY_SHADOW_BOTTOM_SIZE, 60);
        PrefsUtils.putPrefInt(ctx, KEY_SHADOW_BOTTOM_DENSITY, 30);
        PrefsUtils.putPrefInt(ctx, KEY_MENU_WIDTH, 0);
        PrefsUtils.putPrefInt(ctx, KEY_MENU_HEIGHT, 0);
        PrefsUtils.putPrefInt(ctx, KEY_MENU_ANIM_IN, 100);
        PrefsUtils.putPrefInt(ctx, KEY_MENU_ANIM_OUT, 100);
        PrefsUtils.putPrefInt(ctx, KEY_MENU_ANIM_SCALE, 75);
        PrefsUtils.putPrefInt(ctx, KEY_MENU_ANIM_OFFSET, 0);
        PrefsUtils.putPrefInt(ctx, KEY_PANEL_ANIM_IN, 100);
        PrefsUtils.putPrefInt(ctx, KEY_PANEL_ANIM_OUT, 100);
        PrefsUtils.putPrefInt(ctx, KEY_PANEL_ANIM_SCALE, 75);
        PrefsUtils.putPrefInt(ctx, KEY_PANEL_ANIM_OFFSET, 0);
        PrefsUtils.putPrefInt(ctx, KEY_SEARCH_ANIM_IN, 320);
        PrefsUtils.putPrefInt(ctx, KEY_SEARCH_ANIM_OUT, 420);
        PrefsUtils.putPrefInt(ctx, KEY_SEARCH_ANIM_SCALE, 50);
        PrefsUtils.putPrefInt(ctx, KEY_SEARCH_ANIM_RISE, 100);
        sRevision++;
    }
}
