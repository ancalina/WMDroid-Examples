package me.ancal.wmdroid.sample;

import android.content.Context;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import me.ancal.wmdroid.sdk.WmControls;
import me.ancal.wmdroid.sdk.WmScrollView;

/**
 * Searchable list of every public SDK type. Descriptions come from the bundled
 * sdk-api-catalog.json (generated from SDK sources); signatures are read from the
 * loaded AAR by reflection, so they always match the SDK the app was built with.
 */
final class ApiCatalogView extends LinearLayout implements WmControls.BackHandler, WmControls.RestyleListener, WmControls.LanguageListener {
    interface Open {
        void show(String example);
    }

    private final Open open;
    private final JSONArray types;
    /** SDK type name to the example that uses it. */
    private final Map<String, String> examples = new HashMap<>();
    private Typeface font;
    private int selection, face;
    private String language;
    private boolean detail;
    private String query = "";

    ApiCatalogView(Context context, Typeface font, String language, int selection, int face, List<Example> examples, Open open) {
        super(context);
        setOrientation(VERTICAL);
        this.font = font;
        this.language = language;
        this.selection = selection;
        this.face = face;
        this.open = open;
        this.types = read(context);
        for (Example example : examples) {
            for (String type : example.types) this.examples.putIfAbsent(type, example.id);
        }
        list();
    }

    private static JSONArray read(Context context) {
        try (InputStream in = context.getAssets().open("sdk-api-catalog.json")) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            for (int count; (count = in.read(buffer)) != -1; ) bytes.write(buffer, 0, count);
            return new JSONArray(bytes.toString("UTF-8"));
        } catch (IOException | JSONException error) {
            throw new IllegalStateException("Invalid SDK API catalog", error);
        }
    }

    private String t(String korean, String english) {
        return "ko".equals(language) ? korean : english;
    }

    private TextView label(String text) {
        TextView view = WmControls.text(getContext(), font, text);
        view.setPadding(8, 6, 8, 6);
        return view;
    }

    private TextView button(String text, Runnable action) {
        TextView button = label(text);
        WmControls.entry(button, selection);
        button.setOnClickListener(view -> action.run());
        return button;
    }

    private LinearLayout scrolled() {
        LinearLayout rows = new LinearLayout(getContext());
        rows.setOrientation(VERTICAL);
        addView(new WmScrollView(getContext(), rows, LayoutParams.WRAP_CONTENT, face), new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1));
        return rows;
    }

    private void list() {
        detail = false;
        removeAllViews();
        EditText search = new EditText(getContext());
        WmControls.input(search, font);
        search.setSingleLine(true);
        search.setHint(t("API 검색", "Search APIs"));
        search.setText(query);
        addView(search, new LayoutParams(LayoutParams.MATCH_PARENT, 44));
        LinearLayout rows = scrolled();
        Runnable filter = () -> {
            rows.removeAllViews();
            String key = query.toLowerCase(Locale.US);
            for (int i = 0; i < types.length(); i++) {
                JSONObject type = types.optJSONObject(i);
                String name = type.optString("name");
                boolean matches = name.toLowerCase(Locale.US).contains(key)
                        || type.optString("description").toLowerCase(Locale.US).contains(key);
                if (matches) rows.addView(button(name, () -> details(type)), new LayoutParams(LayoutParams.MATCH_PARENT, 44));
            }
        };
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString();
                filter.run();
            }
            @Override public void afterTextChanged(Editable text) {}
        });
        filter.run();
    }

    private void details(JSONObject type) {
        detail = true;
        removeAllViews();
        LinearLayout rows = scrolled();
        String name = type.optString("name");
        rows.addView(label(name));
        rows.addView(label(type.optString("description")));
        String example = examples.get(name);
        if (example != null) {
            TextView button = label(t("예제 열기", "Open example"));
            WmControls.button(button, selection);
            button.setOnClickListener(view -> open.show(example));
            rows.addView(button, new LayoutParams(LayoutParams.MATCH_PARENT, 44));
        }
        List<String> declarations = new ArrayList<>();
        try {
            collect(Class.forName("me.ancal.wmdroid.sdk." + name, false, getContext().getClassLoader()), declarations);
        } catch (ClassNotFoundException | LinkageError error) {
            // Old Android versions cannot load declarations that name newer platform types.
            declarations.add(error.toString());
        }
        Collections.sort(declarations);
        for (String declaration : declarations) {
            TextView view = label(declaration);
            view.setTextIsSelectable(true);
            rows.addView(view);
        }
    }

    private static void collect(Class<?> type, List<String> out) {
        out.add(Modifier.toString(type.getModifiers()) + " " + type.getName());
        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isPublic(field.getModifiers()) && !field.isSynthetic()) out.add(field.toGenericString());
        }
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (Modifier.isPublic(constructor.getModifiers()) && !constructor.isSynthetic()) out.add(constructor.toGenericString());
        }
        for (Method method : type.getDeclaredMethods()) {
            if (Modifier.isPublic(method.getModifiers()) && !method.isSynthetic()) out.add(method.toGenericString());
        }
        for (Class<?> child : type.getDeclaredClasses()) {
            if (Modifier.isPublic(child.getModifiers())) collect(child, out);
        }
    }

    @Override public void onWmRestyle(Typeface regular, Typeface bold, int selection, int tabColor) {
        font = regular;
        this.selection = selection;
        face = tabColor;
    }

    @Override public void onWmLanguageChanged(String language) {
        this.language = language;
    }

    @Override public boolean back() {
        if (!detail) return false;
        list();
        return true;
    }
}
