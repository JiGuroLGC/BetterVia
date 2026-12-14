package features.theme;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;

import utils.ColorUtils;
import utils.DimenUtils;
import utils.ViewUtils;

import xposed.Hook;

import java.util.*;

public final class MonetDialogs {

    private MonetDialogs() {}

    public static void showMonetBasePopup(
            final Context ctx,
            View anchor,
            String[] items,
            final Hook.SourceSelectedCallback callback) {
        final int bgColor = ColorUtils.getBgColor(ctx);
        final int textColor = ColorUtils.getTextColor(ctx);
        final int dividerColor = ColorUtils.getDividerColor(ctx);

        final ListView list = new ListView(ctx);
        list.setDivider(null);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<String>(ctx, android.R.layout.simple_list_item_1, items) {
                    @Override
                    public View getView(int position, View convertView, ViewGroup parent) {
                        View view = super.getView(position, convertView, parent);
                        TextView textView = (TextView) view.findViewById(android.R.id.text1);
                        textView.setSingleLine(true);
                        textView.setEllipsize(TextUtils.TruncateAt.END);
                        textView.setPadding(
                                DimenUtils.dp(ctx, 12),
                                DimenUtils.dp(ctx, 8),
                                DimenUtils.dp(ctx, 12),
                                DimenUtils.dp(ctx, 8));
                        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        textView.setTextColor(textColor);
                        return view;
                    }
                };
        list.setAdapter(adapter);

        int popupWidth = Math.max(anchor.getWidth(), DimenUtils.dp(ctx, 150));
        final PopupWindow pop =
                new PopupWindow(list, popupWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        pop.setOutsideTouchable(true);
        pop.setFocusable(true);
        pop.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        list.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(
                            AdapterView<?> parent, View view, int position, long id) {
                        callback.onSelected(position);
                        pop.dismiss();
                    }
                });

        GradientDrawable bg = ViewUtils.getRoundBg(ctx, bgColor, 12);
        bg.setStroke(DimenUtils.dp(ctx, 1), dividerColor);
        list.setBackground(bg);
        list.setPadding(0, DimenUtils.dp(ctx, 4), 0, DimenUtils.dp(ctx, 4));

        pop.showAsDropDown(anchor, 0, DimenUtils.dp(ctx, 4));
    }

    public static void showMonetDialog(Context ctx, MonetMomentManager monetManager) {
        if (monetManager != null) monetManager.showDialog(ctx);
    }
}
