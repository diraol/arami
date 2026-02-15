plugins {
    id("arami.android.library")
    id("arami.android.hilt")
}

android {
    namespace = "br.eng.diraol.arami.core.domain"
}

dependencies {
    implementation(project(":core:common"))

    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)
}
