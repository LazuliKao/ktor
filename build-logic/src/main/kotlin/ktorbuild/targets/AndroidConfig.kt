package ktorbuild.targets

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

fun KotlinMultiplatformExtension.optionalAndroidLibrary(action: Any.() -> Unit) {}
internal fun Project.hasAndroidPlugin(): Boolean = false
internal fun Project.configureAndroidJvm() {}

