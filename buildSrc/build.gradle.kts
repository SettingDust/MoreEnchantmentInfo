plugins {
    `kotlin-dsl`
}

repositories {
    maven("https://settingdust-maven.web.app/maven/")
    gradlePluginPortal()
    mavenCentral()
    maven("https://maven.msrandom.net/repository/cloche")
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    implementation("earth.terrarium:cloche:0.2.12+terrarium.0.19.16")
    implementation("net.msrandom:minecraft-codev-core:0.1.2+terrarium.0.7.3")
    implementation("net.msrandom:minecraft-codev-fabric:0.1.5+terrarium.0.7.2")
    // RRV on Fabric 26.1.2 declares classTweaker v2, unsupported by Codev’s default reader.
    runtimeOnly("net.fabricmc:class-tweaker:0.3.0-beta.2")
    implementation("net.msrandom:minecraft-codev-forge:0.1.6+terrarium.0.9.2")
    implementation("net.msrandom:minecraft-codev-includes:0.1.2+terrarium.0.6.5")
    implementation("net.msrandom:minecraft-codev-runs:0.1.2+terrarium.0.7.2")
    implementation(gradleApi())
    implementation("com.google.code.gson:gson:2.13.1")
    implementation("com.gradleup.shadow:shadow-gradle-plugin:9.4.1")
    implementation("com.palantir.git-version:com.palantir.git-version.gradle.plugin:5.0.0")
    implementation("org.jetbrains.kotlin.plugin.serialization:org.jetbrains.kotlin.plugin.serialization.gradle.plugin:$embeddedKotlinVersion")
}
