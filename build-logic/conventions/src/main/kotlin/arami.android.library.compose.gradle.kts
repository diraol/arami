import br.eng.diraol.arami.library
import br.eng.diraol.arami.libs
import com.android.build.gradle.LibraryExtension

plugins {
    id("org.jetbrains.kotlin.plugin.compose")
}

extensions.configure<LibraryExtension> {
    buildFeatures {
        compose = true
    }
}

dependencies {
    val bom = project.libs.library("androidx-compose-bom")
    add("implementation", platform(bom))
    add("implementation", project.libs.library("androidx-compose-ui"))
    add("implementation", project.libs.library("androidx-compose-ui-graphics"))
    add("implementation", project.libs.library("androidx-compose-ui-tooling-preview"))
    add("implementation", project.libs.library("androidx-compose-material3"))
    add("implementation", project.libs.library("androidx-compose-foundation"))
    add("implementation", project.libs.library("androidx-compose-animation"))
    add("implementation", project.libs.library("androidx-compose-runtime"))
    add("debugImplementation", project.libs.library("androidx-compose-ui-tooling"))
    add("debugImplementation", project.libs.library("androidx-compose-ui-test-manifest"))
}
