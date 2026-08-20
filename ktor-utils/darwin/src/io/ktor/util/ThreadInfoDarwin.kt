/*
 * Copyright 2014-2022 JetBrains s.r.o and contributors. Use of this source code is governed by the Apache 2.0 license.
 */

package io.ktor.util

import kotlinx.cinterop.*
import platform.darwin.*
import platform.posix.pthread_self
import threadUtils.*

@OptIn(ExperimentalForeignApi::class)
internal actual fun get_tid(): Long = pthread_self().toLong()

@OptIn(ExperimentalForeignApi::class)
internal actual fun collectStack(thread: Long): List<String> {
    val size = collect_stack(thread.toCPointer())
    if (size < 0) throw IllegalArgumentException("Thread is stopped")
    val symbols = backtrace_symbols(callstack, size)!!
    return List(stack_size) { symbols[it]!!.toKString() }
}

@OptIn(ExperimentalForeignApi::class)
internal actual fun setSignalHandler() {
    set_signal_handler()
}
