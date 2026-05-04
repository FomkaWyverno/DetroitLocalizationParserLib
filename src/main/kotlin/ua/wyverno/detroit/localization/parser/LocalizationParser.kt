package ua.wyverno.detroit.localization.parser

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.future.future
import kotlinx.coroutines.runBlocking
import ua.wyverno.detroit.localization.DetroitLocalization
import java.util.concurrent.CompletableFuture

interface LocalizationParser {
    val parserScope: CoroutineScope

    suspend fun parse(): DetroitLocalization

    fun parseAsync(): CompletableFuture<DetroitLocalization> = parserScope.future { parse() }

    fun parseSync(): DetroitLocalization = runBlocking(parserScope.coroutineContext) { parse() }
}