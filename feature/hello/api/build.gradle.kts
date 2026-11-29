plugins {
    id("allintheplan.multiplatform.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.navigation3.runtime)

        }
    }
}
