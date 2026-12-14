package glass;

import android.app.Activity;
import android.content.Context;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.FrameLayout;

import i18n.LocalizedStringProvider;

import ui.SettingsList;
import ui.SettingsUI;
import ui.ViaSliderRow;

import utils.PrefsUtils;

import xposed.Hook;

public final class GlassSettingsDialogs {

    private GlassSettingsDialogs() {}

    public static void showModernPlanPage(final Context ctx) {
        final Activity act = Hook.getActivityFrom(ctx);
        if (act == null) return;
        SettingsUI.showPage(
                act,
                "modern_plan_title",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        final SettingsList list = new SettingsList(act);

                        final boolean[] suppressSwitch = {false};
                        list.addSwitchItem(
                                "glass_enable",
                                "glass_hint",
                                GlassPrefs.isEnabled(ctx),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            final CompoundButton buttonView, boolean isChecked) {
                                        if (suppressSwitch[0]) {
                                            return;
                                        }
                                        if (!isChecked) {
                                            GlassPrefs.setEnabled(ctx, false);
                                            GlassUI.refresh(ctx);
                                            return;
                                        }
                                        if (!Hook.isViaVersionAtLeast(20261113)) {
                                            Hook.revertGlassSwitch(
                                                    buttonView, list, suppressSwitch);
                                            SettingsUI.showMessageDialog(
                                                    act, "glass_warn_title", "glass_warn_msg");
                                            return;
                                        }
                                        Hook.revertGlassSwitch(buttonView, list, suppressSwitch);
                                        SettingsUI.showMessageDialog(
                                                act,
                                                "glass_disclaimer_title",
                                                "glass_disclaimer_msg",
                                                "dialog_ok",
                                                "dialog_cancel",
                                                new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        suppressSwitch[0] = true;
                                                        buttonView.setChecked(true);
                                                        suppressSwitch[0] = false;
                                                        list.setSwitchChecked("glass_enable", true);
                                                        GlassPrefs.setEnabled(ctx, true);
                                                        GlassUI.refresh(ctx);
                                                    }
                                                },
                                                new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        GlassPrefs.setEnabled(ctx, false);
                                                        GlassUI.refresh(ctx);
                                                    }
                                                });
                                    }
                                });

                        list.addItemKeepRipple(
                                "glass_notes_title",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        SettingsUI.showMessageDialog(
                                                act, "glass_notes_title", "glass_notes_content");
                                    }
                                });

                        list.addSectionHeader("glass_section_link");
                        list.addSwitchItem(
                                "glass_follow_transparent",
                                "glass_follow_transparent_hint",
                                GlassPrefs.followTransparent(ctx),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        GlassPrefs.setFollowTransparent(ctx, isChecked);
                                        GlassUI.refresh(ctx);
                                    }
                                });

                        list.addSectionHeader("glass_advanced");

                        final java.util.List<Integer> sliderRows =
                                new java.util.ArrayList<Integer>();
                        final java.util.List<Integer> sliderDefaults =
                                new java.util.ArrayList<Integer>();

                        list.addSectionHeader("glass_section_material");
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_OPACITY,
                                "glass_opacity",
                                0,
                                100,
                                5,
                                100,
                                "%",
                                null);

                        list.addSectionHeader("glass_section_shape");
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_RADIUS,
                                "glass_radius",
                                20,
                                48,
                                1,
                                40,
                                " dp",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_CURVE,
                                "glass_curve",
                                0,
                                100,
                                5,
                                0,
                                "%",
                                null);

                        list.addSectionHeader("glass_section_layout");
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_SIDE,
                                "glass_side",
                                0,
                                40,
                                1,
                                16,
                                " dp",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_TOP,
                                "glass_top",
                                0,
                                32,
                                1,
                                10,
                                " dp",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_GAP,
                                "glass_gap",
                                0,
                                64,
                                1,
                                14,
                                " dp",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_TOP_EXTRA,
                                "glass_top_extra",
                                0,
                                24,
                                1,
                                4,
                                " dp",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_BOTTOM_EXTRA,
                                "glass_bottom_extra",
                                0,
                                24,
                                1,
                                0,
                                " dp",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_SEARCH_HEIGHT,
                                "glass_search_height",
                                60,
                                120,
                                2,
                                72,
                                " dp",
                                null);

                        list.addSectionHeader("glass_section_depth");
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_SHADOW_TOP_SIZE,
                                "glass_shadow_top_size",
                                0,
                                80,
                                2,
                                40,
                                " dp",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_SHADOW_TOP_DENSITY,
                                "glass_shadow_top_density",
                                0,
                                100,
                                5,
                                30,
                                "%",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_SHADOW_BOTTOM_SIZE,
                                "glass_shadow_bottom_size",
                                0,
                                80,
                                2,
                                60,
                                " dp",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_SHADOW_BOTTOM_DENSITY,
                                "glass_shadow_bottom_density",
                                0,
                                100,
                                5,
                                30,
                                "%",
                                null);

                        list.addSectionHeader("glass_section_menu");
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_MENU_WIDTH,
                                "glass_menu_width",
                                0,
                                600,
                                10,
                                0,
                                " dp",
                                autoValueFormatter(ctx));
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_MENU_HEIGHT,
                                "glass_menu_height",
                                0,
                                800,
                                10,
                                0,
                                " dp",
                                autoValueFormatter(ctx));

                        list.addSectionHeader("glass_section_anim");
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_MENU_ANIM_IN,
                                "glass_menu_anim_in",
                                0,
                                600,
                                10,
                                100,
                                " ms",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_MENU_ANIM_OUT,
                                "glass_menu_anim_out",
                                0,
                                600,
                                10,
                                100,
                                " ms",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_MENU_ANIM_SCALE,
                                "glass_menu_anim_scale",
                                50,
                                100,
                                5,
                                75,
                                "%",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_MENU_ANIM_OFFSET,
                                "glass_menu_anim_offset",
                                0,
                                40,
                                1,
                                0,
                                " dp",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_PANEL_ANIM_IN,
                                "glass_panel_anim_in",
                                0,
                                600,
                                10,
                                100,
                                " ms",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_PANEL_ANIM_OUT,
                                "glass_panel_anim_out",
                                0,
                                600,
                                10,
                                100,
                                " ms",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_PANEL_ANIM_SCALE,
                                "glass_panel_anim_scale",
                                50,
                                100,
                                5,
                                75,
                                "%",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_PANEL_ANIM_OFFSET,
                                "glass_panel_anim_offset",
                                0,
                                40,
                                1,
                                0,
                                " dp",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_SEARCH_ANIM_IN,
                                "glass_search_anim_in",
                                0,
                                600,
                                10,
                                320,
                                " ms",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_SEARCH_ANIM_OUT,
                                "glass_search_anim_out",
                                0,
                                600,
                                10,
                                420,
                                " ms",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_SEARCH_ANIM_SCALE,
                                "glass_search_anim_scale",
                                50,
                                100,
                                5,
                                50,
                                "%",
                                null);
                        addGlassSlider(
                                ctx,
                                list,
                                sliderRows,
                                sliderDefaults,
                                GlassPrefs.KEY_SEARCH_ANIM_RISE,
                                "glass_search_anim_rise",
                                0,
                                100,
                                5,
                                100,
                                "%",
                                null);

                        list.addItemKeepRipple(
                                "glass_reset",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        GlassPrefs.resetAppearance(ctx);
                                        for (int i = 0; i < sliderRows.size(); i++) {
                                            list.updateSlider(
                                                    sliderRows.get(i).intValue(),
                                                    sliderDefaults.get(i).intValue());
                                        }
                                        GlassUI.refresh(ctx);
                                        Hook.jiguroMessageWithContext(
                                                ctx,
                                                LocalizedStringProvider.getInstance()
                                                        .get(ctx, "glass_reset_done"));
                                    }
                                });

                        content.addView(
                                list,
                                new FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT));
                    }
                });
    }

    private static void addGlassSlider(
            final Context ctx,
            SettingsList list,
            java.util.List<Integer> rows,
            java.util.List<Integer> defaults,
            final String key,
            String labelKey,
            int min,
            int max,
            int step,
            int def,
            String suffix,
            ViaSliderRow.ValueFormatter formatter) {
        int value = GlassMetrics.clamp(PrefsUtils.getPrefInt(ctx, key, def), min, max);
        int index =
                list.addSliderItem(
                        labelKey,
                        null,
                        min,
                        max,
                        step,
                        value,
                        suffix,
                        new ViaSliderRow.OnSliderChangeListener() {
                            @Override
                            public void onSliderChanged(int v) {}

                            @Override
                            public void onSliderCommitted(int v) {
                                GlassPrefs.setInt(ctx, key, v);
                                GlassUI.refresh(ctx);
                            }
                        },
                        formatter);
        rows.add(Integer.valueOf(index));
        defaults.add(Integer.valueOf(def));
    }

    private static ViaSliderRow.ValueFormatter autoValueFormatter(final Context ctx) {
        return new ViaSliderRow.ValueFormatter() {
            @Override
            public String format(int value) {
                return value == 0
                        ? LocalizedStringProvider.getInstance().get(ctx, "glass_auto")
                        : null;
            }
        };
    }
}
