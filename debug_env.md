# DEBUG ENV LOG
Android HOME:
```
build-tools
cmdline-tools
licenses
platforms
platform-tools
```

Android Sdk version: android.jar
android-stubs-src.jar
build.prop
core-for-system-modules.jar
data
framework.aidl
optional
package.xml
sdk.properties
skins
source.properties
templates
uiautomator.jar
Sdk manager version: 1.1.17205650 (Android CLI)

Files: 
```
./build.gradle
./debug_env.md
./debug_env.sh
./gradlew
./local.properties
./settings.gradle

./app:
build.gradle
src

./gradle:
wrapper
```

# Code: 
```
==> build.gradle <==
plugins {
    id 'com.android.application' version '8.7.3' apply false
    id 'org.jetbrains.kotlin.android' version '2.0.21' apply false
}
==> settings.gradle <==
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECTS_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "dt_metronome"
include ':app'
==> local.properties <==
sdk.dir=/home/jean_abraham/Android/Sdk
==> app/build.gradle <==
plugins {
    id 'com.android.application'
    id 'org.jetbrains.kotlin.android'
}

android {
    namespace 'com.cocomarck.dtmetronome'
    compileSdk 35
    defaultConfig {
        applicationId "com.cocomarck.dtmetronome"
        minSdk 24
        versionCode 1
        versionName "1.0"
    }
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = '17'
    }
}
```

Run (./gradlew assembleDebug) [exit=1]:
```

```
