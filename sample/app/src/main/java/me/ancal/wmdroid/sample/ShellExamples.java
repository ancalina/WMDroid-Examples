package me.ancal.wmdroid.sample;

import static me.ancal.wmdroid.sample.Example.types;
import static me.ancal.wmdroid.sample.Views.ROW;
import static me.ancal.wmdroid.sample.Views.add;
import static me.ancal.wmdroid.sample.Views.button;
import static me.ancal.wmdroid.sample.Views.column;
import static me.ancal.wmdroid.sample.Views.label;
import static me.ancal.wmdroid.sample.Views.scroll;

import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import me.ancal.wmdroid.sample.Example.Group;
import me.ancal.wmdroid.sdk.*;

/** Today rows, icons, resource packs, device state and the old-device display options. */
final class ShellExamples {
    private ShellExamples() {}

    static void register(List<Example> out) {
        out.add(new Example("today", Group.SHELL, "오늘 행", "Today rows", types("WmToday"), ShellExamples::today));
        out.add(new Example("old_settings", Group.SHELL, "설정 그리드", "Settings grid",
                types("WmSettingsView", "WmListSettingsPane"), null));
        out.add(new Example("icons", Group.SHELL, "아이콘과 글꼴", "Icons and fonts",
                types("WmLogo", "WmIcons", "WmIconCaption", "WmFonts"), ShellExamples::icons));
        out.add(new Example("app_icons", Group.SHELL, "Android 앱 아이콘", "Android app icons",
                types("WmAppIcons"), ShellExamples::appIcons));
        out.add(new Example("pack", Group.SHELL, "리소스팩", "Resource pack",
                types("WmResources", "WmResourcePack"), ShellExamples::pack));
        out.add(new Example("device", Group.SHELL, "장치 상태", "Device state", types("WmDevice"), ShellExamples::device));
        out.add(new Example("retro", Group.SHELL, "옛 기기 표시", "Old-device display", types("WmRetro"), ShellExamples::retro));
        out.add(new Example("paint", Group.SHELL, "위에서 아래로 그리기", "Top-down painting", types("WmPaint"), ShellExamples::paint));
        out.add(new Example("utilities", Group.SHELL, "날짜와 색상 계산", "Date and color calculations",
                types("WmReminder", "WmMetrics", "TodayContract", "WmColor"), ShellExamples::utilities));
    }

    /** Rows registered by id; arrange() applies the user's order and hidden set. */
    static View today(Lab lab) {
        WmToday.Style style = new WmToday.Style(Color.BLACK, Color.WHITE, lab.accent(), 0xff90b0b0);
        WmToday.Layout list = new WmToday.Layout(lab.activity(), style);
        for (int i = 0; i < 4; i++) {
            WmToday.Row row = new WmToday.Row(lab.activity(), new ImageView(lab.activity()), lab.regular(), style,
                    "Row " + i + (i % 2 == 0 ? "\nDetail" : ""));
            row.setOnClickListener(view -> lab.notice("Today"));
            list.register("row" + i, row, 64, WmToday.Divider.BETWEEN);
        }
        list.arrange(Collections.emptyList(), Collections.emptySet());
        return new WmScrollView(lab.activity(), list);
    }

    static View icons(Lab lab) {
        LinearLayout rows = column(lab);
        add(rows, label(lab, "Regular / 012345 / 가나다"), ROW);
        add(rows, WmControls.text(lab.activity(), lab.bold(), "Bold / 012345 / 가나다"), ROW);
        ImageView logo = new ImageView(lab.activity());
        logo.setImageDrawable(new WmLogo(lab.activity()));
        add(rows, logo, 64);
        return scroll(lab, rows);
    }

    /** WmAppIcons renders at physical resolution, so a 32-pixel icon stays sharp on a large screen. */
    static View appIcons(Lab lab) {
        LinearLayout rows = column(lab);
        PackageManager packages = lab.activity().getPackageManager();
        Drawable icon = lab.activity().getApplicationInfo().loadIcon(packages);
        for (boolean unframed : new boolean[] {false, true}) {
            LinearLayout line = new LinearLayout(lab.activity());
            for (int size : new int[] {32, 64}) {
                ImageView image = new ImageView(lab.activity());
                image.setImageBitmap(WmAppIcons.render(icon, size, unframed));
                line.addView(image, new LinearLayout.LayoutParams(size + 16, size));
            }
            TextView caption = label(lab, unframed ? lab.t("틀 없음", "Unframed") : lab.t("틀 있음", "Framed"));
            line.addView(caption, new LinearLayout.LayoutParams(0, 64, 1));
            add(rows, line, 72);
        }
        return scroll(lab, rows);
    }

    /** Applets follow the launcher's pack. Read any file by id; missing ids fall back to your own art. */
    static View pack(Lab lab) {
        LinearLayout rows = column(lab);
        try {
            WmResourcePack pack = WmResources.prepare(lab.activity());
            if (pack == null) {
                add(rows, label(lab, lab.t("설치된 리소스팩이 없습니다. SDK 기본 그림을 씁니다.",
                        "No resource pack is installed; the SDK draws its defaults.")), 88);
            } else {
                List<String> ids = new ArrayList<>(pack.ids());
                Collections.sort(ids);
                add(rows, label(lab, lab.t("파일 ", "Files: ") + ids.size()), ROW);
                for (String id : ids.subList(0, Math.min(30, ids.size()))) add(rows, label(lab, id), 34);
            }
        } catch (IOException error) {
            add(rows, label(lab, String.valueOf(error.getMessage())), 88);
        }
        ImageView sample = new ImageView(lab.activity());
        sample.setImageBitmap(WmResources.iconBitmap(lab.activity(), "tasks/priority-high.png", 32, 32, "!"));
        add(rows, label(lab, "tasks/priority-high.png"), 34);
        add(rows, sample, 40);
        return scroll(lab, rows);
    }

    /** WmDevice never asks for permissions; anything it cannot read is reported as unknown. */
    static View device(Lab lab) {
        LinearLayout rows = column(lab);
        TextView state = add(rows, label(lab, ""), 200);
        Runnable refresh = () -> {
            WmDevice.Phone phone = WmDevice.phone(lab.activity());
            WmDevice.Network network = WmDevice.network(lab.activity());
            state.setText(lab.t("비행기 모드: ", "Airplane mode: ") + WmDevice.airplane(lab.activity())
                    + "\n" + lab.t("전화: ", "Phone: ") + phone.caption() + " (" + phone.icon() + ")"
                    + "\n" + lab.t("네트워크: ", "Network: ") + (network == null ? "?" : network.connected
                    ? (network.wifi ? "Wi-Fi" : network.cellular ? "cellular" : network.ethernet ? "Ethernet" : "other")
                    : lab.t("연결 안 됨", "disconnected")));
        };
        refresh.run();
        add(rows, button(lab, lab.t("새로 고침", "Refresh"), refresh), ROW);
        return scroll(lab, rows);
    }

    /**
     * WmApplet applies the launcher's switches by itself. Calling WmRetro.apply directly
     * affects this process only, until the launcher sends its settings again.
     */
    static View retro(Lab lab) {
        LinearLayout rows = column(lab);
        add(rows, label(lab, lab.t("이 앱에만 적용됩니다. 런처 설정이 바뀌면 그 값으로 돌아갑니다.",
                "Applies to this app only. A launcher setting change restores its values.")), 88);
        String[][] names = {{"16비트 색", "16-bit colour"}, {"VGA 픽셀 그대로 확대", "Enlarge VGA pixels unsmoothed"}, {"LCD 화면 느낌", "LCD panel look"}};
        boolean[] current = {WmRetro.color16(), WmRetro.pixels(), WmRetro.lcd()};
        CheckBox[] boxes = new CheckBox[names.length];
        for (int i = 0; i < names.length; i++) {
            boxes[i] = new CheckBox(lab.activity());
            WmControls.check(boxes[i], lab.regular());
            boxes[i].setText(lab.t(names[i][0], names[i][1]));
            boxes[i].setChecked(current[i]);
            add(rows, boxes[i], ROW);
        }
        for (CheckBox box : boxes) {
            box.setOnCheckedChangeListener((view, checked) -> WmRetro.apply(lab.activity(), true, WmRetro.lineScroll(),
                    boxes[0].isChecked(), boxes[1].isChecked(), boxes[2].isChecked()));
        }
        return scroll(lab, rows);
    }

    /**
     * WmPaint reveals its child top to bottom, like a 2008 device redrawing a form, when the
     * launcher's old-device painting is on. With it off, replay() shows the child at once.
     */
    static View paint(Lab lab) {
        LinearLayout rows = column(lab);
        for (int i = 0; i < 12; i++) add(rows, label(lab, "Row " + i), 34);
        WmPaint paint = new WmPaint(lab.activity(), false, WmPaint.Role.FORM);
        paint.addView(rows, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout page = column(lab);
        add(page, button(lab, lab.t("다시 그리기", "Repaint"), paint::replay), ROW);
        page.addView(paint, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        return page;
    }

    static View utilities(Lab lab) {
        LinearLayout rows = column(lab);
        add(rows, label(lab, "Reminder: " + WmReminder.fromMinutes(true, 120).quantity + " hours"
                + "\nToday width: " + WmMetrics.WIDTH
                + "\nProvider rows: " + TodayContract.MAX_ROWS
                + "\nColor: " + Integer.toHexString(WmColor.gray(0xff149ca7))), 200);
        return scroll(lab, rows);
    }
}
