plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-gradle-plugin:4.2.1")
    implementation("org.openjfx:javafx-plugin:0.1.0")
}

testing {
    suites.named<JvmTestSuite>("test") {
        useJUnitJupiter()
    }
}
