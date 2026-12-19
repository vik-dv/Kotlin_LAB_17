pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {

    repositoriesMode.set(
        RepositoriesMode.FAIL_ON_PROJECT_REPOS
    )

    repositories {
        google()

        mavenCentral()

        // Репозиторий SDK 2ГИС
        maven {
            url = uri(
                "https://artifactory.2gis.dev/sdk-maven-release"
            )
        }
    }
}

rootProject.name = "SunMap"

include(":app")