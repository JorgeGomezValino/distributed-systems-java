plugins {
    id("java")
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.9.1"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    implementation("com.rabbitmq:amqp-client:5.18.0") // O la versión más reciente disponible
    implementation("org.slf4j:slf4j-api:1.7.32") // Asegúrate de que SLF4J esté en la misma versión que tu proyecto
    implementation("ch.qos.logback:logback-classic:1.2.10") // Logback como implementación
    implementation("org.seleniumhq.selenium:selenium-java:4.27.0")
}

tasks.test {
    useJUnitPlatform()
}