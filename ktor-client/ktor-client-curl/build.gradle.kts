/*
 * Copyright 2014-2025 JetBrains s.r.o and contributors. Use of this source code is governed by the Apache 2.0 license.
 */

import ktorbuild.createCInterop

plugins {
    id("ktorbuild.project.library")
    id("kotlinx-serialization")
    // id("test-server")
}

kotlin {
    ohosArm64 {
        val main by compilations
        main.cinterops.create("libcurl") {
            definitionFile = File(projectDir, "desktop/interop/libcurl_ohos_arm64.def")
            includeDirs("desktop/interop/include")
        }
    }
    createCInterop("libcurl", sourceSet = "desktop") { target ->
        definitionFile = File(projectDir, "desktop/interop/libcurl.def")
        includeDirs(file("desktop/interop/include"))
        extraOpts("-libraryPath", file("desktop/interop/lib/$target"))
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.ktorClientCore)
            api(projects.ktorHttpCio)
        }
        val desktopMain = findByName("desktopMain")?.apply {
            dependencies {
                api(projects.ktorClientCore)
                api(projects.ktorHttpCio)
            }
        }

        findByName("ohosArm64Main")?.apply {
            if (desktopMain != null) {
                dependsOn(desktopMain)
            } else {
                kotlin.srcDirs("desktop/src")
            }
        }
    }
}
