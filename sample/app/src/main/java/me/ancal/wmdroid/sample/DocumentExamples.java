package me.ancal.wmdroid.sample;

import static me.ancal.wmdroid.sample.Example.types;

import android.view.View;
import java.util.List;
import me.ancal.wmdroid.sample.Example.Group;
import me.ancal.wmdroid.sdk.*;

/** Notes, documents and the browser. The owner stores files and favorites. */
final class DocumentExamples {
    private DocumentExamples() {}

    static void register(List<Example> out) {
        // Notes and PWI open in SampleActivity, which keeps its own sample folder.
        out.add(new Example("old_notes", Group.DOCUMENTS, "메모", "Notes", types("WmNotesView"), null));
        out.add(new Example("old_pwi", Group.DOCUMENTS, "PWI 문서", "PWI document",
                types("WmPwiView", "WmPwiDocument", "WmPwiLayout", "WmPwiTextLayout"), null));
        out.add(new Example("folders", Group.DOCUMENTS, "문서 폴더", "Document folders",
                types("WmDocumentFolders"), DocumentExamples::folders));
        out.add(new Example("documents", Group.DOCUMENTS, "문서 속성", "Document properties",
                types("WmDocumentProperties"), DocumentExamples::properties));
        out.add(new Example("browser", Group.DOCUMENTS, "브라우저", "Browser",
                types("WmBrowserView"), DocumentExamples::browser));
        out.add(new Example("favorites", Group.DOCUMENTS, "즐겨찾기 목록", "Favorites list",
                types("WmBrowserFavoritesView"), DocumentExamples::favorites));
        out.add(new Example("favorite", Group.DOCUMENTS, "즐겨찾기 편집", "Favorite editor",
                types("WmBrowserFavoriteForm"), DocumentExamples::favorite));
        out.add(new Example("folder", Group.DOCUMENTS, "폴더 편집", "Folder editor",
                types("WmBrowserFolderForm"), DocumentExamples::folder));
    }

    static View folders(Lab lab) {
        WmDocumentFolders folders = new WmDocumentFolders(lab.activity(), lab.regular(), lab.bold(), lab.accent(), new WmDocumentFolders.Listener() {
            @Override public void command(int command, String folder) {
                lab.notice("Command " + command + ": " + folder);
            }

            @Override public void rename(String folder, String name) {
                lab.notice(folder + ": " + name);
            }
        });
        folders.setFolders(new WmNotesView.Folder[] {
                new WmNotesView.Folder("examples", "Examples"),
                new WmNotesView.Folder("work", "Work"),
        }, "examples");
        return folders;
    }

    static View properties(Lab lab) {
        return new WmDocumentProperties(lab.activity(), lab.regular(), lab.locale(), "Example.txt",
                new String[] {"Documents", "Work"}, 0, new String[] {"Device"}, 0, "128 bytes", "2026-10-13", "Text", lab.accent());
    }

    /** The browser wraps an Android WebView; pause, resume and close it with the activity. */
    static View browser(Lab lab) {
        WmBrowserView browser = new WmBrowserView(lab.activity(), lab.regular());
        browser.webView().loadData("<h1>WMDroid</h1><p>Local HTML example</p><input placeholder='Type here'>", "text/html", "UTF-8");
        lab.onLeave(browser::close);
        return browser;
    }

    static View favorites(Lab lab) {
        WmBrowserFavoritesView favorites = new WmBrowserFavoritesView(lab.activity(), lab.regular(), lab.accent(), entry -> lab.notice(entry.name));
        favorites.setEntries(new WmBrowserFavoritesView.Entry[] {
                new WmBrowserFavoritesView.Entry("folder", "Examples", true),
                new WmBrowserFavoritesView.Entry("site", "WMDroid", false),
        });
        return favorites;
    }

    static View favorite(Lab lab) {
        return new WmBrowserFavoriteForm(lab.activity(), lab.regular(), "WMDroid", "https://github.com/ancalina/WMDroid",
                new String[] {"Favorites", "Work"}, 0, lab.accent());
    }

    static View folder(Lab lab) {
        return new WmBrowserFolderForm(lab.activity(), lab.regular(), "Example");
    }
}
