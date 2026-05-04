package ua.wyverno.detroit.localization.parser

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.future.future
import kotlinx.coroutines.runBlocking
import ua.wyverno.detroit.localization.DetroitLocalization
import ua.wyverno.detroit.localization.KeyLocalization
import java.util.concurrent.CompletableFuture

interface LocalizationParser<T: KeyLocalization> {
    val parserScope: CoroutineScope

    suspend fun parse(): DetroitLocalization<T>

    fun parseAsync(): CompletableFuture<DetroitLocalization<T>> = parserScope.future { parse() }

    fun parseSync(): DetroitLocalization<T> = runBlocking(parserScope.coroutineContext) { parse() }
}