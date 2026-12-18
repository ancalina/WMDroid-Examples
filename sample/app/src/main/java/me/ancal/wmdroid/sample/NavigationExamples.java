package me.ancal.wmdroid.sample;

import static me.ancal.wmdroid.sample.Example.types;
import static me.ancal.wmdroid.sample.Views.ROW;
import static me.ancal.wmdroid.sample.Views.add;
import static me.ancal.wmdroid.sample.Views.button;
import static me.ancal.wmdroid.sample.Views.column;
import static me.ancal.wmdroid.sample.Views.label;
import static me.ancal.wmdroid.sample.Views.scroll;

import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;
import me.ancal.wmdroid.sample.Example.Group;
import me.ancal.wmdroid.sdk.*;

/** Tabs, wizards, menus, dialogs, soft keys and scrolling. */
final class NavigationExamples {
    private NavigationExamples() {}

    static void register(List<Example> out) {
        out.add(new Example("tabs", Group.NAVIGATION, "탭", "Tabs",
                types("WmPropertySheet", "WmTabStrip", "WmTabDrawable"), NavigationExamples::tabs));
        out.add(new Example("wizard", Group.NAVIGATION, "마법사", "Wizard",
                types("WmWizard"), NavigationExamples::wizard));
        out.add(new Example("menus", Group.NAVIGATION, "메뉴 상태", "Menu states",
                types("WmMenuItem", "WmPopup", "WmBubble"), NavigationExamples::menus));
        out.add(new Example("shell", Group.NAVIGATION, "소프트 키와 명령 메뉴", "Soft keys and command menu",
                types("WmApplet", "WmCommandMenu"), NavigationExamples::shell));
        out.add(new Example("commandbar", Group.NAVIGATION, "명령 막대", "Command bar",
                types("WmCommandBar", "WmBar"), NavigationExamples::commandBar));
        out.add(new Example("input", Group.NAVIGATION, "입력 대화상자", "Input dialog",
                types("WmInputDialog"), NavigationExamples::inputDialog));
        out.add(new Example("message", Group.NAVIGATION, "메시지 상자", "Message box",
                types("WmMessageBox"), NavigationExamples::messageBox));
        out.add(new Example("dialog", Group.NAVIGATION, "기본 단추가 있는 대화상자", "Dialog with default button",
                types("WmDialog"), NavigationExamples::dialog));
        out.add(new Example("scroll", Group.NAVIGATION, "스크롤", "Scrolling",
                types("WmScrollView", "WmScrollBar"), NavigationExamples::scrolling));
        out.add(new Example("lines", Group.NAVIGATION, "줄 단위 스크롤", "Line scrolling",
                types("WmLineScrollView"), NavigationExamples::lineScrolling));
        out.add(new Example("pointer", Group.NAVIGATION, "핑거마우스", "Finger mouse",
                types("WmPointer"), NavigationExamples::pointer));
    }

    static View tabs(Lab lab) {
        WmPropertySheet sheet = new WmPropertySheet(lab.activity(), lab.regular(), lab.face());
        for (int i = 1; i <= 6; i++) sheet.addPage("Tab " + i, label(lab, "Page " + i));
        return sheet;
    }

    static View wizard(Lab lab) {
        WmWizard wizard = new WmWizard(lab.activity(), lab.regular(), lab.locale(), lab.accent());
        for (int i = 1; i <= 3; i++) {
            LinearLayout page = column(lab);
            add(page, label(lab, lab.t("단계 ", "Step ") + i), ROW);
            EditText edit = new EditText(lab.activity());
            WmControls.input(edit, lab.regular());
            add(page, edit, ROW);
            wizard.addPage(page);
        }
        wizard.setOnFinish(() -> lab.notice(lab.t("완료", "Finished")));
        wizard.setOnCancel(() -> lab.open("home"));
        return wizard;
    }

    /** Every menu row type: command, checked, disabled, separator and submenu. */
    static View menus(Lab lab) {
        LinearLayout rows = column(lab);
        add(rows, button(lab, lab.t("팝업 메뉴 열기", "Open popup menu"), () -> lab.popup("WmRadioMenu",
                new WmRadioMenu(lab.activity(), lab.regular(), new WmMenuItem[] {
                        WmMenuItem.command(10, lab.t("명령", "Command")),
                        WmMenuItem.checked(11, lab.t("선택됨", "Checked"), true),
                        WmMenuItem.command(12, lab.t("사용 안 함", "Disabled")).withEnabled(false),
                        WmMenuItem.separator(),
                        WmMenuItem.submenu(lab.t("하위 메뉴", "Submenu"), WmMenuItem.command(13, "Child"))
                }, "", lab.accent(), id -> lab.notice("ID " + id)))), ROW);
        return scroll(lab, rows);
    }

    /**
     * An applet's soft keys live in the shell. Callbacks receive the command id of the
     * chosen leaf, never a row index, so nested menus need no extra bookkeeping.
     */
    static View shell(Lab lab) {
        LinearLayout rows = column(lab);
        add(rows, label(lab, lab.t("오른쪽 아래 메뉴 키도 같은 명령 메뉴를 엽니다.",
                "The bottom-right Menu key opens the same kind of command menu.")), 64);
        add(rows, button(lab, lab.t("명령 메뉴 열기", "Open command menu"), () -> lab.menu(new WmMenuItem[] {
                WmMenuItem.command(1, lab.t("새로 만들기", "New")),
                WmMenuItem.submenu(lab.t("보기", "View"),
                        WmMenuItem.checked(2, lab.t("목록", "List"), true),
                        WmMenuItem.checked(3, lab.t("아이콘", "Icons"), false)),
                WmMenuItem.separator(),
                WmMenuItem.command(4, lab.t("속성", "Properties"))
        }, id -> lab.notice("Command " + id))), ROW);
        add(rows, button(lab, lab.t("풍선 도움말 열기", "Open bubble"),
                () -> lab.popup(lab.t("알림", "Notice"), label(lab, lab.t("바깥을 누르면 닫힙니다.", "Tap outside to close.")))), ROW);
        return scroll(lab, rows);
    }

    /** A free-standing soft-key bar, for screens that are not WmApplet windows. */
    static View commandBar(Lab lab) {
        LinearLayout rows = column(lab);
        WmCommandBar bar = new WmCommandBar(lab.activity(), lab.regular(), lab.accent());
        bar.setCommand(false, lab.t("완료", "Done"), () -> lab.notice(lab.t("완료", "Done")));
        bar.setMenu(true, lab.t("메뉴", "Menu"), () -> lab.notice(lab.t("메뉴", "Menu")));
        add(rows, label(lab, lab.t("명령 막대는 어느 레이아웃에나 넣을 수 있습니다.",
                "A command bar can sit in any layout.")), 64);
        add(rows, bar, WmMetrics.BAR);
        return scroll(lab, rows);
    }

    static View inputDialog(Lab lab) {
        LinearLayout rows = column(lab);
        add(rows, new WmInputDialog(lab.activity(), lab.regular(), lab.bold(), lab.t("이름", "Name"), lab.accent(), 64, lab::notice), 240);
        return scroll(lab, rows);
    }

    static View messageBox(Lab lab) {
        LinearLayout rows = column(lab);
        add(rows, new WmMessageBox(lab.activity(), lab.regular(), lab.locale(), "WMDroid",
                lab.t("예제 메시지", "Example message"), lab.accent(), () -> lab.notice("OK")), 260);
        return scroll(lab, rows);
    }

    /**
     * WmDialog gives Enter and Escape their dialog meaning: Enter presses the focused or
     * default button, Escape presses Cancel. Register buttons after adding them.
     */
    static View dialog(Lab lab) {
        WmDialog dialog = new WmDialog(lab.activity());
        dialog.setOrientation(LinearLayout.VERTICAL);
        add(dialog, label(lab, lab.t("파일 이름:", "File name:")), ROW);
        EditText name = new EditText(lab.activity());
        WmControls.input(name, lab.regular());
        name.setSingleLine(true);
        add(dialog, name, 48);

        TextView ok = button(lab, "OK", () -> lab.notice("OK: " + name.getText()));
        TextView cancel = button(lab, lab.t("취소", "Cancel"), () -> lab.notice(lab.t("취소", "Cancel")));
        add(dialog, ok, ROW);
        add(dialog, cancel, ROW);
        dialog.setDefaultButton(ok);
        dialog.setCancelButton(cancel);

        LinearLayout rows = column(lab);
        add(rows, dialog, LinearLayout.LayoutParams.WRAP_CONTENT);
        return scroll(lab, rows);
    }

    static View scrolling(Lab lab) {
        LinearLayout rows = column(lab);
        for (int i = 0; i < 100; i++) add(rows, button(lab, "Row " + i, () -> lab.notice("Selected")), ROW);
        return scroll(lab, rows);
    }

    /** Follows the launcher's "Line scrolling" option; with it off this is a plain ScrollView. */
    static View lineScrolling(Lab lab) {
        LinearLayout rows = column(lab);
        for (int i = 0; i < 60; i++) add(rows, label(lab, "Row " + i), 34);
        WmLineScrollView scroll = new WmLineScrollView(lab.activity());
        scroll.addView(rows);
        return scroll;
    }

    /** The pointer sits over its target and turns drags into a cursor and taps into clicks. */
    static View pointer(Lab lab) {
        FrameLayout target = new FrameLayout(lab.activity());
        int[] count = {0};
        TextView click = button(lab, lab.t("클릭 수: 0", "Clicks: 0"), () -> {});
        click.setOnClickListener(view -> click.setText(lab.t("클릭 수: ", "Clicks: ") + (++count[0])));
        target.addView(click, new FrameLayout.LayoutParams(200, 100));
        target.addView(new WmPointer(lab.activity(), target, () -> lab.open("home")),
                new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        return target;
    }
}
