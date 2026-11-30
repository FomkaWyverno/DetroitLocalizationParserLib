# DetroitLocalizationParserLib

[![English](https://img.shields.io/badge/lang-English-red.svg)](./README.md)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.10-7F52FF.svg)](#технологічний-стек)
[![JVM](https://img.shields.io/badge/JVM-21-ED8B00.svg)](#технологічний-стек)
[![Apache POI](https://img.shields.io/badge/Apache%20POI-5.5.1-D22128.svg)](#технологічний-стек)

**DetroitLocalizationParserLib** — це Kotlin-бібліотека (з повноцінною підтримкою виклику з **Java**) для парсингу `.xlsx` таблиць із матеріалами локалізації *Detroit: Become Human* у структуровані доменні об'єкти (`SpreadsheetLocalization` та `SpreadsheetKey`), збірки багаторядкових записів та подальшої конвертації у JSON для впровадження в гру через інструменти модифікації.

---

## Технологічний стек

- **Мова та рантайм:** Kotlin (`2.3.10`), JVM toolchain `21`
- **Збірка та пакування:** Gradle (`java-library`, `maven-publish` зі `sourcesJar` та `javadocJar`)
- **Асинхронність:** `kotlinx-coroutines-core` та `kotlinx-coroutines-jdk8` (`1.8.0`)
- **Робота з таблицями:** `Apache POI` та `POI-OOXML` (`5.5.1`)
- **Логування:** `SLF4J API` (`2.0.17`)
- **Тестування:** `JUnit 5` (`6.0.3`), `JUnit Platform Launcher` (`6.0.3`) + `Log4j2` (`2.25.4`)

---

## Можливості

- **Збірка багаторядкових записів із `.xlsx`:** Парсер розпізнає записи, де один ключ локалізації розтягнутий на кілька рядків: коли у рядку присутній `segment.key`, створюється новий `SpreadsheetKeyBuilder`, а наступні рядки цього блоку додають сегменти перекладу через `appendTranslateSegment`.
- **Паралельний та послідовний парсинг:** Обробляє аркуші таблиці паралельно на корутинах (`parseParallels()`) або послідовно (`parseSequentially()`), автоматично пропускаючи порожні аркуші чи аркуші без заголовків (`SheetMissHeaderException`).
- **Різні джерела даних:** Підтримує завантаження таблиці за прямим URL (`HttpClient` із підтримкою редіректів), із локального `File` або `InputStream`, із можливістю ігнорувати службові аркуші (`ignoreSheet`).
- **Повноцінна сумісність із Java:** Надає `@JvmStatic` та `@JvmOverloads` фабричні методи як для асинхронної роботи через `CompletableFuture` (`fromUrlAsync`, `fromFileAsync`, `fromInputStreamAsync`), так і для синхронного створення (`createFromUrl`, `createFromFile`, `createFromInputStream`).
- **Виділення чистих реплік із тегів:** Властивість `SpreadsheetKey.phrases` очищує текст від службових і сегментних тегів (`{S}`, `{*1}`, `{*4-5}` тощо) та повертає список окремих фраз.

---

## Приклади використання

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

### Java (`CompletableFuture` та синхронний API)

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
            // Або синхронні методи: createFromFile(...) / createFromUrl(...)
        });
    }
}
```

---

## Збірка та тестування

```bash
./gradlew test
./gradlew build
./gradlew publishToMavenLocal
```