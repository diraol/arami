plugins {
    id("arami.android.library")
    id("arami.android.hilt")
}

android {
    namespace = "br.eng.diraol.arami.core.systemapi"
}

dependencies {
    implementation(project(":core:common"))

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
}
