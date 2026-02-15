import br.eng.diraol.arami.library
import br.eng.diraol.arami.libs
import org.gradle.api.JavaVersion

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

android {
    compileSdk = 36

    defaultConfig {
        minSdk = 35

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = "21"
    }

    flavorDimensions += "distribution"
    productFlavors {
        create("libre") {
            dimension = "distribution"
        }
        create("full") {
            dimension = "distribution"
        }
    }
}

dependencies {
    add("coreLibraryDesugaring", project.libs.library("desugar-jdk-libs"))
}
