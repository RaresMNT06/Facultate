plugins {
    id("java")
    id("application")
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "retea"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

javafx {
    version = "21.0.5"
    modules = listOf("javafx.controls", "javafx.fxml")
}

application {
    mainModule.set("socialnetwork")
    mainClass.set("app.StartApplication")
}

dependencies {
    // driverul JDBC pentru PostgreSQL (laboratorul 5)
    implementation("org.postgresql:postgresql:42.7.7")
}