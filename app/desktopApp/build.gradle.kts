import java.io.File
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.compose.desktop.application.tasks.AbstractJPackageTask
import org.gradle.work.DisableCachingByDefault

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

@DisableCachingByDefault(because = "Installs a launcher in the local user's application menu")
abstract class InstallLinuxDesktopEntry : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.ABSOLUTE)
    abstract val launcher: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.ABSOLUTE)
    abstract val icon: RegularFileProperty

    @get:OutputFile
    abstract val desktopEntry: RegularFileProperty

    @TaskAction
    fun install() {
        val executable = launcher.get().asFile
        check(executable.canExecute()) { "All in the Plan distribution is missing its executable launcher" }
        val iconFile = icon.get().asFile
        val destination = desktopEntry.get().asFile
        val escapedLauncher = executable.absolutePath
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("`", "\\`")
            .replace("$", "\\$")
            .replace("\\", "\\\\")
            .replace("%", "%%")
        destination.parentFile.mkdirs()
        destination.writeText(
            """
            [Desktop Entry]
            Type=Application
            Name=All in the Plan
            Comment=Tasks, events and long-term planning
            Exec="$escapedLauncher"
            TryExec=${executable.absolutePath}
            Icon=${iconFile.absolutePath}
            Terminal=false
            Categories=Office;Calendar;
            StartupWMClass=com-allintheplan-MainKt
            """.trimIndent() + "\n"
        )
        logger.lifecycle("Installed All in the Plan desktop entry: ${destination.absolutePath}")
    }
}

val isLinux = providers.systemProperty("os.name").get().startsWith("Linux")

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":app:shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
    testImplementation(libs.junit)
}

compose.desktop {
    application {
        mainClass = "com.allintheplan.MainKt"
        javaHome = javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(21))
        }.get().metadata.installationPath.asFile.absolutePath

        buildTypes.release.proguard {
            isEnabled.set(true)
            obfuscate.set(true)
            optimize.set(false)
            // A long classpath can crash the Linux jpackage launcher in JDK 21 (JDK-8380085).
            joinOutputJars.set(isLinux)
            configurationFiles.from(project.file("compose-desktop.pro"))
        }

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb, TargetFormat.Rpm)
            packageName = "All in the Plan"
            packageVersion = project.version.toString()
            modules("java.instrument", "jdk.unsupported")

            windows {
                // Preserve the old mapping: version 1.38 becomes MSI version 1.0.38.
                packageVersion = project.version.toString().replace(".", ".0.")
                iconFile.set(project.file("packaging/icons/allintheplan.ico"))
            }
            macOS {
                bundleID = "com.allintheplan"
                iconFile.set(project.file("packaging/icons/allintheplan.icns"))
            }
            linux {
                packageName = "allintheplan"
                iconFile.set(project.file("src/main/resources/icons/allintheplan.png"))
            }
        }
    }
}

val linuxAppImageDir = layout.buildDirectory.dir("compose/binaries/main/app")

if (isLinux) {
    // Compose registers its packaging tasks after project evaluation.
    afterEvaluate {
        tasks.named<AbstractJPackageTask>("createDistributable") {
            destinationDir.set(layout.buildDirectory.dir("compose/binaries/main-dev/app"))
        }
        tasks.named<AbstractJPackageTask>("createReleaseDistributable") {
            destinationDir.set(linuxAppImageDir)
        }
    }
}

tasks.register<InstallLinuxDesktopEntry>("installLinuxDesktopEntry") {
    group = "compose desktop"
    description = "Builds the All in the Plan release and installs its launcher and icon in the current user's application menu."
    dependsOn("createReleaseDistributable")
    onlyIf("Linux application menus are available only on Linux") { isLinux }

    launcher.set(linuxAppImageDir.map { it.file("All in the Plan/bin/All in the Plan") })
    icon.set(linuxAppImageDir.map { it.file("All in the Plan/lib/All in the Plan.png") })
    val dataDirectory = providers.environmentVariable("XDG_DATA_HOME")
        .filter { it.isNotBlank() }
        .orElse(providers.systemProperty("user.home").map { "$it/.local/share" })
    desktopEntry.set(layout.file(dataDirectory.map { dataPath ->
        val applications = File(dataPath, "applications")
        val entry = File(applications, "com.allintheplan.desktop")
        // Updating the original entry preserves existing desktop menu pins.
        val legacyEntry = File(applications, "com.mkulikov.taskb.desktop")
        if (legacyEntry.isFile && !entry.exists()) legacyEntry else entry
    }))
}
