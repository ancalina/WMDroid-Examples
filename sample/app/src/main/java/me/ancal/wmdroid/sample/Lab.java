package me.ancal.wmdroid.sample;

import android.app.Activity;
import android.graphics.Typeface;
import android.view.View;
import java.util.Locale;
import me.ancal.wmdroid.sdk.WmMenuItem;
import me.ancal.wmdroid.sdk.WmRadioMenu;

/**
 * What an example may use from the hosting applet.
 *
 * {@link GalleryActivity} implements this so each example stays a plain function from
 * the current theme to a view. Your own {@code WmApplet} has the same values as fields
 * ({@code regular}, {@code bold}, {@code accent}) and protected methods.
 */
interface Lab {
    Activity activity();

    /** Launcher font, or the SDK default when no launcher is installed. */
    Typeface regular();

    Typeface bold();

    /** Selection colour, already tinted to the launcher theme. */
    int accent();

    /** Light face colour used behind lists and tabs. */
    int face();

    /** "ko" or "en", following the launcher. */
    String language();

    Locale locale();

    /** Picks the string for the current language. */
    String t(String korean, String english);

    /** Short feedback for an example action. */
    void notice(String message);

    /** Shows a WM bubble under the title bar, as {@code WmApplet.showPopup} does. */
    void popup(String caption, View body);

    void closePopup();

    /** Opens a soft-key command menu, as {@code WmApplet.showCommandMenu} does. */
    void menu(WmMenuItem[] items, WmRadioMenu.Selection action);

    /** Opens another example by id. */
    void open(String id);

    /** Runs when the user leaves this example; release players and listeners here. */
    void onLeave(Runnable cleanup);
}
