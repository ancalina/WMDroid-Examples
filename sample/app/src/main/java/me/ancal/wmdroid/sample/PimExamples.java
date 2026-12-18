package me.ancal.wmdroid.sample;

import static me.ancal.wmdroid.sample.Example.types;
import static me.ancal.wmdroid.sample.InputExamples.now;
import static me.ancal.wmdroid.sample.Views.add;
import static me.ancal.wmdroid.sample.Views.column;
import static me.ancal.wmdroid.sample.Views.label;
import static me.ancal.wmdroid.sample.Views.scroll;

import android.view.View;
import android.widget.LinearLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import me.ancal.wmdroid.sample.Example.Group;
import me.ancal.wmdroid.sdk.*;

/** Calendar, tasks, phone, contacts and messaging clients. The owner always keeps the data. */
final class PimExamples {
    private PimExamples() {}

    static void register(List<Example> out) {
        // These four open in SampleActivity, which also stores its edits.
        out.add(new Example("old_week", Group.PIM, "주 보기", "Week view",
                types("WmCalendarView", "WmCalendarHeader", "WmCalendarDuration", "WmCalendarSymbols"), null));
        out.add(new Example("old_agenda", Group.PIM, "일정 목록", "Agenda", types("WmAgendaView"), null));
        out.add(new Example("old_year", Group.PIM, "연도 보기", "Year view", types("WmYearView"), null));
        out.add(new Example("month", Group.PIM, "월 보기", "Month view", types("WmMonthView"), PimExamples::month));
        out.add(new Example("month_calendar", Group.PIM, "월 선택 달력", "Month calendar",
                types("WmMonthCalendar", "WmMonthCalendarHeader"), PimExamples::monthCalendar));
        out.add(new Example("lunar", Group.PIM, "음력 날짜", "Lunar date", types("WmLunarCalendar"), PimExamples::lunar));
        out.add(new Example("old_appointment", Group.PIM, "약속 편집", "Appointment editor",
                types("WmAppointmentEditor", "WmAppointmentText"), null));
        out.add(new Example("old_recurrence", Group.PIM, "되풀이 편집", "Recurrence editor",
                types("WmRecurrenceEditor", "WmRecurrenceChoice", "WmRecurrenceRule"), null));
        out.add(new Example("attendees", Group.PIM, "참석자", "Attendees", types("WmAttendeesView"), PimExamples::attendees));
        out.add(new Example("reminder", Group.PIM, "미리 알림", "Reminders",
                types("WmReminder", "WmAppointmentReminder"), PimExamples::reminder));
        out.add(new Example("calendar_general", Group.PIM, "일정 일반 옵션", "Calendar general options",
                types("WmCalendarGeneralOptions", "WmCalendarOptionsLayout"), PimExamples::calendarGeneral));
        out.add(new Example("calendar_appointments", Group.PIM, "약속 옵션", "Appointment options",
                types("WmCalendarAppointmentsOptions"), PimExamples::calendarAppointments));
        out.add(new Example("tasks", Group.PIM, "작업 목록", "Task list", types("WmTasksView"), PimExamples::tasks));
        out.add(new Example("task", Group.PIM, "작업 편집", "Task editor", types("WmTaskEditor"), PimExamples::task));
        out.add(new Example("clock", Group.PIM, "시계 패널", "Clock panel", types("WmClockPanel", "WmTimeFormat"), PimExamples::clock));
        out.add(new Example("old_phone", Group.PIM, "전화", "Phone", types("WmPhoneView", "WmPhoneKeypad"), null));
        out.add(new Example("speeddial", Group.PIM, "단축 다이얼", "Speed dial", types("WmSpeedDialView"), PimExamples::speedDial));
        out.add(new Example("old_contacts", Group.PIM, "연락처", "Contacts",
                types("WmContactsView", "WmContactDetailsView", "WmContactSummaryView", "WmCharacterSearch"), null));
        out.add(new Example("subcard", Group.PIM, "연락처 상세 카드", "Contact subcard",
                types("WmContactSubcardView"), PimExamples::subcard));
        out.add(new Example("accounts", Group.PIM, "메시징 계정", "Messaging accounts",
                types("WmAccountsView"), PimExamples::accounts));
    }

    static View month(Lab lab) {
        WmMonthView month = new WmMonthView(lab.activity(), lab.regular(), lab.bold(), lab.locale());
        month.setMonth(now().year, now().month);
        month.setOnDayClickListener((year, m, day) -> lab.notice(year + "-" + m + "-" + day));
        return month;
    }

    static View monthCalendar(Lab lab) {
        WmMonthCalendar month = new WmMonthCalendar(lab.activity(), lab.regular(), lab.bold(), lab.locale());
        month.setMonth(now().year, now().month);
        month.setOnDateListener((year, m, day) -> lab.notice(year + "-" + m + "-" + day));
        return month;
    }

    /** The lunar table ships in the Korean ROM resource pack; without that pack there is nothing to convert. */
    static View lunar(Lab lab) {
        LinearLayout rows = column(lab);
        String text;
        try {
            WmLunarCalendar lunar = WmLunarCalendar.load(WmResources.prepare(lab.activity()));
            if (lunar == null) {
                text = lab.t("한국어 ROM 리소스팩이 있어야 음력을 표시합니다.", "A Korean ROM resource pack is needed for lunar dates.");
            } else {
                Calendar today = Calendar.getInstance();
                WmLunarCalendar.Date date = lunar.convert(today.get(Calendar.YEAR), today.get(Calendar.MONTH) + 1, today.get(Calendar.DAY_OF_MONTH));
                text = date == null ? lab.t("표 범위 밖의 날짜입니다.", "Date outside the table.")
                        : lab.t("오늘은 음력 ", "Today is lunar ") + date.year + "-" + date.month + "-" + date.day
                                + (date.leapMonth ? lab.t(" (윤달)", " (leap month)") : "") + "\n" + lunar.caption(date);
            }
        } catch (IOException error) {
            text = error.getMessage();
        }
        add(rows, label(lab, text), 120);
        return scroll(lab, rows);
    }

    static View attendees(Lab lab) {
        WmAttendeesView attendees = new WmAttendeesView(lab.activity(), lab.regular(), lab.bold(), lab.language(), lab.accent());
        attendees.setEntries(new WmAttendeesView.Entry[] {
                new WmAttendeesView.Entry("a", "Alex Example", "alex@example.com", WmAttendeesView.Group.ORGANIZER, WmAttendeesView.Mark.NONE),
                new WmAttendeesView.Entry("b", "Sam Example", "sam@example.com", WmAttendeesView.Group.REQUIRED, WmAttendeesView.Mark.CHECK),
                new WmAttendeesView.Entry("c", "Kim Example", "kim@example.com", WmAttendeesView.Group.REQUIRED, WmAttendeesView.Mark.QUESTION),
                new WmAttendeesView.Entry("d", "Lee Example", "lee@example.com", WmAttendeesView.Group.OPTIONAL, WmAttendeesView.Mark.CROSS),
        });
        return attendees;
    }

    static View reminder(Lab lab) {
        return new WmAppointmentReminder(lab.activity(), lab.regular(), lab.locale(), new WmReminder(true, 15, WmReminder.MINUTES), lab.accent());
    }

    static View calendarGeneral(Lab lab) {
        return new WmCalendarGeneralOptions(lab.activity(), lab.regular(), lab.bold(), lab.locale(),
                new WmCalendarGeneralOptions.Options(0, Calendar.MONDAY, 5, true, true), lab.accent(), value -> lab.notice("Changed"));
    }

    static View calendarAppointments(Lab lab) {
        WmCalendarAppointmentsOptions options = new WmCalendarAppointmentsOptions(lab.activity(), lab.regular(), lab.bold(), lab.locale(),
                new WmCalendarAppointmentsOptions.Options(true, 15, 0, 63), lab.accent(), value -> lab.notice("Changed"));
        options.setAccounts(new String[] {"local"}, new String[] {"Local sample"}, "local", lab::notice);
        return options;
    }

    /**
     * WmTasksView never edits an entry. Each callback changes the owner's list, then hands
     * the view a fresh array. Keep your own index in Entry.index to find the record again.
     */
    static View tasks(Lab lab) {
        List<WmTasksView.Entry> tasks = new ArrayList<>(Arrays.asList(
                new WmTasksView.Entry(0, "Call the office", 1, false, WmTasksView.shortDate(lab.locale(), "2026-12-01"), true),
                new WmTasksView.Entry(1, "Buy batteries", 0, true, "", false),
                new WmTasksView.Entry(2, "Back up contacts", -1, false, "", false)));
        WmTasksView[] view = new WmTasksView[1];
        view[0] = new WmTasksView(lab.activity(), lab.regular(), lab.bold(), lab.accent(), new WmTasksView.Listener() {
            @Override public void toggle(WmTasksView.Entry entry, boolean done) {
                tasks.set(entry.index, new WmTasksView.Entry(entry.index, entry.title, entry.priority, done, entry.due, entry.overdue));
                view[0].setEntries(tasks.toArray(new WmTasksView.Entry[0]));
            }

            @Override public void open(WmTasksView.Entry entry) {
                lab.notice(entry.title);
            }

            @Override public void add(String subject) {
                tasks.add(new WmTasksView.Entry(tasks.size(), subject, 0, false, "", false));
                view[0].setEntries(tasks.toArray(new WmTasksView.Entry[0]));
            }

            @Override public void hold(WmTasksView.Entry entry, View anchor, int x, int y) {
                lab.notice(lab.t("길게 누름: ", "Held: ") + entry.title);
            }
        });
        view[0].setOptions(true, true);
        view[0].setEntries(tasks.toArray(new WmTasksView.Entry[0]));
        return view[0];
    }

    static View task(Lab lab) {
        return new WmTaskEditor(lab.activity(), lab.regular(), lab.locale(),
                new WmTaskEditor.Value("SDK task", 0, false, now(), now(), "Work", 0, "Editable sample"), lab.accent(), lab.face());
    }

    static View clock(Lab lab) {
        return new WmClockPanel(lab.activity(), lab.regular(), lab.language());
    }

    static View speedDial(Lab lab) {
        return new WmSpeedDialView(lab.activity(), lab.regular(), lab.bold(), lab.accent(), new WmSpeedDialView.Entry[] {
                new WmSpeedDialView.Entry(2, "Example", "010-0000-0000"),
                new WmSpeedDialView.Entry(3, "Work", "02-000-0000"),
        });
    }

    static View subcard(Lab lab) {
        return new WmContactSubcardView(lab.activity(), lab.regular(), 0,
                new String[] {"Prefix", "First", "Middle", "Last", "Suffix", "Nickname"},
                new String[] {"", "Alex", "", "Example", "", "SDK"}, lab.accent());
    }

    /** Icons are optional; pass 32 by 32 bitmaps, for example from WmResources.iconBitmap. */
    static View accounts(Lab lab) {
        WmAccountsView accounts = new WmAccountsView(lab.activity(), lab.regular(), lab.accent(), index -> lab.notice("Account " + index));
        accounts.setAccounts(new WmAccountsView.Account[] {
                new WmAccountsView.Account(lab.t("문자", "Text Messages"), "",
                        WmResources.iconBitmap(lab.activity(), "messaging/sms.png", 32, 32, "✉"), 3),
                new WmAccountsView.Account("Outlook E-mail", "",
                        WmResources.iconBitmap(lab.activity(), "messaging/outlook.png", 32, 32, "✉"), 0),
                new WmAccountsView.Account(lab.t("전자 메일 설정", "Setup E-mail"), lab.t("계정을 추가합니다", "Add an account"),
                        WmResources.iconBitmap(lab.activity(), "messaging/new-account.png", 32, 32, "+"), 0),
        });
        return accounts;
    }
}
