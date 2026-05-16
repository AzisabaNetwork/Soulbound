import org.apache.tools.ant.filters.ReplaceTokens

plugins {
    id("java")
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.21"
}

group = "net.azisaba"
version = "1.1.0-SNAPSHOT"

java.toolchain.languageVersion.set(JavaLanguageVersion.of(21))

paperweight.reobfArtifactConfiguration.set(io.papermc.paperweight.userdev.ReobfArtifactConfiguration.REOBF_PRODUCTION)

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/") {
        name = "papermc-repo"
    }
    maven("https://oss.sonatype.org/content/groups/public/") {
        name = "sonatype"
    }
    maven("https://repo.azisaba.net/repository/maven-public/")
    maven("https://mvn.lumine.io/repository/maven-public/")
    maven("https://repo.codemc.io/repository/maven-public/")
}

dependencies {
    paperweight.paperDevBundle("1.21.11-R0.1-SNAPSHOT")
    compileOnly("org.jetbrains:annotations:24.0.1")
    compileOnly("io.lumine:Mythic-Dist:5.12.0")
    compileOnly("net.azisaba.loreeditor:common:1.3.4:all") {
        exclude("org.spigotmc", "spigot-api")
    }
    compileOnly("de.epiceric:ShopChest:1.13-SNAPSHOT")
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
    }

    processResources {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE

        from(
            sourceSets.main
                .get()
                .resources.srcDirs,
        ) {
            filter(
                ReplaceTokens::class,
                mapOf(
                    "tokens" to
                        mapOf("version" to project.version.toString()),
                ),
            )
            filteringCharset = "UTF-8"
        }
    }
}
