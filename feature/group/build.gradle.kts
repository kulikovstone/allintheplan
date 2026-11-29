plugins {
    id("allintheplan.compose.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.resources)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.compose.material)

            implementation(project(":core:database"))
            implementation(project(":core:mvi"))
            implementation(project(":core:navigation"))
            implementation(project(":core:utils"))
            implementation(project(":feature:group:api"))
            implementation(project(":ui"))
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
        jvmTest.dependencies {
            implementation(project(":feature:item:api"))
        }
    }
}

compose.resources {
    packageOfResClass = "com.allintheplan.feature.group.resources"
}
