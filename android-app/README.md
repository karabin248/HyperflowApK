# Hyperflow Operator Android App

Modern Android application built with Kotlin and Jetpack Compose for managing Hyperflow operations.

## Features

- **Dashboard**: Overview of all operations
- **Tasks Management**: Create, view, and manage tasks
- **Agents**: Manage workflow agents
- **Workflows**: Define and execute workflows
- **Approvals**: Approval management system
- **Repositories**: Git repository management
- **Metrics**: Real-time metrics and analytics
- **Settings**: Application configuration
- **Logging**: Comprehensive logging system

## Tech Stack

- **Kotlin**: Modern Android development language
- **Jetpack Compose**: Modern UI framework
- **MVVM Architecture**: Separation of concerns
- **Retrofit**: HTTP client for API calls
- **Dark Mode Support**: Full night mode support

## Building

```bash
./gradlew build
```

## Running

```bash
./gradlew installDebug
```

## Project Structure

```
app/src/main/
├── java/com/hyperflow/operator/
│   ├── ui/              # UI Layer (Jetpack Compose)
│   ├── data/            # Data Layer
│   └── HyperflowApp.kt  # Main application class
├── res/                 # Resources
└── AndroidManifest.xml  # App manifest
```
