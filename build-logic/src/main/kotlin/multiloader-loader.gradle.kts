/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

import org.gradle.api.attributes.Attribute
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.javadoc.Javadoc
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.*
import org.gradle.language.jvm.tasks.ProcessResources

plugins {
    id("multiloader-common")
}

configurations {
    create("commonJava") {
        isCanBeResolved = true
    }
    create("commonResources") {
        isCanBeResolved = true
    }
}

dependencies {
    "compileOnly"(project(":common")) {
        val loaderAttribute = Attribute.of("io.github.mcgradleconventions.loader", String::class.java)
        attributes {
            attribute(loaderAttribute, "common")
        }
    }

    "commonJava"(project(path = ":common", configuration = "commonJava"))
    "commonResources"(project(path = ":common", configuration = "commonResources"))
}

tasks {
    named<JavaCompile>("compileJava") {
        dependsOn(configurations["commonJava"])
        source(configurations["commonJava"])
    }

    named<ProcessResources>("processResources") {
        dependsOn(configurations["commonResources"])
        from(configurations["commonResources"])
    }

    named<Javadoc>("javadoc") {
        dependsOn(configurations["commonJava"])
        source(configurations["commonJava"])
    }

    named<Jar>("sourcesJar") {
        dependsOn(configurations["commonJava"])
        from(configurations["commonJava"])
        dependsOn(configurations["commonResources"])
        from(configurations["commonResources"])
    }
}
