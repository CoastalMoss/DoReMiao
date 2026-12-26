plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.1.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.0" apply false
    id("com.google.devtools.ksp") version "2.1.0-1.0.29" apply false
}

// Keep Gradle's temporary build output off Google Drive to prevent sync locks and speed up builds.
if (rootDir.absolutePath.contains("Il mio Drive", ignoreCase = true)) {
    val localAppData = System.getenv("LOCALAPPDATA") ?: System.getProperty("java.io.tmpdir")
    val externalBuildRoot = file("$localAppData/DoReMiaoBuild")
    allprojects {
        layout.buildDirectory.set(file("$externalBuildRoot/${project.name}"))
    }
}
