package ktorbuild.targets

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.targets.js.dsl.KotlinJsTargetDsl

internal fun KotlinJsTargetDsl.addSubTargets(targets: KtorTargets) {}
internal fun Project.configureJs() {}
internal fun Project.configureWasmJs() {}
internal fun Project.configureJsTestTasks(target: String) {}
fun Project.configureNodeJs() {}
fun Project.configureYarn() {}

