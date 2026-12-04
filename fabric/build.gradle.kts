/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

plugins {
    id("multiloader-loader")
    id("net.fabricmc.fabric-loom")
}

dependencies {
    minecraft("com.mojang:minecraft:${rootProject.findProperty("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${rootProject.findProperty("fabric_loader_version")}")
    implementation("com.terraformersmc:modmenu:21.0.2")
    compileOnly("maven.modrinth:iris:1.11.7+26.3-fabric")
    include("net.fabricmc.fabric-api:fabric-api-base:2.0.6+fcdff87f5d")
    include("net.fabricmc.fabric-api:fabric-resource-loader-v1:3.0.4+fcdff87f5d")

    // fix a really weird compile issue
    compileOnly("net.fabricmc.fabric-api:fabric-lifecycle-events-v1:4.1.9+ffef5f675d")
}

loom {
    runs {
        getByName("client") {
            client()
            displayName = "Fabric Client"
            generateRunConfig = true
            runDirectory = file("run")
            preferGradleTask = false
        }
    }
}

configurations {
    val loaderAttribute = Attribute.of("io.github.mcgradleconventions.loader", String::class.java)
    val base = listOf("apiElements", "runtimeElements", "sourcesElements", "javadocElements")
    val configs = sourceSets.flatMap { listOf(it.compileClasspathConfigurationName, it.runtimeClasspathConfigurationName) }

    (base + configs).forEach {
        it {
            attributes {
                attribute(loaderAttribute, "fabric")
            }
        }
    }
}
