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
    implementation("com.terraformersmc:modmenu:20.0.4")
    compileOnly("maven.modrinth:iris:1.11.4+26.1-fabric")
    include("net.fabricmc.fabric-api:fabric-api-base:2.0.4+ece063239e")
    include("net.fabricmc.fabric-api:fabric-resource-loader-v1:2.0.13+9edec1269e")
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
