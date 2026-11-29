plugins {
    id("allintheplan.compose.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.resources)
            implementation(libs.koin.core)
            implementation(libs.compose.material)

            implementation(project(":core:navigation"))
            implementation(project(":feature:calendar:api"))
            implementation(project(":feature:group:api"))
            implementation(project(":feature:home:api"))
            implementation(project(":feature:settings:api"))
            implementation(project(":ui"))
        }
    }
}

compose.resources {
    packageOfResClass = "com.allintheplan.feature.home.resources"
}
