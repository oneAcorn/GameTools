pluginManagement {
    repositories {
        // 阿里云镜像（Android 插件 + 公共库 + Gradle 插件门户）
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/public")
        maven("https://maven.aliyun.com/repository/gradle-plugin")
        // 腾讯云镜像（阿里云缺包时的第二选择）
        maven("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
        maven("https://mirrors.cloud.tencent.com/nexus/repository/gradle-plugin/")

        // 官方仓库兜底
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // 阿里云镜像
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/public")
        // 腾讯云镜像
        maven("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
        // JitPack（AndroidAutoSize 等 com.github.* 依赖），镜像不稳定，直接用源站
        maven("https://jitpack.io")

        // 官方仓库兜底
        google()
        mavenCentral()
    }
}

rootProject.name = "GameTools"
include(":app")
