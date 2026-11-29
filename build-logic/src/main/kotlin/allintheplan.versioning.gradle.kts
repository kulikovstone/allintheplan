import com.allintheplan.buildlogic.GitCommitCountSource
import com.allintheplan.buildlogic.GitVersionSource
import com.allintheplan.buildlogic.PrintVersion
import com.allintheplan.buildlogic.ProjectVersion

require(project == rootProject) { "Apply allintheplan.versioning to the root project only" }

val applicationVersion = providers.of(GitVersionSource::class) {
    parameters.repositoryDirectory.set(layout.projectDirectory)
}.get()
val androidVersionCode = providers.of(GitCommitCountSource::class) {
    parameters.repositoryDirectory.set(layout.projectDirectory)
}.get()

extensions.add("projectVersionInfo", ProjectVersion(applicationVersion, androidVersionCode))

allprojects {
    version = applicationVersion
}

tasks.register<PrintVersion>("printVersion") {
    group = "versioning"
    description = "Prints the application version calculated from version-major.txt and Git history."
    versionName.set(applicationVersion)
}
