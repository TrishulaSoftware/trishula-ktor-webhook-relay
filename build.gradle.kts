plugins {
    kotlin("jvm") version "2.0.21"
    application
}
group = "com.trishula"
version = "1.0.0"
repositories { mavenCentral() }
dependencies {
    implementation(kotlin("stdlib"))
    implementation("io.ktor:ktor-server-core-jvm:2.3.12")
    implementation("io.ktor:ktor-server-cio-jvm:2.3.12")
    implementation("org.slf4j:slf4j-simple:2.0.16")
}
application { mainClass.set("com.trishula.webhook.AppKt") }
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21) }
}
