// Checks that the code of this repository works with the minimum supported versions of Kotlin and KSP.
// This is a separate build, because the main build uses the latest versions. See README.md.
plugins {
    // The minimum supported versions. Renovate does not update them.
    kotlin("jvm") version "2.4.0"
    id("com.google.devtools.ksp") version "2.3.9"
}

repositories {
    mavenLocal {
        content {
            includeGroup("org.komapper")
        }
    }
    mavenCentral {
        content {
            excludeGroup("org.komapper")
        }
    }
}

dependencies {
    // The version that README.md publishes to the local Maven repository
    val platform = platform("org.komapper:komapper-platform:0.0.0-SNAPSHOT")
    implementation(platform)
    ksp(platform)
    implementation("org.komapper:komapper-starter-jdbc")
    runtimeOnly("org.komapper:komapper-dialect-h2-jdbc")
    ksp("org.komapper:komapper-processor")
    testImplementation(kotlin("test"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(17)
    compilerOptions {
        optIn.add("org.komapper.annotation.KomapperExperimentalAssociation")
    }
}

tasks.test {
    useJUnitPlatform()
}
