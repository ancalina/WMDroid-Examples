# WMDroid examples

[한국어](README.ko.md)

Three Android apps built against the published WMDroid SDK AAR. This repository holds no SDK sources and no AAR.

| Project | Android package | Contents |
| --- | --- | --- |
| `sample/` | `me.ancal.wmdroid.sample` | SDK controls, the shell and a Today provider |
| `widgets/` | `me.ancal.wmdroid.widgets` | Weather, transit, public Splatoon 3 schedules and battery Today modules |
| `today-probe/` | `org.example.todayprobe` | Counter and status Today providers |

## UI laboratory

Install [WMDroid-Examples.apk](https://github.com/ancalina/WMDroid-Examples/releases/latest), then open **WMDroid SDK sample → UI laboratory**. It has 54 entries. They use the launcher's font, theme and resource pack, or the SDK defaults when no launcher is installed.

| Group | Examples |
| --- | --- |
| Input | Text, buttons, check boxes, three-state checks, radio buttons, choices, date and time fields, categories, trackbar |
| Navigation | Tabs, wizard, popup menus, submenus, input dialogs, message boxes, scrolling, line scrolling, finger mouse |
| Today | Rows, multi-line text and dividers |
| PIM | Month, week, agenda and year calendars; appointment, task and recurrence editors; task list; attendees; reminders; phone; speed dial; contacts; notes; PWI |
| Messaging | Account picker with unread counts |
| Documents | Folders and document properties |
| Browser | Local HTML, favorites and folder forms |
| Media | Generated five-second tone, playlist, library and properties |
| Feedback | Progress bar, wait cursor, undo and redo history |
| Old-device display | 16-bit colour, unsmoothed VGA pixels and LCD tone for the current window |
| API catalog | All 119 public SDK types with descriptions, signatures and nested types, linked to their examples |

All examples use made-up data. Phone examples never dial. Closing a new-item form discards it. The tone is generated in code, so no audio file ships. PWI templates need a launcher resource pack. The catalog lists declarations; it does not run them. On old Android versions, a declaration that names a missing platform type shows an error in place of its signature.

After an SDK update, regenerate the catalog and check it against that AAR:

```sh
python3 tools/generate_api_catalog.py /path/to/sdk/src/main/java/me/ancal/wmdroid/sdk
python3 tools/check_api_catalog.py libs/WMDroid-sdk.aar
```

## Build

Copy the published `WMDroid-sdk.aar` to `libs/WMDroid-sdk.aar`. You need Java 17, Android SDK `android-35` and a Gradle version that supports Android Gradle Plugin `8.7.3`. There is no Gradle wrapper. Point to the Android SDK with `ANDROID_HOME` or `local.properties`.

```sh
gradle :sample:app:assembleDebug
gradle :widgets:app:assembleDebug
gradle :today-probe:app:assembleDebug
```

Run these from the repository root. APKs are written to `<project>/app/build/outputs/apk/`. Minimum API 14, target API 35. Gradle downloads the pinned `desugar_jdk_libs:2.1.5` and `androidx.multidex:multidex:2.0.1`; offline builds need them in the Gradle cache.

Install an example next to WMDroid and turn its providers on in Today → Items. Each provider is off until you enable it. Some widget data sources need your own settings or API keys. Keep real keys out of source files and provider rows. Microsoft/OEM resource packs are not included. `WmApplet` picks up the launcher's pack in the background.

## License

WMDroid example code and project files are under [WTFPL v2](LICENSE). Keep each project's `LICENSE` and the [NOTICE](NOTICE). The SDK stays under Apache-2.0 with its notices, and dependencies keep their own licenses; their notices are in `runtime-assets/third_party/`. The examples do not claim full Windows Mobile parity or that every network service works on every Android version.
