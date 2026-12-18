plugins {
    java
    id("org.jetbrains.intellij.platform")
}

group = "io.github.vulturetone"
version = "0.1.0"

dependencies {
    intellijPlatform {
        // Compiled against the installed CLion; 2026.3.1 and 2026.3.2 have the regression (RUST-21819).
        local(providers.gradleProperty("platformPath").orElse(System.getProperty("user.home") + "/.local/share/JetBrains/Toolbox/apps/clion"))
        bundledPlugin("com.intellij.nativeDebug")
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 21
}

intellijPlatform {
    buildSearchableOptions = false
    instrumentCode = false
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "263.8311"
            untilBuild = "263.*"
        }
    }
}

// ./gradlew installPlugin -PpluginsDir=~/.local/share/JetBrains/CLion2026.3
tasks.register<Sync>("installPlugin") {
    val home = System.getProperty("user.home")
    from(zipTree(tasks.named<Zip>("buildPlugin").flatMap { it.archiveFile }))
    into(providers.gradleProperty("pluginsDir").map { File(it.replaceFirst(Regex("^~"), home)) })
    preserve {
        include("**")
        exclude("clion-breakpoint-fix/**")
    }
}
