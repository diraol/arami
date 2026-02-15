import br.eng.diraol.arami.library
import br.eng.diraol.arami.libs

plugins {
    id("com.google.dagger.hilt.android")
    id("com.google.devtools.ksp")
}

dependencies {
    add("implementation", project.libs.library("hilt-android"))
    add("ksp", project.libs.library("hilt-android-compiler"))
}
