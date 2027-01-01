# Minimum Kotlin Test

Checks that the code of this repository works with the minimum supported versions of Kotlin, KSP, and Java. The main
build covers the latest versions.

This is a separate build that uses Komapper from the local Maven repository, as an application would. Run the following
commands in the root directory:

```bash
./gradlew publishToMavenLocal -Pversion=0.0.0-SNAPSHOT
./gradlew -p minimum-kotlin-test check
```

When you raise the minimum versions, change `build.gradle.kts` here, and the requirements and the compatibility matrix
in the [README](../README.md) of the repository.
