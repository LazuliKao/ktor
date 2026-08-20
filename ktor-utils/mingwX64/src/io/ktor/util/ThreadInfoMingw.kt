/*
 * Copyright 2014-2022 JetBrains s.r.o and contributors. Use of this source code is governed by the Apache 2.0 license.
 */

package io.ktor.util

import platform.posix.pthread_self

internal actual fun get_tid(): Long = pthread_self().toLong()

internal actual fun collectStack(thread: Long): List<String> = emptyList()

internal actual fun setSignalHandler() = Unit
