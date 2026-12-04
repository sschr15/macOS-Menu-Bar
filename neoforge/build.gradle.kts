/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

plugins {
    id("multiloader-loader")
    id("net.neoforged.moddev")
}

neoForge {
    version = rootProject.findProperty("neoforge_version").toString()
    mods {
        create(rootProject.findProperty("mod_id").toString()) {
            sourceSet(sourceSets["main"])
        }
    }

    runs {
        create("client") {
            client()
            jvmArgument("-Dmixin.debug.export=true")
            ideName = "Neoforge Client"
        }
    }
}

dependencies {
    compileOnly("maven.modrinth:iris:1.11.4+26.1-neoforge")
}

sourceSets["main"].resources.srcDir("build/generated/resources")

configurations {
    val loaderAttribute = Attribute.of("io.github.mcgradleconventions.loader", String::class.java)
    val base = listOf("apiElements", "runtimeElements", "sourcesElements", "javadocElements")
    val configs =
        sourceSets.flatMap { listOf(it.compileClasspathConfigurationName, it.runtimeClasspathConfigurationName) }

    (base + configs).forEach {
        it {
            attributes {
                attribute(loaderAttribute, "neoforge")
            }
        }
    }
}

tasks.processResources {
    val service = "META-INF/services/com.sschr15.mods.macintegration.Platform"
    exclude(service)
    doLast { 
        file("src/main/resources/$service").copyTo(outputs.files.singleFile.resolve(service))
    }
}
