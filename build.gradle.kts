/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

plugins {
    id("net.fabricmc.fabric-loom") version "1.18-SNAPSHOT" apply false
    id("net.neoforged.moddev") version "2.0.147" apply false
    java
}

allprojects {
    repositories {
        mavenCentral()
        exclusiveContent { 
            forRepository { maven("https://api.modrinth.com/maven") }
            filter { includeGroup("maven.modrinth") }
        }
        maven("https://repo.sleeping.town/")
        maven("https://maven.terraformersmc.com/")
    }
}

val loaderAttribute = Attribute.of("io.github.mcgradleconventions.loader", String::class.java)

tasks {
    val fatJar = register<Jar>("fatJar") {
        description = "Create a mega-jar with all modloaders' files"
        group = "build"

        archiveVersion = archiveVersion.get() + "+mc${project.findProperty("minecraft_version")}"

        from(subprojects
            .filter { it.findProperty("loom.platform") != null }
            .map { it.tasks.getByName<Jar>("jar").also { task -> dependsOn(task) }.outputs.files.singleFile }
            .map { zipTree(it) })
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }

    build {
        dependsOn(fatJar)
    }
}
