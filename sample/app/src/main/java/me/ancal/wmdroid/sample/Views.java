package me.ancal.wmdroid.sample;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import me.ancal.wmdroid.sdk.WmControls;
import me.ancal.wmdroid.sdk.WmScrollView;

/** Small layout helpers shared by the examples. Sizes are logical VGA pixels. */
final class Views {
    static final int ROW = 44;

    private Views() {}

    static LinearLayout column(Lab lab) {
        LinearLayout column = new LinearLayout(lab.activity());
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    /** Adds a full-width child; height -2 wraps the content. */
    static <T extends View> T add(LinearLayout parent, T child, int height) {
        parent.addView(child, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, height));
        return child;
    }

    static TextView label(Lab lab, String text) {
        return WmControls.text(lab.activity(), lab.regular(), text);
    }

    static TextView button(Lab lab, String text, Runnable action) {
        TextView button = label(lab, text);
        WmControls.button(button, lab.accent());
        button.setGravity(Gravity.CENTER);
        button.setOnClickListener(view -> action.run());
        return button;
    }

    /** Wraps a column of rows in the WM scroll view with its gradient background. */
    static WmScrollView scroll(Lab lab, LinearLayout rows) {
        return new WmScrollView(lab.activity(), rows, LinearLayout.LayoutParams.WRAP_CONTENT, lab.face());
    }
}
