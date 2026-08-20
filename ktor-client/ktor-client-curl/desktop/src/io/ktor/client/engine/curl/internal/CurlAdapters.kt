/*
 * Copyright 2014-2025 JetBrains s.r.o and contributors. Use of this source code is governed by the Apache 2.0 license.
 */

@file:OptIn(ExperimentalForeignApi::class)

package io.ktor.client.engine.curl.internal

import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.utils.io.*
import kotlinx.cinterop.*
import libcurl.*

// These should have been CPointer<CURL> and CPointer<CURLM>, I suppose,
// but somehow cinterop tool makes them just opaque pointers.
internal typealias EasyHandle = COpaquePointer
internal typealias MultiHandle = COpaquePointer

/**
 * Curl manages websocket headers internally:
 * @see <a href="https://github.com/curl/curl/blob/f0986c6e18417865f49e725201a5224d9b5af849/lib/ws.c#L684">List of headers</a>
 */
internal val DISALLOWED_WEBSOCKET_HEADERS = setOf(
    HttpHeaders.Upgrade,
    HttpHeaders.Connection,
    HttpHeaders.SecWebSocketVersion,
    HttpHeaders.SecWebSocketKey
)

internal fun CURLMcode.verify() {
    check(this == CURLM_OK) { "Unexpected curl verify: $errorMessage" }
}

private val CURLMcode.errorMessage: String
    get() = "${curl_multi_strerror(this)?.toKString()} ($name)"

private val CURLMcode.name: String
    get() = when (this) {
        CURLM_CALL_MULTI_PERFORM -> "CURLM_CALL_MULTI_PERFORM"
        CURLM_OK -> "CURLM_OK"
        CURLM_BAD_HANDLE -> "CURLM_BAD_HANDLE"
        CURLM_BAD_EASY_HANDLE -> "CURLM_BAD_EASY_HANDLE"
        CURLM_OUT_OF_MEMORY -> "CURLM_OUT_OF_MEMORY"
        CURLM_INTERNAL_ERROR -> "CURLM_INTERNAL_ERROR"
        CURLM_BAD_SOCKET -> "CURLM_BAD_SOCKET"
        CURLM_UNKNOWN_OPTION -> "CURLM_UNKNOWN_OPTION"
        CURLM_ADDED_ALREADY -> "CURLM_ADDED_ALREADY"
        CURLM_RECURSIVE_API_CALL -> "CURLM_RECURSIVE_API_CALL"
        CURLM_WAKEUP_FAILURE -> "CURLM_WAKEUP_FAILURE"
        CURLM_BAD_FUNCTION_ARGUMENT -> "CURLM_BAD_FUNCTION_ARGUMENT"
        CURLM_ABORTED_BY_CALLBACK -> "CURLM_ABORTED_BY_CALLBACK"
        CURLM_UNRECOVERABLE_POLL -> "CURLM_UNRECOVERABLE_POLL"
        else -> toString()
    }

internal val CURLcode.errorMessage: String
    get() = "${curl_easy_strerror(this)?.toKString()} ($this)"

internal fun CURLcode.verify(context: String = "") {
    check(this == CURLE_OK) {
        if (context.isNotEmpty()) "Unexpected curl verify ($context): $errorMessage"
        else "Unexpected curl verify: $errorMessage"
    }
}

internal fun EasyHandle.option(option: CURLoption, optionValue: Int) {
    val res = curl_easy_setopt(this, option, optionValue)
    if (res != CURLE_OK && res != CURLE_UNKNOWN_OPTION && res != CURLE_NOT_BUILT_IN) {
        res.verify("option $option=$optionValue")
    }
}

internal fun EasyHandle.option(option: CURLoption, optionValue: Long) {
    val res = curl_easy_setopt(this, option, optionValue)
    if (res != CURLE_OK && res != CURLE_UNKNOWN_OPTION && res != CURLE_NOT_BUILT_IN) {
        res.verify("option $option=$optionValue")
    }
}

internal fun EasyHandle.option(option: CURLoption, optionValue: CPointer<*>) {
    val res = curl_easy_setopt(this, option, optionValue)
    if (res != CURLE_OK && res != CURLE_UNKNOWN_OPTION && res != CURLE_NOT_BUILT_IN) {
        res.verify("option $option")
    }
}

internal fun EasyHandle.option(option: CURLoption, optionValue: CValuesRef<*>) {
    val res = curl_easy_setopt(this, option, optionValue)
    if (res != CURLE_OK && res != CURLE_UNKNOWN_OPTION && res != CURLE_NOT_BUILT_IN) {
        res.verify("option $option")
    }
}

internal fun EasyHandle.option(option: CURLoption, optionValue: String) {
    val res = curl_easy_setopt(this, option, optionValue)
    if (res != CURLE_OK && res != CURLE_UNKNOWN_OPTION && res != CURLE_NOT_BUILT_IN) {
        res.verify("option $option=$optionValue")
    }
}

internal fun EasyHandle.getInfo(info: CURLINFO, optionValue: CPointer<*>) {
    val res = curl_easy_getinfo(this, info, optionValue)
    if (res != CURLE_OK && res != CURLE_UNKNOWN_OPTION && res != CURLE_NOT_BUILT_IN) {
        res.verify("info $info")
    }
}

@OptIn(InternalAPI::class, ExperimentalForeignApi::class)
internal fun HttpRequestData.headersToCurl(): CPointer<curl_slist> {
    var result: CPointer<curl_slist>? = null

    val isUpgradeRequest = isUpgradeRequest()
    forEachHeader { key, value ->
        if (isUpgradeRequest && key in DISALLOWED_WEBSOCKET_HEADERS) return@forEachHeader
        val header = "$key: $value"
        result = curl_slist_append(result, header)
    }

    result = curl_slist_append(result, "Expect:")
    return result!!
}

@OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
internal fun Long.fromCurl(): HttpProtocolVersion = when (this) {
    CURL_HTTP_VERSION_1_0.toLong() -> HttpProtocolVersion.HTTP_1_0

    CURL_HTTP_VERSION_1_1.toLong() -> HttpProtocolVersion.HTTP_1_1

    CURL_HTTP_VERSION_2_0.toLong() -> HttpProtocolVersion.HTTP_2_0

    // old curl fallback
    else -> HttpProtocolVersion.HTTP_1_1
}
