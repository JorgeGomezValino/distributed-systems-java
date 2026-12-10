plugins {
    id("java")
}

group = "usc.etse"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.9.1"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    implementation("javax.jws:javax.jws-api:1.1")
    implementation("javax.xml.ws:jaxws-api:2.3.1")
    implementation("org.apache.cxf:cxf-rt-frontend-jaxws:3.5.5")
    implementation("org.glassfish.jaxb:jaxb-runtime:2.3.3")
    implementation("jakarta.activation:jakarta.activation-api:1.2.2")
    implementation("org.apache.cxf:cxf-rt-transports-http-jetty:3.5.5")
    implementation("org.slf4j:jul-to-slf4j:1.7.36")
    implementation("ch.qos.logback:logback-classic:1.2.3")
}

tasks.test {
    useJUnitPlatform()
}