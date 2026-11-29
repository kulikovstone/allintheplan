plugins {
    id("allintheplan.multiplatform.library")
}

kotlin {
    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)

        }
    }
}
