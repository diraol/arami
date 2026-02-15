plugins {
    id("arami.android.library")
    id("arami.android.hilt")
}

android {
    namespace = "br.eng.diraol.arami.core.common"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.kotlinx.coroutines.test)
}
