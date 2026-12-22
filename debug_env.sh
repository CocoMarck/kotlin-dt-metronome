#!/bin/bash
set -u
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"

android=$(ls "$ANDROID_HOME")
android_35=$(ls "$ANDROID_HOME/platforms/android-35")
sdkmanager_version=$(sdkmanager --version)

files=$(ls ./*)
code=$(
    head -n 100 build.gradle settings.gradle local.properties app/build.gradle 2>&1 || true)

build_cmd="./gradlew assembleDebug"
build_out=$(bash -c "$build_cmd")
build_rc=$?

{
    echo "# DEBUG ENV LOG"
    echo "Android HOME:"
    echo '```'; echo "$android" ;echo '```'
    echo
    echo "Android Sdk version: $android_35"
    echo "Sdk manager version: $sdkmanager_version"
    echo
    echo "Files: "
    echo '```'; echo "$files"; echo '```'
    echo
    echo "# Code: "
    echo '```'; echo "$code"; echo '```'
    echo
    echo "Run ($build_cmd) [exit=$build_rc]:"
    echo '```'; echo "$build_out"; echo '```'
} > "debug_env.md"

