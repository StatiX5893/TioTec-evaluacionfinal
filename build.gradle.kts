// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
tasks.register<Exec>("iniciarBackendLocal") {
    group = "application"
    description = "Inicia los servicios locales de TioTec antes de ejecutar la app."
    val launcher = layout.projectDirectory.file("backend/iniciar-local.ps1").asFile
    workingDir = launcher.parentFile
    commandLine(
        "powershell.exe",
        "-NoProfile",
        "-NonInteractive",
        "-ExecutionPolicy", "Bypass",
        "-File", launcher.absolutePath
    )
}
