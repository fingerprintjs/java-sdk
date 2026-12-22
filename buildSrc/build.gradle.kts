plugins {
    `java`
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.openapitools:openapi-generator:${libs.versions.openapi.get()}")
}
