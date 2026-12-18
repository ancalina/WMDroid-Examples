package me.ancal.wmdroid.sample;

import android.view.View;

/** One entry of the UI laboratory: where it is listed and which SDK types it shows. */
final class Example {
    interface Factory {
        View create(Lab lab);
    }

    final String id;
    final Group group;
    final String korean;
    final String english;
    /** Simple names of the SDK types this example uses; the API catalog links back to it. */
    final String[] types;
    /** Null for examples that live in {@link SampleActivity}. */
    final Factory factory;

    Example(String id, Group group, String korean, String english, String[] types, Factory factory) {
        this.id = id;
        this.group = group;
        this.korean = korean;
        this.english = english;
        this.types = types;
        this.factory = factory;
    }

    String title(Lab lab) {
        return lab.t(korean, english);
    }

    enum Group {
        INPUT("입력", "Input"),
        NAVIGATION("탐색과 대화상자", "Navigation and dialogs"),
        PIM("일정, 작업, 연락처", "Calendar, tasks and contacts"),
        DOCUMENTS("문서와 브라우저", "Documents and browser"),
        MEDIA("미디어", "Media"),
        SHELL("셸과 시스템", "Shell and system");

        final String korean;
        final String english;

        Group(String korean, String english) {
            this.korean = korean;
            this.english = english;
        }
    }

    static String[] types(String... names) {
        return names;
    }
}
