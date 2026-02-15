import br.eng.diraol.arami.library
import br.eng.diraol.arami.libs

plugins {
    id("androidx.room")
    id("com.google.devtools.ksp")
}

extensions.configure<androidx.room.gradle.RoomExtension> {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    add("implementation", project.libs.library("androidx-room-runtime"))
    add("implementation", project.libs.library("androidx-room-ktx"))
    add("ksp", project.libs.library("androidx-room-compiler"))
    add("testImplementation", project.libs.library("androidx-room-testing"))
}
