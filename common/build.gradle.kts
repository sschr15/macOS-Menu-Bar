/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

plugins {
    id("multiloader-common")
    id("net.neoforged.moddev")
}

neoForge {
    neoFormVersion = rootProject.findProperty("neo_form_version").toString()
}

dependencies {
    compileOnly("net.fabricmc:sponge-mixin:0.17.4+mixin.0.8.7")
    compileOnly("io.github.llamalad7:mixinextras-common:0.5.3")
    annotationProcessor("io.github.llamalad7:mixinextras-common:0.5.3")
    
    compileOnly("maven.modrinth:iris:1.11.4+26.1-neoforge")
}

configurations {
    create("commonJava") {
        isCanBeResolved = false
        isCanBeConsumed = true
    }
    create("commonResources") {
        isCanBeResolved = false
        isCanBeConsumed = true
    }
}

artifacts {
    add("commonJava", sourceSets["main"].java.sourceDirectories.singleFile)
    add("commonResources", sourceSets["main"].resources.sourceDirectories.singleFile)
}

configurations {
    val loaderAttribute = Attribute.of("io.github.mcgradleconventions.loader", String::class.java)
    val base = listOf("apiElements", "runtimeElements", "sourcesElements", "javadocElements")
    val configs = sourceSets.flatMap { listOf(it.compileClasspathConfigurationName, it.runtimeClasspathConfigurationName) }

    (base + configs).forEach {
        it {
            attributes {
                attribute(loaderAttribute, "common")
            }
        }
    }
}
