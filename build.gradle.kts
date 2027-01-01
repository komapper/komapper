import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    java
    `maven-publish`
    signing
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.spotless)
    alias(libs.plugins.publish)
    alias(libs.plugins.release)
}

val platformProject = project("komapper-platform")
val gradlePluginProject = project("gradle-plugin")
val libraryProjects = subprojects.filter {
    it.name.startsWith("komapper") && !it.name.endsWith("platform")
}
val exampleProjects = subprojects.filter {
    it.name.startsWith("example")
}
val integrationTestProjects = subprojects.filter {
    it.name.startsWith("integration-test")
}
val quarkusProjects = subprojects.filter {
    it.name.startsWith("komapper-quarkus")
}
val javaProjects = quarkusProjects + project("komapper-codegen") + gradlePluginProject
val kotlinProjects = subprojects - platformProject - javaProjects.toSet()

val isReleaseVersion = !version.toString().endsWith("SNAPSHOT")

allprojects {
    apply(plugin = "base")
    apply(plugin = rootProject.libs.plugins.spotless.get().pluginId)

    repositories {
        mavenCentral()
        maven(url = "https://oss.sonatype.org/content/repositories/snapshots/")
    }

    // The Kotlin Gradle plugin uses Bouncy Castle only to check the signing setup before publishing.
    // Raise its version, because the default one has known vulnerabilities.
    configurations.matching { it.name == "kotlinBouncyCastleConfiguration" }.configureEach {
        dependencyConstraints.addLater(rootProject.libs.bouncycastle.bcpg.map { project.dependencies.constraints.create(it) })
        dependencyConstraints.addLater(rootProject.libs.bouncycastle.bcpkix.map { project.dependencies.constraints.create(it) })
    }

    spotless {
        lineEndings = com.diffplug.spotless.LineEnding.UNIX
        kotlinGradle {
            ktlint(rootProject.libs.ktlint.get().version)
        }
    }

    tasks {
        build {
            dependsOn(spotlessApply)
        }
    }
}

configure(libraryProjects + gradlePluginProject + exampleProjects + integrationTestProjects) {
    apply(plugin = "java")
    apply(plugin = rootProject.libs.plugins.kotlin.jvm.get().pluginId)

    dependencies {
        testImplementation(rootProject.libs.kotlin.test)
    }

    // Quarkus 4 requires Java 21
    val jvmTargetVersion = if (project in quarkusProjects) 21 else 17

    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(jvmTargetVersion))
            vendor.set(JvmVendorSpec.ADOPTIUM)
        }
    }

    // Context parameters require Kotlin language version 2.4
    val usesContextParameters = project.name.contains("tx-context") || project.name.startsWith("integration-test")
    val kotlinLanguageVersion = if (usesContextParameters) KotlinVersion.KOTLIN_2_4 else KotlinVersion.KOTLIN_2_3

    tasks {
        withType<Test>().configureEach {
            useJUnitPlatform {
                val tags = (project.properties["excludeTags"] ?: "").toString()
                    .split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    .toTypedArray()
                excludeTags(*tags)
            }
            jvmArgs("-Xmx4g")
        }

        withType<JavaCompile>().configureEach {
            options.release.set(jvmTargetVersion)
        }

        withType<KotlinCompile>().configureEach {
            compilerOptions {
                freeCompilerArgs.add("-Xjdk-release=$jvmTargetVersion")
                jvmTarget.set(JvmTarget.fromTarget(jvmTargetVersion.toString()))
                apiVersion.set(KotlinVersion.KOTLIN_2_3)
                languageVersion.set(kotlinLanguageVersion)
            }
        }
    }
}

configure(libraryProjects + gradlePluginProject) {
    java {
        withJavadocJar()
        withSourcesJar()
    }
}

configure(kotlinProjects) {
    spotless {
        kotlin {
            ktlint(rootProject.libs.ktlint.get().version)
            targetExclude("build/**")
        }
    }
}

configure(javaProjects) {
    spotless {
        java {
            // Spotless on JDK 17 supports google-java-format only up to 1.28.0
            googleJavaFormat(
                if (JavaVersion.current() >= JavaVersion.VERSION_21) {
                    rootProject.libs.google.java.format.get().version
                } else {
                    "1.28.0"
                }
            )
        }
        kotlin {
            ktlint(rootProject.libs.ktlint.get().version)
            targetExclude("build/**")
        }
    }

    tasks {
        javadoc {
            (options as StandardJavadocDocletOptions).apply {
                addStringOption("Xdoclint:none", "-quiet")
            }
        }
    }
}

configure(libraryProjects + platformProject) {
    apply(plugin = "maven-publish")
    apply(plugin = "signing")

    val component = if (this == platformProject) {
        apply(plugin = "java-platform")
        "javaPlatform"
    } else {
        "java"
    }

    publishing {
        publications {
            create<MavenPublication>("maven") {
                from(components[component])
                pom {
                    val projectUrl: String by project
                    name.set(project.name)
                    description.set(project.description)
                    url.set(projectUrl)
                    licenses {
                        license {
                            name.set("The Apache Software License, Version 2.0")
                            url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                        }
                    }
                    developers {
                        developer {
                            id.set("nakamura-to")
                            name.set("Toshihiro Nakamura")
                            email.set("toshihiro.nakamura@gmail.com")
                        }
                    }
                    scm {
                        val githubUrl: String by project
                        connection.set("scm:git:$githubUrl")
                        developerConnection.set("scm:git:$githubUrl")
                        url.set(projectUrl)
                    }
                }
            }
        }
    }

    signing {
        val signingKey: String? by project
        val signingPassword: String? by project
        useInMemoryPgpKeys(signingKey, signingPassword)
        val publishing = extensions.getByType(PublishingExtension::class)
        sign(publishing.publications)
        isRequired = isReleaseVersion
    }
}

rootProject.apply {
    nexusPublishing {
        repositories {
            // see https://central.sonatype.org/publish/publish-portal-ossrh-staging-api/#configuration
            sonatype {
                nexusUrl.set(uri("https://ossrh-staging-api.central.sonatype.com/service/local/"))
                snapshotRepositoryUrl.set(uri("https://central.sonatype.com/repository/maven-snapshots/"))
            }
        }
    }

    release {
        newVersionCommitMessage.set("[Gradle Release Plugin] - [skip ci] new version commit: ")
        tagTemplate.set("v\$version")
    }

    fun replaceVersion(version: String, prefix: String, suffix: String = "\"") {
        ant.withGroovyBuilder {
            "replaceregexp"(
                "match" to """($prefix)[^"]*($suffix)""",
                "replace" to "\\1${version}\\2",
                "encoding" to "UTF-8",
                "flags" to "g",
            ) {
                "fileset"("dir" to ".") {
                    "include"("name" to "README.md")
                }
            }
        }
    }

    tasks {
        val replaceVersion by registering {
            doLast {
                val releaseVersion = project.properties["release.releaseVersion"]?.toString()
                checkNotNull(releaseVersion) { "release.releaseVersion is not set" }
                replaceVersion(releaseVersion, """val komapperVersion = """")
            }
        }

        beforeReleaseBuild {
            dependsOn(replaceVersion)
        }
    }
}
