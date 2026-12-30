plugins {
    `java-library`
}

dependencies {
    implementation(platform(libs.quarkus.bom))
    implementation(libs.quarkus.core.deployment)
    implementation(libs.quarkus.arc.deployment)
    implementation(libs.quarkus.agroal.deployment)
    implementation(libs.quarkus.datasource.deployment)
    implementation(project(":komapper-quarkus-jdbc"))
    testImplementation(libs.quarkus.junit.internal)
    testImplementation(libs.quarkus.jdbc.h2.deployment)
    testImplementation(libs.jdbc.h2)
    testRuntimeOnly(project(":komapper-dialect-h2-jdbc"))
}
