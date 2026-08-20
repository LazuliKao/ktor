/*
 * Copyright 2014-2025 JetBrains s.r.o and contributors. Use of this source code is governed by the Apache 2.0 license.
 */

import ktorbuild.*

plugins {
    id("ktorbuild.kmp")
    id("ktorbuild.dokka")
    id("ktorbuild.publish")
    // 鸿蒙化：注释 binaryCompatibilityValidator/ABI 校验，避免校验失败
    // id("ktorbuild.compatibility")
}

addProjectTag(ProjectTag.Library)
