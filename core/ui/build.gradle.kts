plugins {
    id("arami.android.library")
    id("arami.android.library.compose")
}

android {
    namespace = "br.eng.diraol.arami.core.ui"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.compose.material.icons.extended)

    testImplementation(libs.junit)
}
