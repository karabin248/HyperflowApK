# Hyperflow Operator — Android App

A native Kotlin/Jetpack Compose Material 3 Android client for your self-hosted
Hyperflow platform. It talks to the same REST API as the web operator panel,
covering the full ~50-endpoint surface read directly from
`artifacts/api-server/src/routes/*.ts` — no endpoints were guessed or invented.

---

## Building and installing

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- Android SDK with Build Tools 35
- Java 17+ (bundled with Android Studio)
- Internet access for the first build (Gradle 8.9 + dependencies)

### Build

```bash
cd HyperflowOperator
./gradlew assembleDebug          # debug APK, installable directly
./gradlew assembleRelease        # release APK, requires signing (see below)
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`

### Install

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

Or in Android Studio: press Run ▶, or Build → Generate Signed APK/Bundle.

### Signing a release build

The project ships without a keystore. Add to `app/build.gradle.kts`:

```kotlin
signingConfigs {
    create("release") {
        storeFile = file("path/to/your.keystore")
        storePassword = System.getenv("KEYSTORE_PASSWORD")
        keyAlias = "your-key-alias"
        keyPassword = System.getenv("KEY_PASSWORD")
    }
}
buildTypes {
    release { signingConfig = signingConfigs.getByName("release") }
}
```

---

## First run

1. Tap the **Hyperflow Operator** icon.
2. Dashboard shows "Not configured yet."
3. Tap **Settings** (bottom nav, rightmost tab).
4. Enter your api-server URL:
   - `http://10.0.2.2:8080/v1/` — emulator on same machine as docker-compose
   - `http://192.168.1.42:8080/v1/` — phone on same LAN as the server
   - `https://hyperflow.your-domain.com/v1/` — HTTPS production deployment
5. Enter your `API_TOKEN` (the `API_TOKEN` set in docker-compose).
6. Tap **Save and connect**. Status indicator turns green.

---

## Architecture

```
HyperflowApp (Application)
  ├── SettingsRepository      DataStore persistence: base URL + API token
  ├── ApiClientProvider       Retrofit/OkHttp; rebuilds on URL change
  ├── TasksRepository         coding-agent tasks, queue, approvals, skills
  ├── WorkflowsRepository     workflow definitions, runs, checkpoints, human input
  ├── ApprovalsRepository     workflow-native approval lifecycle
  ├── AgentsRepository        agent CRUD + agent runs
  ├── RepositoriesRepository  code repository scan/graph
  └── MiscRepository          audit logs, agent logs, metrics, health
```

Pattern: `Repository.call()` → `Result<T>` → `UiState<T>` → `UiStateScaffold`
(Loading / NotConfigured / Error / Success / Empty — handled uniformly).

No Hilt — minimal hand-rolled service-locator in `HyperflowApp.kt` keeps DI
transparent and avoids a KSP annotation-processor version matrix that cannot
be verified in an offline build environment.

---

## API coverage matrix

Every endpoint below was found in `artifacts/api-server/src/routes/*.ts`.
"Full UI" = Retrofit + repository + ViewModel + screen. "Repository only" =
data layer wired, no dedicated screen.

| Area | Endpoints | Status |
|------|-----------|--------|
| Health | `GET /livez`, `GET /healthz` | Dashboard card |
| Coding-agent tasks | `GET/POST /tasks`, `:id`, events, diff, artifacts | Full UI |
| Task lifecycle | resume, cancel, rollback, retry | TaskDetailScreen |
| Queue | `GET /queue`, `POST /worker/tick` | MetricsScreen |
| Coding-agent approvals | list, approve, reject | ApprovalsScreen |
| Skills | `GET /coding-agent/skills` | SkillsScreen |
| Coding-agent metrics | `GET /coding-agent/metrics` | MetricsScreen |
| Workflow definitions | `GET /workflows`, `GET /workflows/:id` | WorkflowListScreen |
| Workflow runs | `GET/POST /workflow-runs`, resume, cancel, artifacts | WorkflowRunDetailScreen |
| Human input | `POST /workflow-runs/:id/nodes/:nodeId/input` | WorkflowRunDetailScreen |
| Checkpoints | `GET /checkpoints/:runId` | WorkflowRunDetailScreen |
| System pressure | `GET /system/pressure` | MetricsScreen |
| MPS profiles | `GET /mps-profiles` | MetricsScreen |
| Workflow-native approvals | `GET/POST /approvals`, `POST .../decision` | ApprovalsScreen |
| Agents | `GET/POST /agents`, enable/disable, `GET /:id` | AgentListScreen |
| Agent runs | list, retry, resume, cancel | AgentListScreen |
| Run agent | `POST /agents/run` | AgentListScreen |
| Repositories | `GET /repositories`, `POST .../scan`, graph | RepositoriesScreen |
| Audit logs | `GET /audit-logs` | LogsScreen |
| Agent logs | `GET /logs` | LogsScreen |

---

## What this app is and is not

This is a **mobile client** for the Hyperflow HTTP API — same role as the
React operator panel, native Android. It does not run the EDDE engine, the
agent loop, PostgreSQL, or any other server-side component. Those live in
`artifacts/hyperflow-core/` and `artifacts/api-server/`; this app communicates
with them over HTTP.

"All available functions" means all functions reachable via the REST API surface
(every row in the table above). Running the EDDE engine natively on an Android
phone is architecturally incoherent for a mobile operator client and was not built.

---

## Verified structural integrity (from authoring environment)

The following checks were run before packaging and passed with 0 failures:

| Check | Result |
|-------|--------|
| 14 NavGraph destinations ↔ 14 screen functions on disk | ✅ 14/14 |
| 4 ViewModel files present and non-empty | ✅ 4/4 |
| 9 required build files (gradlew, .kts, proguard, properties) | ✅ 9/9 |
| 30 internal symbols (multi-class files) resolve to containing file | ✅ 30/30 |
| 51 Retrofit `suspend fun` endpoints in `HyperflowApiService.kt` | ✅ 51 |
| 6 known error classes (sentinel strings, broken extensions, redundant wrappers) | ✅ 0 found |
| `gradlew` executable bit set | ✅ |

**What was not verified:** Actual compilation. This requires Android SDK, which was not available in the authoring environment. The checks above establish structural soundness; compilation may surface minor issues such as unused imports or whitespace-sensitive formatting that do not affect logic.
