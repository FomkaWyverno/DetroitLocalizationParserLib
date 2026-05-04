package ua.wyverno.detroit.localization.parser

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.future.future
import kotlinx.coroutines.runBlocking
import ua.wyverno.detroit.localization.DetroitLocalization
import ua.wyverno.detroit.localization.KeyLocalization
import java.util.concurrent.CompletableFuture

interface LocalizationParser<K: KeyLocalization, T: DetroitLocalization<K>> {
    val parserScope: CoroutineScope

    suspend fun parse(): T

    fun parseAsync(): CompletableFuture<T> = parserScope.future { parse() }

    fun parseSync(): T = runBlocking(parserScope.coroutineContext) { parse() }
}