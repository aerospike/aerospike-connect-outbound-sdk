/*
 *
 *  Copyright 2012-2026 Aerospike, Inc.
 *
 *  Portions may be licensed to Aerospike, Inc. under one or more contributor
 *  license agreements WHICH ARE COMPATIBLE WITH THE APACHE LICENSE, VERSION 2.0.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License"); you may not
 *  use this file except in compliance with the License. You may obtain a copy of
 *  the License at http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 *  WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 *  License for the specific language governing permissions and limitations under
 *  the License.
 */

import com.aerospike.connect.configureDependencyUpdate
import com.aerospike.connect.setupJavaBuild
import com.aerospike.connect.setupPublishingTasks
import com.aerospike.connect.setupVulnerabilityScanning
import io.snyk.gradle.plugin.SnykTask

buildscript {
    repositories {
        maven {
            url = uri("https://plugins.gradle.org/m2/")
        }
    }
    dependencies {
        classpath("io.freefair.gradle:lombok-plugin:9.8.3")
    }
}

plugins {
    jacoco
    id("io.snyk.gradle.plugin.snykplugin")
}

allprojects {
    // Configures the Jacoco tool version to be the same for all projects that have it applied.
    pluginManager.withPlugin("jacoco") {
        // If this project has the plugin applied, configure the tool version.
        jacoco {
            toolVersion = "0.8.14"
        }
    }
    apply {
        plugin("com.github.ben-manes.versions")
    }
    configureDependencyUpdate()
}

tasks.withType<SnykTask> {
    onlyIf { false }
}

subprojects {
    apply {
        plugin(JavaPlugin::class.java)
        plugin("java-library")
        plugin("jacoco")
        plugin("maven-publish")
        plugin("io.freefair.lombok")
        plugin("io.snyk.gradle.plugin.snykplugin")
    }

    repositories {
        mavenLocal()
        mavenCentral()
    }

    group = "com.aerospike"

    // The release workflow sets each module's version on its own, for example
    // -Paerospike-connect-outbound-sdk.version=3.0.2-1. A plain -Pversion would
    // apply to every module, so the Elasticsearch SDK would depend on an
    // outbound SDK with the Elasticsearch SDK's version.
    findProperty("$name.version")?.let { version = it }

    setupJavaBuild()
    setupPublishingTasks()
    setupVulnerabilityScanning()
}
