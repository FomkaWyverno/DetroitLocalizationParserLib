package ua.wyverno.detroit.localization.parser.spreadsheet

import kotlinx.coroutines.*
import kotlinx.coroutines.future.future
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.slf4j.LoggerFactory
import ua.wyverno.detroit.localization.parser.LocalizationParser
import ua.wyverno.detroit.localization.parser.spreadsheet.exceptions.SheetMissHeaderException
import ua.wyverno.detroit.localization.parser.spreadsheet.extensions.isEmpty
import ua.wyverno.detroit.localization.spreadsheet.SpreadsheetLocalization
import ua.wyverno.detroit.localization.spreadsheet.SpreadsheetKey
import java.io.File
import java.io.InputStream
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.concurrent.CompletableFuture


/**
 * Localization spreadsheet parser
 *
 * @property url посилання на онлайн таблицю xlsx
 * @property ignoreSheet лист з аркушами які потрібно ігнорувати при парсингу
 * @constructor Create Localization spreadsheet parser
 */
class LocalizationSpreadsheetParser(
    private val ignoreSheet: List<String> = emptyList(),
    private val workbook: Workbook
) : LocalizationParser<SpreadsheetKey, SpreadsheetLocalization> {

    companion object {
        private val logger = LoggerFactory.getLogger(LocalizationSpreadsheetParser::class.java)

        private val javaAsyncScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

        // --- KOTLIN ---

        suspend fun fromUrl(url: String, ignoreSheet: List<String> = emptyList()): LocalizationSpreadsheetParser = withContext(Dispatchers.IO) {
                val workbook = downloadSpreadsheet(url)
                LocalizationSpreadsheetParser(ignoreSheet, workbook)
        }

        suspend fun fromFile(file: File, ignoreSheet: List<String> = emptyList()): LocalizationSpreadsheetParser = withContext(Dispatchers.IO) {
            LocalizationSpreadsheetParser(ignoreSheet, XSSFWorkbook(file))
        }

        suspend fun fromInputStream(
            inputStream: InputStream,
            ignoreSheet: List<String> = emptyList()
        ): LocalizationSpreadsheetParser = withContext(Dispatchers.IO) {
            LocalizationSpreadsheetParser(ignoreSheet, XSSFWorkbook(inputStream))
        }

        /**
         * Завантажує таблицю з інтернету
         * @param url посилання на таблицю
         * @return Workbook
         */
        private fun downloadSpreadsheet(url: String): Workbook {
            val client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build()
            val request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build()
            val response = client.send(request, HttpResponse.BodyHandlers.ofInputStream())
            return XSSFWorkbook(response.body())
        }


        // --- JAVA ---

        @JvmStatic
        @JvmOverloads
        fun fromUrlAsync(url: String, ignoreSheet: List<String> = emptyList()): CompletableFuture<LocalizationSpreadsheetParser> {
            return javaAsyncScope.future { fromUrl(url, ignoreSheet) }
        }

        @JvmStatic
        @JvmOverloads
        fun fromFileAsync(file: File, ignoreSheet: List<String> = emptyList()): CompletableFuture<LocalizationSpreadsheetParser> {
            return javaAsyncScope.future { fromFile(file, ignoreSheet) }
        }

        fun fromInputStreamAsync(inputStream: InputStream, ignoreSheet: List<String> = emptyList()): CompletableFuture<LocalizationSpreadsheetParser> {
            return javaAsyncScope.future { fromInputStream(inputStream, ignoreSheet) }
        }

        @JvmStatic
        @JvmOverloads
        fun createFromUrl(url: String, ignoreSheet: List<String> = emptyList()): LocalizationSpreadsheetParser {
            return runBlocking { fromUrl(url, ignoreSheet) }
        }

        @JvmStatic
        @JvmOverloads
        fun createFromFile(file: File, ignoreSheet: List<String> = emptyList()): LocalizationSpreadsheetParser {
            return LocalizationSpreadsheetParser(ignoreSheet, XSSFWorkbook(file))
        }

        @JvmStatic
        @JvmOverloads
        fun createFromInputStream(inputStream: InputStream, ignoreSheet: List<String> = emptyList()): LocalizationSpreadsheetParser {
            return LocalizationSpreadsheetParser(ignoreSheet, XSSFWorkbook(inputStream))
        }
    }

    override val parserScope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    /**
     * Parse parallels
     */
    suspend fun parseParallels(): SpreadsheetLocalization = withContext(Dispatchers.Default) {
        return@withContext SpreadsheetLocalization(
            this@LocalizationSpreadsheetParser.getParseTasks()
                .map { task ->
                    async {
                        task()
                    }
                }
                .toList()
                .awaitAll()
                .flatten()
                .groupBy { it.containerId }
                .mapValues { (_, items) ->
                    items.associateBy { it.key }
                }
        )
    }

    suspend fun parseSequentially(): SpreadsheetLocalization = withContext(Dispatchers.Default) {
        return@withContext SpreadsheetLocalization(
            this@LocalizationSpreadsheetParser.getParseTasks()
                .flatMap { task ->
                    task()
                }
                .groupBy { it.containerId }
                .mapValues { (_, items) ->
                    items.associateBy { it.key }
                }
        )
    }

    private fun getParseTasks(): List<suspend () -> List<SpreadsheetKey>> {
        return this@LocalizationSpreadsheetParser.workbook.asSequence()
            .filterNot { this@LocalizationSpreadsheetParser.ignoreSheet.contains(it.sheetName) }
            .filter { sheet ->
                val hasContent = sheet.getRow(0) != null;
                if (!hasContent) logger.trace("Skip empty sheet ${sheet.sheetName}")
                hasContent
            }
            .map { sheet ->
                suspend {
                    try {
                        parseSheet(sheet)
                    } catch (e: SheetMissHeaderException) {
                        logger.warn("Skip sheet: ${sheet.sheetName}: ${e.message}")
                        emptyList()
                    }

                }
            }
            .toList()
    }

    private suspend fun parseSheet(sheet: Sheet): List<SpreadsheetKey> = withContext(Dispatchers.Default) {
        logger.trace("--------------------------");
        logger.trace("Parse sheet: ${sheet.sheetName}");
        logger.trace("--------------------------");

        val header = SheetHeader(sheet.getRow(0))
        val keys = mutableListOf<SpreadsheetKey>()
        var keyBuilder = SpreadsheetKeyBuilder.empty

        sheet.asSequence()
            .drop(1)
            .filterNot { it.isEmpty() }
            .forEach { row ->
                val segment = LocalizationKeySegment.fromRow(row, header)

                logger.trace(segment.toString())

                if (segment.key.isNotEmpty()) { // Якщо у сегменті зараз присутній ключ, означає, що ми зараз знаходимось на початку ключа
                    if (keyBuilder != SpreadsheetKeyBuilder.empty) { // Якщо це не порожній білдер ключа тоді додаємо цей ключ у список
                        keys.add(keyBuilder.build())
                    }

                    keyBuilder = SpreadsheetKeyBuilder( // Створюємо новий білдер ключа
                        sheetName = sheet.sheetName,
                        containerId = segment.containerId.toInt(),
                        key = segment.key,
                        actor = segment.actor,
                        originalText = segment.gameText,
                        formattedText = segment.formattedText,
                        context = segment.context,
                        timing = segment.timing,
                        voice = segment.voice,
                        dub = segment.dub,
                        noteDub = segment.noteDub
                    )
                }

                keyBuilder.appendTranslateSegment(segment) // Додаємо переклад з сегменту
            }

        if (keyBuilder != SpreadsheetKeyBuilder.empty) { // Якщо у нас не порожній білдер ключа, тоді додаємо його
            keys.add(keyBuilder.build())
        }

        return@withContext keys
    }

    override suspend fun parse(): SpreadsheetLocalization = parseParallels()
}


