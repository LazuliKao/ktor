package ktorbuild

import ktorbuild.targets.KtorTargets
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.getValue
import org.gradle.kotlin.dsl.provideDelegate
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.DefaultCInteropSettings
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import java.io.File

fun KotlinMultiplatformExtension.createCInterop(
    name: String,
    sourceSet: String,
    definitionFilePath: (String) -> String = { "$sourceSet/interop/$name.def" },
    configure: DefaultCInteropSettings.(String) -> Unit = {}
) {
    val cinteropTargets = KtorTargets.resolveTargets(sourceSet)
    val project = (this as? ExtensionAware)?.extensions?.findByName("project") as? Project

    targets.named { it in cinteropTargets }
        .all {
            check(this is KotlinNativeTarget) { "Can't create cinterop for non-native target $targetName" }

            val main by compilations
            main.cinterops.create(name) {
                if (project != null) {
                    definitionFile.set(project.file(definitionFilePath(targetName)))
                } else {
                    definitionFile.set(File(definitionFilePath(targetName)))
                }
                configure(targetName)
            }
        }
}

