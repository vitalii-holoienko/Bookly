// Top-level build file: declares plugins and their versions for all modules.
// "apply false" = put the plugin on the build classpath without applying it here.
plugins {
    alias(libs.plugins.android.application) apply false
    // AGP 9 has Kotlin built in, so modules don't apply this plugin.
    // Declaring it here only pins the Kotlin Gradle Plugin version that AGP uses.
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
}
