package space.kscience.gradle.internal

import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import space.kscience.gradle.DependencyConfiguration
import space.kscience.gradle.DependencySourceSet


internal fun Project.useCommonDependency(
    dep: String,
    dependencySourceSet: DependencySourceSet = DependencySourceSet.MAIN,
    dependencyConfiguration: DependencyConfiguration = DependencyConfiguration.IMPLEMENTATION
): Unit = pluginManager.run {
    withPlugin("org.jetbrains.kotlin.multiplatform") {
        configure<KotlinMultiplatformExtension> {
            sourceSets.findByName("common${dependencySourceSet.suffix}")?.apply {
                dependencies {
                    when (dependencyConfiguration) {
                        DependencyConfiguration.API -> api(dep)
                        DependencyConfiguration.IMPLEMENTATION -> implementation(dep)
                        DependencyConfiguration.COMPILE_ONLY -> compileOnly(dep)
                    }
                }
            }
        }
    }

    withPlugin("org.jetbrains.kotlin.jvm") {
        configure<KotlinJvmProjectExtension> {
            sourceSets.findByName(dependencySourceSet.setName)?.apply {
                dependencies.apply {
                    val configurationName = when (dependencyConfiguration) {
                        DependencyConfiguration.API -> apiConfigurationName
                        DependencyConfiguration.IMPLEMENTATION -> implementationConfigurationName
                        DependencyConfiguration.COMPILE_ONLY -> compileOnlyConfigurationName
                    }
                    add(configurationName, dep)
                }
            }
        }
    }
}
