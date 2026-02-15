plugins {
    id("arami.android.feature")
}

android {
    namespace = "br.eng.diraol.arami.feature.privatespace"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:systemapi"))

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)
}
