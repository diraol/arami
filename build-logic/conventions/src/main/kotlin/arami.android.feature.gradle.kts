import br.eng.diraol.arami.library
import br.eng.diraol.arami.libs

plugins {
    id("arami.android.library")
    id("arami.android.library.compose")
    id("arami.android.hilt")
}

dependencies {
    add("implementation", project(":core:ui"))
    add("implementation", project(":core:domain"))

    add("implementation", project.libs.library("androidx-lifecycle-runtime-compose"))
    add("implementation", project.libs.library("androidx-lifecycle-viewmodel-compose"))
    add("implementation", project.libs.library("androidx-hilt-navigation-compose"))
    add("implementation", project.libs.library("androidx-navigation-compose"))
}
