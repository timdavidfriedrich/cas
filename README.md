# Hagenberg im Hexagon

Context-aware map Android app.

## Modules

- `app`: application entry point
- `core`: shared code
- `dsl-parser`: DSL parser (JavaCC grammar in `src/main/javacc/MinCasGrammar.jj`)
- `feature:map` / `feature:dashboard` / `feature:context` / `feature:zoning` — features

## Build

```bash
./gradlew :app:assembleDebug
```

## Run tests

```bash
./gradlew test
```

## Requirements

- Android SDK (`minSdk` 36)
- JDK 11+
