plugins {
    id("arami.android.feature")
}

android {
    namespace = "br.eng.diraol.arami.feature.settings"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:data"))

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)
}
