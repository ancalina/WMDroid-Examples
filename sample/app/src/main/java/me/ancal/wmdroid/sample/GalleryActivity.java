package me.ancal.wmdroid.sample;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import me.ancal.wmdroid.sdk.*;

/**
 * The UI laboratory: a list of examples grouped by topic. Each example is a static method
 * in one of the *Examples classes; this activity only lists them and hosts the open one.
 * Edits stay inside the example and never touch personal records.
 */
public final class GalleryActivity extends WmApplet implements Lab {
    static final String HOME = "home", API = "api";
    private static final int TEAL = 0xff149ca7, TEAL_FACE = 0xffc9e7e9;

    private final List<Example> examples = all();
    private final List<Runnable> cleanups = new ArrayList<>();
    private String language = "en";
    private String selected = HOME;
    private View live;

    /** Every example, in list order. */
    static List<Example> all() {
        List<Example> out = new ArrayList<>();
        InputExamples.register(out);
        NavigationExamples.register(out);
        PimExamples.register(out);
        DocumentExamples.register(out);
        MediaExamples.register(out);
        ShellExamples.register(out);
        return Collections.unmodifiableList(out);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        language = WmStrings.language(this, getIntent().getStringExtra(LANGUAGE));
        open(state == null ? getIntent().getStringExtra("demo") : state.getString("demo", HOME));
    }

    // The launcher changed its font, colour or language: restyle in place, keeping edits.
    @Override protected void onShellStateChanged(WmShell.State state) {
        language = state.language;
        if (live == null) return;
        WmControls.restyleTree(live, regular, bold, accent(), face());
        WmControls.localizeTree(live, language);
        if (HOME.equals(selected)) open(HOME);
        else caption(title(selected));
    }

    // A new resource pack can change icons drawn at creation time; rebuild the example.
    @Override protected void onResourcesChanged() {
        open(selected);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putString("demo", selected);
        super.onSaveInstanceState(out);
    }

    @Override public void onBackPressed() {
        if (HOME.equals(selected)) {
            super.onBackPressed();
        } else if (live == null || !WmControls.back(live)) {
            open(HOME);
        }
    }

    @Override protected void onPause() {
        if (live instanceof WmBrowserView) ((WmBrowserView) live).pause();
        super.onPause();
    }

    @Override protected void onResume() {
        super.onResume();
        if (live instanceof WmBrowserView) ((WmBrowserView) live).resume();
    }

    @Override protected void onDestroy() {
        leave();
        super.onDestroy();
    }

    // ---- Lab ----

    @Override public Activity activity() { return this; }
    @Override public Typeface regular() { return regular; }
    @Override public Typeface bold() { return bold; }
    @Override public int accent() { return shade(TEAL); }
    @Override public int face() { return shade(TEAL_FACE); }
    @Override public String language() { return language; }
    @Override public Locale locale() { return WmStrings.locale(language); }
    @Override public String t(String korean, String english) { return "ko".equals(language) ? korean : english; }
    @Override public void notice(String message) { Toast.makeText(this, message, Toast.LENGTH_SHORT).show(); }
    @Override public void popup(String caption, View body) { showPopup(caption, body, 444, 240); }
    @Override public void closePopup() { dismissPopup(); }
    @Override public void menu(WmMenuItem[] items, WmRadioMenu.Selection action) { showCommandMenu(true, items, action); }
    @Override public void onLeave(Runnable cleanup) { cleanups.add(cleanup); }

    @Override public void open(String id) {
        Example example = find(id);
        if (example != null && example.factory == null) {
            // Examples that need storage live in SampleActivity.
            startActivity(new Intent(this, SampleActivity.class)
                    .putExtra("example", example.id.substring("old_".length()))
                    .putExtra(LANGUAGE, language));
            overridePendingTransition(0, 0);
            return;
        }
        leave();
        dismissPopup();
        selected = example == null && !API.equals(id) ? HOME : id;
        content.removeAllViews();
        caption(title(selected));
        Runnable up = () -> {
            if (HOME.equals(selected)) finish();
            else open(HOME);
        };
        closeButton(false, up);
        softKeys(t("뒤로", "Back"), up, t("메뉴", "Menu"), null);
        softKeyMenu(true, t("메뉴", "Menu"), () -> menu(new WmMenuItem[] {
                WmMenuItem.command(1, t("실험실", "Laboratory")),
                WmMenuItem.command(2, t("전체 API", "All APIs")),
                WmMenuItem.command(3, t("닫기", "Close")),
        }, command -> {
            if (command == 1) open(HOME);
            if (command == 2) open(API);
            if (command == 3) finish();
        }));
        live = HOME.equals(selected) ? home()
                : API.equals(selected) ? new ApiCatalogView(this, regular, language, accent(), face(), examples, this::open)
                : example.factory.create(this);
        content.addView(live, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        WmControls.localizeTree(live, language);
    }

    private void leave() {
        for (Runnable cleanup : cleanups) cleanup.run();
        cleanups.clear();
    }

    private Example find(String id) {
        for (Example example : examples) if (example.id.equals(id)) return example;
        return null;
    }

    private String title(String id) {
        if (API.equals(id)) return t("전체 API", "All APIs");
        Example example = find(id);
        return example == null ? t("UI 실험실", "UI laboratory") : example.title(this);
    }

    /** Group headings, then one button per example. */
    private View home() {
        LinearLayout rows = Views.column(this);
        Example.Group group = null;
        for (Example example : examples) {
            if (example.group != group) {
                group = example.group;
                TextView heading = WmControls.text(this, bold, t(group.korean, group.english));
                heading.setPadding(WmMetrics.INSET, 0, WmMetrics.INSET, 0);
                Views.add(rows, heading, Views.ROW);
            }
            Views.add(rows, Views.button(this, example.title(this), () -> open(example.id)), Views.ROW);
        }
        Views.add(rows, Views.button(this, t("전체 API", "All APIs"), () -> open(API)), Views.ROW);
        return Views.scroll(this, rows);
    }
}
