# DetroitLocalizationParserLib

[![Українська](https://img.shields.io/badge/lang-Українська-blue.svg)](./README.uk.md)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.10-7F52FF.svg)](#tech-stack)
[![JVM](https://img.shields.io/badge/JVM-21-ED8B00.svg)](#tech-stack)
[![Apache POI](https://img.shields.io/badge/Apache%20POI-5.5.1-D22128.svg)](#tech-stack)

A **Kotlin** library (with full **Java interoperability**) for parsing `.xlsx` spreadsheets containing *Detroit: Become Human* localization data into structured domain models (`SpreadsheetLocalization` and `SpreadsheetKey`), reconstructing multi-row localization entries, and preparing data for downstream JSON conversion and game modding tools.

---

## Tech Stack

- **Language:** Kotlin (`2.3.10`), JVM toolchain `21`
- **Build & Packaging:** Gradle (`java-library`, `maven-publish` with `sourcesJar` and `javadocJar`)
- **Concurrency:** `kotlinx-coroutines-core`, `kotlinx-coroutines-jdk8` (`1.8.0`)
- **Spreadsheet Processing:** Apache POI & POI-OOXML (`5.5.1`)
- **Logging:** SLF4J API (`2.0.17`)
- **Testing:** JUnit 5 (`6.0.3`), JUnit Platform Launcher (`6.0.3`), Log4j2 (`2.25.4`)

---

## Features

- **Multi-Row Entry Reconstruction:** Parses `.xlsx` sheets where a single localization key spans multiple rows—starting a new record via `SpreadsheetKeyBuilder` when `segment.key` is present and appending subsequent translation rows (`appendTranslateSegment`) until the next key.
- **Parallel & Sequential Parsing:** Processes multiple sheets concurrently using Kotlin Coroutines (`parseParallels()`) or sequentially (`parseSequentially()`), automatically skipping empty sheets or sheets missing headers (`SheetMissHeaderException`).
- **Flexible Input Sources:** Supports loading workbooks directly from a remote URL (`HttpClient` with redirect support), local `File`, or `InputStream`, with configurable `ignoreSheet` filtering.
- **First-Class Java Interoperability:** Exposes `@JvmStatic` and `@JvmOverloads` factory methods returning `CompletableFuture` (`fromUrlAsync`, `fromFileAsync`, `fromInputStreamAsync`) as well as blocking factories (`createFromUrl`, `createFromFile`, `createFromInputStream`).
- **Tag-Aware Phrase Extraction:** Strips control and segment tags (such as `{S}`, `{*1}`, `{*4-5}`) on `SpreadsheetKey.phrases` to produce clean individual dialogue lines.

---

## Usage Examples

### Kotlin (Coroutines)

```kotlin
import kotlinx.coroutines.runBlocking
import ua.wyverno.detroit.localization.parser.spreadsheet.LocalizationSpreadsheetParser
import java.io.File

fun main() = runBlocking {
    val parser = LocalizationSpreadsheetParser.fromFile(
        file = File("localization.xlsx"),
        ignoreSheet = listOf("README", "Glossary")
    )

    val localization = parser.parseParallels()

    localization.keys.values.firstOrNull()?.let { entry ->
        println("Key: ${entry.key} Actor:${entry.actor}")
        println("Phrases: ${entry.phrases}")
    }
}
```

### Java (`CompletableFuture` & Blocking API)

```java
import ua.wyverno.detroit.localization.parser.spreadsheet.LocalizationSpreadsheetParser;
import java.io.File;
import java.util.List;

public class ParserExample {
    public static void main(String[] args) {
        LocalizationSpreadsheetParser.fromFileAsync(
                new File("localization.xlsx"),
                List.of("README", "Glossary")
        ).thenAccept(parser -> {
            // Use async result or blocking factories: createFromFile(...) / createFromUrl(...)
        });
    }
}
```

---

## Building & Testing

```bash
./gradlew test
./gradlew build
./gradlew publishToMavenLocal
```