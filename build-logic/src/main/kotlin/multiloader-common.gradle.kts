/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.plugins.ExtraPropertiesExtension
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.jvm.tasks.Jar
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.*

plugins {
    id("java-library")
    id("maven-publish")
}

dependencies {
    "compileOnly"("com.demonwav.mcdev:annotations:2.1.0")
}

fun p(property: String) = rootProject.findProperty(property)

extensions.configure<BasePluginExtension> {
    archivesName = "${p("mod_id")}-${project.name}-${p("minecraft_version")}"
}

extensions.configure<JavaPluginExtension> {
    toolchain.languageVersion = JavaLanguageVersion.of(p("java_version").toString())
    withSourcesJar()
    withJavadocJar()
}

tasks.withType<Jar> {
    from(rootProject.file("LICENSE")) {
        rename { "${it}_${p("mod_name")}" }
    }
}

tasks.getByName<Jar>("jar") {
    manifest {
        attributes(
            "Specification-Title"    to p("mod_name")!!,
            "Specification-Vendor"   to p("mod_author")!!,
            "Specification-Version"  to archiveVersion,
            "Implementation-Title"   to project.name,
            "Implementation-Version" to archiveVersion,
            "Implementation-Vendor"  to p("mod_author")!!,
            "Built-On-Minecraft"     to p("minecraft_version")!!,
        )
    }
}

val props = mapOf(
    "version" to version,
    "group" to project.group,
    "minecraft_version" to p("minecraft_version"),
    "minecraft_version_range" to p("minecraft_version_range"),
    "fabric_version" to p("fabric_version"),
    "fabric_loader_version" to p("fabric_loader_version"),
    "mod_name" to p("mod_name"),
    "mod_author" to p("mod_author"),
    "mod_id" to p("mod_id"),
    "license" to p("license"),
    "description" to project.description,
    "neoforge_version" to p("neoforge_version"),
    "neoforge_loader_version_range" to p("neoforge_loader_version_range"),
    "credits" to p("credits"),
    "java_version" to p("java_version"),
).filterValues { v -> v != null }.mapValues { (_, v) -> v.toString() }

val jsonProps = props.mapValues { (_, v) -> v.replace("\n", "\\n") }

tasks.withType<ProcessResources> {
    filesMatching("META-INF/neoforge.mods.toml") {
        expand(props)
    }

    filesMatching(listOf("pack.mcmeta", "fabric.mod.json", "*.mixins.json")) {
        expand(jsonProps)
    }
}
