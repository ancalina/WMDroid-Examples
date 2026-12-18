package me.ancal.wmdroid.sample;

import static me.ancal.wmdroid.sample.Example.types;
import static me.ancal.wmdroid.sample.Views.ROW;
import static me.ancal.wmdroid.sample.Views.add;
import static me.ancal.wmdroid.sample.Views.button;
import static me.ancal.wmdroid.sample.Views.column;
import static me.ancal.wmdroid.sample.Views.label;
import static me.ancal.wmdroid.sample.Views.scroll;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import java.util.Calendar;
import java.util.List;
import me.ancal.wmdroid.sample.Example.Group;
import me.ancal.wmdroid.sdk.*;

/** Text, buttons, choices, dates and the other form controls. */
final class InputExamples {
    private InputExamples() {}

    static void register(List<Example> out) {
        out.add(new Example("controls", Group.INPUT, "공통 컨트롤", "Common controls",
                types("WmControls", "WmThreeStateCheck", "WmTouchFeedback"), InputExamples::controls));
        out.add(new Example("choice", Group.INPUT, "선택기", "Choices",
                types("WmChoice", "WmEditableChoice", "WmComboGlyph", "WmRadioMenu"), InputExamples::choices));
        out.add(new Example("dates", Group.INPUT, "날짜 및 시간 입력", "Date and time input",
                types("WmDateTimeField", "WmCalendarPicker", "WmMonthYearEditor", "WmYearChooser"), InputExamples::dateTime));
        out.add(new Example("datefield", Group.INPUT, "날짜 입력", "Date input",
                types("WmDateField"), InputExamples::date));
        out.add(new Example("categories", Group.INPUT, "범주", "Categories",
                types("WmCategoryPicker", "WmCategoryNameForm"), InputExamples::categories));
        out.add(new Example("boxes", Group.INPUT, "다중 선택", "Multiple selection",
                types("WmBoxSelect"), InputExamples::boxes));
        out.add(new Example("progress", Group.INPUT, "진행률과 트랙바", "Progress and trackbar",
                types("WmProgressBar", "WmTrackBar", "WmWaitCursor"), InputExamples::progress));
        out.add(new Example("history", Group.INPUT, "실행 취소 기록", "Undo history",
                types("WmChangeHistory"), InputExamples::history));
    }

    /** Plain Android widgets become WM controls through the WmControls styling calls. */
    static View controls(Lab lab) {
        LinearLayout rows = column(lab);
        add(rows, label(lab, lab.t("일반 텍스트", "Regular text")), ROW);
        add(rows, WmControls.text(lab.activity(), lab.bold(), lab.t("굵은 텍스트", "Bold text")), ROW);
        add(rows, button(lab, lab.t("버튼", "Button"), () -> lab.notice(lab.t("눌림", "Clicked"))), ROW);
        add(rows, button(lab, lab.t("사용 안 함", "Disabled"), () -> {}), ROW).setEnabled(false);

        EditText edit = new EditText(lab.activity());
        WmControls.input(edit, lab.regular());
        edit.setHint(lab.t("텍스트 입력", "Enter text"));
        add(rows, edit, 48);

        CheckBox check = new CheckBox(lab.activity());
        WmControls.check(check, lab.regular());
        check.setText(lab.t("확인란", "Check box"));
        add(rows, check, ROW);

        RadioGroup radio = new RadioGroup(lab.activity());
        for (int i = 1; i <= 2; i++) {
            RadioButton option = new RadioButton(lab.activity());
            WmControls.radio(option, lab.regular());
            option.setText("Radio " + i);
            radio.addView(option);
        }
        add(rows, radio, LinearLayout.LayoutParams.WRAP_CONTENT);

        WmThreeStateCheck tri = new WmThreeStateCheck(lab.activity(), lab.regular());
        tri.setText(lab.t("세 상태 확인란", "Three-state check"));
        tri.setCheckState(WmThreeStateCheck.INDETERMINATE);
        add(rows, tri, ROW);
        return scroll(lab, rows);
    }

    /** A choice only draws its value; the owner opens the list and reports the pick back. */
    static View choices(Lab lab) {
        LinearLayout rows = column(lab);
        WmChoice choice = new WmChoice(lab.activity(), lab.regular(), new String[] {"Alpha", "Beta", "Gamma"}, 0, lab.accent());
        choice.setOnOpenListener(source -> lab.popup("WmChoice", new WmRadioMenu(lab.activity(), lab.regular(),
                source.choices(), source.selectedIndex(), "", lab.accent(), index -> {
                    source.choose(index);
                    lab.closePopup();
                })));
        add(rows, choice, ROW);

        String[] minutes = {"15", "30", "60"};
        WmEditableChoice editable = new WmEditableChoice(lab.activity(), lab.regular(), minutes, "20", lab.accent());
        editable.setOnOpenListener(source -> lab.popup("WmEditableChoice", new WmRadioMenu(lab.activity(), lab.regular(),
                minutes, -1, "", lab.accent(), index -> {
                    source.setValue(minutes[index]);
                    lab.closePopup();
                })));
        add(rows, editable, ROW);
        return scroll(lab, rows);
    }

    static View dateTime(Lab lab) {
        LinearLayout rows = column(lab);
        WmDateTimeField field = new WmDateTimeField(lab.activity(), lab.regular(), lab.locale(), now(), lab.accent());
        field.setOnDateOpen(source -> {
            WmDateTimeField.Value value = source.dateValue();
            lab.popup("WmCalendarPicker", new WmCalendarPicker(lab.activity(), lab.regular(), lab.bold(), lab.locale(),
                    value.year, value.month, value.day, lab.accent(), (year, month, day) -> {
                        source.setValue(new WmDateTimeField.Value(year, month, day, value.hour, value.minute));
                        lab.closePopup();
                    }));
        });
        int[] hours = {9, 12, 18};
        field.setOnTimeOpen(source -> lab.popup("Time", new WmRadioMenu(lab.activity(), lab.regular(),
                new String[] {"09:00", "12:00", "18:00"}, -1, "", lab.accent(), index -> {
                    WmDateTimeField.Value value = source.dateValue();
                    source.setValue(new WmDateTimeField.Value(value.year, value.month, value.day, hours[index], 0));
                    lab.closePopup();
                })));
        add(rows, field, ROW);
        return scroll(lab, rows);
    }

    static View date(Lab lab) {
        LinearLayout rows = column(lab);
        WmDateField field = new WmDateField(lab.activity(), lab.regular(), lab.locale(), now(), lab.accent());
        field.setOnOpenListener(source -> {
            WmDateTimeField.Value value = source.value();
            lab.popup("Date", new WmCalendarPicker(lab.activity(), lab.regular(), lab.bold(), lab.locale(),
                    value.year, value.month, value.day, lab.accent(), (year, month, day) -> {
                        source.setValue(new WmDateTimeField.Value(year, month, day, 0, 0));
                        lab.closePopup();
                    }));
        });
        add(rows, field, ROW);
        return scroll(lab, rows);
    }

    static View categories(Lab lab) {
        LinearLayout rows = column(lab);
        add(rows, new WmCategoryPicker(lab.activity(), lab.regular(), lab.locale(), new String[] {"Work", "Personal", "Travel"}, "Work"), 300);
        add(rows, new WmCategoryNameForm(lab.activity(), lab.regular(), lab.bold(), lab.accent()), 200);
        return scroll(lab, rows);
    }

    static View boxes(Lab lab) {
        LinearLayout rows = column(lab);
        add(rows, new WmBoxSelect(lab.activity(), lab.regular(), new String[] {"Monday", "Tuesday", "Wednesday", "Thursday"}, 5, true, lab.accent()), 200);
        return scroll(lab, rows);
    }

    /** The trackbar drives the progress bar; the wait cursor animates while it is visible. */
    static View progress(Lab lab) {
        LinearLayout rows = column(lab);
        WmProgressBar bar = new WmProgressBar(lab.activity(), lab.accent());
        bar.setMax(100);
        bar.setProgress(40);
        add(rows, bar, 24);
        // The description is a Korean source key; the sample's i18n file translates it.
        add(rows, new WmTrackBar(lab.activity(), 0, 100, 10, 40, lab.accent(), "진행률 %d%%", lab.language(), bar::setProgress), 60);

        WmWaitCursor wait = new WmWaitCursor(lab.activity());
        wait.setVisibility(View.INVISIBLE);
        add(rows, button(lab, lab.t("대기 커서 켜기/끄기", "Toggle wait cursor"),
                () -> wait.setVisibility(wait.getVisibility() == View.VISIBLE ? View.INVISIBLE : View.VISIBLE)), ROW);
        add(rows, wait, 96);
        return scroll(lab, rows);
    }

    /**
     * WmChangeHistory stores snapshots you give it. Here the snapshot is the field text:
     * record the text before each change, and apply what undo or redo hands back.
     */
    static View history(Lab lab) {
        final int field = 0;
        WmChangeHistory<String> history = new WmChangeHistory<>();
        EditText edit = new EditText(lab.activity());
        WmControls.input(edit, lab.regular());
        edit.setHint(lab.t("입력한 뒤 실행 취소", "Type, then undo"));

        final String[] before = {""};
        final boolean[] applying = {false};
        edit.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable text) {
                if (applying[0]) return;
                history.record(field, before[0]);
                // One undo step per typing run: keep only the state before the first keystroke.
                history.coalesce(field);
                before[0] = text.toString();
            }
        });

        LinearLayout rows = column(lab);
        add(rows, edit, 48);
        add(rows, button(lab, lab.t("실행 취소", "Undo"), () -> {
            if (history.canUndo()) apply(edit, history.undo(f -> edit.getText().toString()), before, applying);
        }), ROW);
        add(rows, button(lab, lab.t("다시 실행", "Redo"), () -> {
            if (history.canRedo()) apply(edit, history.redo(f -> edit.getText().toString()), before, applying);
        }), ROW);
        return scroll(lab, rows);
    }

    private static void apply(EditText edit, WmChangeHistory.Change<String> change, String[] before, boolean[] applying) {
        applying[0] = true;
        edit.setText(change.value);
        edit.setSelection(change.value.length());
        before[0] = change.value;
        applying[0] = false;
    }

    static WmDateTimeField.Value now() {
        Calendar c = Calendar.getInstance();
        return new WmDateTimeField.Value(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH), 9, 30);
    }
}
