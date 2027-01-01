Komapper: Kotlin ORM for JDBC and R2DBC
========================================

[![Build](https://github.com/komapper/komapper/actions/workflows/build.yml/badge.svg)](https://github.com/komapper/komapper/actions/workflows/build.yml)
[![Twitter](https://img.shields.io/badge/News-@komapper-0071BC.svg?style=flat&logo=twitter)](https://twitter.com/komapper)
[![Slack](https://img.shields.io/badge/Chat-%23komapper-yellow.svg?style=flat&logo=slack)](https://kotlinlang.slack.com/messages/komapper/)
[![Maven Central](https://img.shields.io/maven-central/v/org.komapper/komapper-platform)](https://search.maven.org/artifact/org.komapper/komapper-platform)
[![Ask DeepWiki](https://img.shields.io/badge/Ask-DeepWiki-blue.svg)](https://deepwiki.com/komapper/komapper)

Komapper is an ORM library for server-side Kotlin.

For more documentation, go to our site:  
- https://www.komapper.org/docs/

The documentation is maintained in the [komapper/komapper-docs](https://github.com/komapper/komapper-docs) repository.
Please report documentation issues and send corrections there.

## Features

### Highlighted

- Support for both JDBC and R2DBC
- Code generation at compile-time using [Kotlin Symbol Processing API](https://github.com/google/ksp)
- Immutable and composable queries
- Support for Kotlin value classes
- Easy Spring Boot integration

### Experimental

- Quarkus integration (requires Quarkus 4 and JRE 21 or later)
- Transaction management using context receivers

## Prerequisite

- Kotlin 2.4.0 or later
- JRE 17 or later
- Gradle 8.2 or later

## Supported Databases

Komapper is tested with the following databases:

| Database             | version | JDBC support | R2DBC support |
|----------------------|---------|:------------:|:-------------:|
| H2 Database          | 2.6.260 |      v       |       v       |
| MariaDB              | 11.4.13 |      v       |       v       |
| MySQL v5.x           | 5.7.44  |      v       |       v       |
| MySQL v8.x           | 8.0.25  |      v       |       v       |
| Oracle Database Free | 23.26.1 |      v       |       v       |
| PostgreSQL           | 12.20   |      v       |       v       |
| SQL Server           | 2019    |      v       |  (unstable)   |

The H2 Database version above is for JDBC. R2DBC is tested with the version that r2dbc-h2 depends on, 2.4.240.

Supported connectivity types:

- JDBC 4.3
- R2DBC 1.0.0

## Installation

Add the following code to the Gradle build script (gradle.build.kts).

```kotlin
plugins {
    kotlin("jvm") version "2.5.0"
    id("com.google.devtools.ksp") version "2.3.15"
}

val komapperVersion = "8.0.1"

dependencies {
    platform("org.komapper:komapper-platform:$komapperVersion").let {
        implementation(it)
        ksp(it)
    }
    implementation("org.komapper:komapper-starter-jdbc")
    implementation("org.komapper:komapper-dialect-h2-jdbc")
    ksp("org.komapper:komapper-processor")
}
```

See also Quickstart for more details:

- https://www.komapper.org/docs/quickstart/

## Sample code

To get complete code, go to our [example repository](https://github.com/komapper/komapper-examples).

### Entity class definition

```kotlin
@KomapperEntity
data class Address(
    @KomapperId
    @KomapperAutoIncrement
    @KomapperColumn(name = "ADDRESS_ID")
    val id: Int = 0,
    val street: String,
    @KomapperVersion
    val version: Int = 0,
    @KomapperCreatedAt
    val createdAt: LocalDateTime? = null,
    @KomapperUpdatedAt
    val updatedAt: LocalDateTime? = null,
)
```

### Connecting with JDBC

```kotlin
fun main() {
    // create a Database instance
    val db = JdbcDatabase("jdbc:h2:mem:example;DB_CLOSE_DELAY=-1")

    // get a metamodel
    val a = Meta.address

    // execute simple operations in a transaction
    db.withTransaction {
        // create a schema
        db.runQuery {
            QueryDsl.create(a)
        }

        // INSERT
        val newAddress = db.runQuery {
            QueryDsl.insert(a).single(Address(street = "street A"))
        }

        // SELECT
        val address = db.runQuery {
            QueryDsl.from(a).where { a.id eq newAddress.id }.first()
        }
    }
}
```

### Connecting with R2DBC
```kotlin
suspend fun main() {
    // create a Database instance
    val db = R2dbcDatabase("r2dbc:h2:mem:///example;DB_CLOSE_DELAY=-1")

    // get a metamodel
    val a = Meta.address

    // execute simple operations in a transaction
    db.withTransaction {
        // create a schema
        db.runQuery {
            QueryDsl.create(a)
        }

        // INSERT
        val newAddress = db.runQuery {
            QueryDsl.insert(a).single(Address(street = "street A"))
        }

        // SELECT
        val address = db.runQuery {
            QueryDsl.from(a).where { a.id eq newAddress.id }.first()
        }
    }
}
```

## Design Policy

See [DESIGN_DOC](DESIGN_DOC.md) for the design policy of this project.

## Compatibility Matrix

| Kotlin and KSP version | Komapper version | KSP2 support? | JRE min version | Gradle min version |
|:-----------------------|:-----------------|---------------|:----------------|--------------------|
| 1.9.24-1.0.20          | 1.18.1 - 2.x     | No            | 11              | 6.8.3              |
| 2.0.21-1.0.28          | 2.x - 5.x        | Yes           | 11              | 7.6.4              |
| 2.1.21-2.0.2           | 5.x              | Yes           | 11              | 7.6.4              |
| 2.2.20-2.0.3           | 5.x              | Yes           | 11              | 7.6.4              |
| 2.3.0                  | 5.x - 6.1.0      | Yes           | 11              | 8.2                |
| 2.3.21                 | 7.0.0            | Yes           | 17              | 8.2                |
| 2.4.0                  | 7.0.0 or later   | Yes           | 17              | 8.2                |
| 2.5.0                  | 7.0.0 or later   | Yes           | 17              | 8.14.4             |

For Kotlin 2.3.0 and later, KSP is versioned independently of Kotlin (standalone KSP). The rows up to Kotlin 2.4.0 were verified with KSP 2.3.9, and the Kotlin 2.5.0 row with KSP 2.3.15.

The [minimum Kotlin test](minimum-kotlin-test) checks every change with the minimum supported versions, and the main build uses the latest versions.

## Financial Contributors

Support Komapper's development on [Open Collective](https://opencollective.com/komapper#category-CONTRIBUTE).

**Organizations**

[![Organizations](https://opencollective.com/komapper/organizations.svg)](https://opencollective.com/komapper#category-CONTRIBUTE)

**Individuals**

[![Individuals](https://opencollective.com/komapper/individuals.svg)](https://opencollective.com/komapper#category-CONTRIBUTE)

## Powered by
[![JetBrains logo.](https://resources.jetbrains.com/storage/products/company/brand/logos/jetbrains.svg)](https://jb.gg/OpenSource)
