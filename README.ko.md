# WMDroid 예제

[English](README.md)

공개 WMDroid SDK AAR로 빌드하는 Android 앱 세 개입니다. 이 저장소에는 SDK 소스와 AAR가 없습니다.

| 프로젝트 | Android 패키지 | 내용 |
| --- | --- | --- |
| `sample/` | `me.ancal.wmdroid.sample` | SDK 컨트롤, 셸, Today 제공자 |
| `widgets/` | `me.ancal.wmdroid.widgets` | 날씨, 대중교통, 공개 Splatoon 3 일정, 배터리 Today 모듈 |
| `today-probe/` | `org.example.todayprobe` | 카운터와 상태 Today 제공자 |

## UI 실험실

[WMDroid-Examples.apk](https://github.com/ancalina/WMDroid-Examples/releases/latest)를 설치하고 **WMDroid SDK sample → UI 실험실**을 여세요. 항목은 54개입니다. 런처의 글꼴, 테마, 리소스팩을 따르고, 런처가 없으면 SDK 기본값을 씁니다.

| 분류 | 예제 |
| --- | --- |
| 입력 | 텍스트, 버튼, 확인란, 세 상태 확인란, 라디오 버튼, 선택기, 날짜와 시간 입력, 범주, 트랙바 |
| 탐색 | 탭, 마법사, 팝업 메뉴, 하위 메뉴, 입력 대화상자, 메시지 상자, 스크롤, 줄 단위 스크롤, 핑거마우스 |
| Today | 행, 여러 줄 텍스트, 구분선 |
| PIM | 월, 주, 목록, 연도 달력, 약속, 작업, 되풀이 편집, 작업 목록, 참석자, 미리 알림, 전화, 단축 다이얼, 연락처, 메모, PWI |
| 메시징 | 읽지 않은 개수를 표시하는 계정 선택 화면 |
| 문서 | 폴더와 문서 속성 |
| 브라우저 | 로컬 HTML, 즐겨찾기와 폴더 편집 |
| 미디어 | 코드로 만든 5초 음원, 재생 목록, 라이브러리, 속성 |
| 피드백 | 진행률 표시줄, 대기 커서, 실행 취소와 다시 실행 기록 |
| 옛 기기 표시 | 현재 창에 16비트 색, 보간 없는 VGA 픽셀, LCD 색감 적용 |
| API 색인 | 공개 SDK 타입 119개의 설명, 선언, 중첩 타입과 관련 예제 링크 |

모든 예제는 가상 데이터를 씁니다. 전화 예제는 실제로 걸지 않습니다. 새 항목 입력 화면을 닫으면 내용은 저장되지 않습니다. 음원은 코드에서 만들기 때문에 오디오 파일이 들어 있지 않습니다. PWI 템플릿은 런처 리소스팩이 있어야 합니다. 색인은 선언을 보여 줄 뿐 실행하지는 않습니다. 오래된 Android에 없는 플랫폼 타입을 쓰는 선언은 시그니처 대신 오류를 표시합니다.

SDK를 업데이트하면 색인을 다시 만들고 그 AAR과 대조하세요.

```sh
python3 tools/generate_api_catalog.py /path/to/sdk/src/main/java/me/ancal/wmdroid/sdk
python3 tools/check_api_catalog.py libs/WMDroid-sdk.aar
```

## 빌드

공개 `WMDroid-sdk.aar`를 `libs/WMDroid-sdk.aar`로 복사하세요. Java 17, Android SDK `android-35`, Android Gradle Plugin `8.7.3`을 지원하는 Gradle이 필요합니다. Gradle wrapper는 없습니다. Android SDK 경로는 `ANDROID_HOME`이나 `local.properties`로 지정하세요.

```sh
gradle :sample:app:assembleDebug
gradle :widgets:app:assembleDebug
gradle :today-probe:app:assembleDebug
```

저장소 최상위에서 실행합니다. APK는 `<project>/app/build/outputs/apk/`에 생깁니다. 최소 API 14, 대상 API 35입니다. Gradle이 고정 버전 `desugar_jdk_libs:2.1.5`와 `androidx.multidex:multidex:2.0.1`을 내려받으며, 오프라인으로 빌드하려면 Gradle 캐시에 있어야 합니다.

예제를 WMDroid와 함께 설치하고 Today → 항목에서 제공자를 켜세요. 제공자는 직접 켜기 전까지 꺼져 있습니다. 일부 위젯 데이터 소스는 사용자 설정이나 API 키가 필요합니다. 실제 키를 소스나 제공자 행에 넣지 마세요. Microsoft/OEM 리소스팩은 들어 있지 않습니다. `WmApplet`은 런처의 팩을 백그라운드에서 반영합니다.

## 라이선스

WMDroid 예제 코드와 프로젝트 파일은 [WTFPL v2](LICENSE)를 따릅니다. 각 프로젝트의 `LICENSE`와 [NOTICE](NOTICE)를 유지하세요. SDK는 Apache-2.0과 그 고지를 유지하고, 의존성은 각자의 라이선스를 따릅니다. 의존성 고지는 `runtime-assets/third_party/`에 있습니다. 이 예제는 Windows Mobile과 완전히 같다거나, 모든 네트워크 서비스가 모든 Android 버전에서 동작한다고 주장하지 않습니다.
