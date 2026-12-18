# NotesMaker

Part of the [Android sample applications repository](../../README.md).

NotesMaker helps teachers and instructors turn a class into study notes. Record a live session or import an audio file, and the app transcribes it on the device and produces a title, summary, sections and highlights, with the original audio kept as a voice note. Processed sessions are listed on a separate screen, sortable by title or date.

## Status

Milestone 1 of the low-level design build order is in place: the Gradle multi-module skeleton, the whisper.cpp native build, the Room database, Hilt wiring, CI, and the test infrastructure every later milestone builds on.

**UI demo (ADR-36).** The screens are built ahead of the pipeline, so the app can be tried on a phone now:

- **Capture** is the start screen. Record and Import are **simulated**: about two seconds of progress, then a new sample session opens.
- **Sessions** lists every session, sortable by date (newest or oldest first) or title (A to Z or Z to A).
- **Session details** shows title, date, duration, origin, summary, sections and highlights. Voice-note playback is a disabled placeholder.
- **Settings** is a placeholder.

A debug build seeds four sample sessions into an empty database on first launch. All demo code is in `app/src/main/kotlin/dev/notesmaker/app/demo` and is removed when real import, recording and processing land (LLD Section 12, steps 5 and 6).

| Document | Status |
| --- | --- |
| [Product requirements](docs/PRODUCT_REQUIREMENTS.md) | Draft v0.2 |
| [Decision log](docs/DECISIONS.md) | ADR-01 to ADR-36 (ADR-19 and ADR-36 accepted, others proposed) |
| [High-level design](docs/HIGH_LEVEL_DESIGN.md) | Draft v0.3 |
| [Low-level design](docs/LOW_LEVEL_DESIGN.md) | Draft v0.1 |
| [Internal API design](docs/API_DESIGN.md) | Draft v0.1 |
| [whisper.cpp module](engine/whisper/README.md) | Build, tests and upgrade procedure |

Stack: Kotlin 2.2, Jetpack Compose with Material 3, Navigation 3, whisper.cpp 1.9.5 through the NDK, Room, Hilt, coroutines and Flow. DataStore, WorkManager and Media3 arrive with the milestones that need them.

## Modules

| Module | Kind | Holds | Tests |
| --- | --- | --- | --- |
| `:app` | Application | Hilt application, activity, Navigation 3 route keys and back stack, engine set bindings, demo data (ADR-36) | JVM: navigator, demo data; instrumented: Hilt graph, launch, navigation |
| `:core:domain` | JVM | Model, ports, plug-in APIs, `Outcome` and failures, `TitleCollator`, `Observe*` use cases; fakes and contract suites in `testFixtures` | JVM: models, codecs, registry, sorting, use cases, fakes against the contracts |
| `:core:data` | Android | Room schema v1, DAOs, repositories, DI modules | JVM: mappers; instrumented: repository contracts, schema, cascades, indexes |
| `:core:designsystem` | Android, Compose | Theme and shared components | Instrumented: Compose UI |
| `:core:ui` | Android | `UiText`, failure messages, date and duration formats | JVM |
| `:feature:capture` | Android, Compose | Capture screen and ViewModel | JVM: ViewModel; instrumented: Compose UI |
| `:feature:sessions` | Android, Compose | Sessions list with sorting | JVM: ViewModel; instrumented: Compose UI |
| `:feature:session` | Android, Compose | Session details | JVM: ViewModel; instrumented: Compose UI |
| `:feature:settings` | Android, Compose | Placeholder Settings screen | |
| `:engine:whisper` | Android, NDK | whisper.cpp build and JNI bridge | JVM: segment mapping; instrumented: native load |
| `:core:media`, `:core:processing`, `:engine:notes-basic`, `:engine:notes-gemini-nano` | | Empty until their milestone | |

Each feature module's public surface is one Navigation 3 entry builder and one navigator interface (ADR-29). Route keys and the back stack live in `:app`.

Module dependency rules from the HLD are enforced by `./gradlew checkModuleGraph`. Shared build configuration is in the `build-logic` convention plugins.

## Testing

Every port has an in-memory fake in `core/domain/src/testFixtures`, and every repository and plug-in API has a contract suite there (ADR-31). The fakes run the suites on the JVM; the Room repositories run the same suites on a device, so a test written against a fake tells the truth about production. Tests use JUnit 4, kotlin-test, coroutines-test and Turbine, with no mocking library (ADR-35).

## Build and test

With JDK 21 and Android SDK 36, NDK 28.2.13676358 and CMake 3.22.1 installed, from this directory:

```sh
./gradlew checkModuleGraph :build-logic:convention:test   # module rules
./gradlew :core:domain:test testDebugUnitTest            # JVM tests
./gradlew assembleDebug lintDebug                        # APK and lint
./gradlew connectedDebugAndroidTest                      # device or emulator tests
```

CI runs all of these in `.github/workflows/notesmaker.yml`, with the device tests on API 26 and API 35 emulators (ADR-34).
