plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
val libraryDir = layout.buildDirectory.dir("generated/reader")
val packLibrary by tasks.registering(Exec::class) {
    val packer = rootProject.file("tools/pack.py")
    inputs.file(packer)
    inputs.dir("src/main/assets")
    outputs.dir(libraryDir)
    val python = if (System.getProperty("os.name").startsWith("Windows")) "python" else "python3"
    commandLine(python, packer.absolutePath, libraryDir.get().asFile.absolutePath)
}
tasks.named("preBuild") { dependsOn(packLibrary) }
android {
    sourceSets["main"].assets.setSrcDirs(listOf(libraryDir.get().asFile))
    sourceSets["androidTest"].assets.srcDir("src/main/assets")
    namespace = "org.gasczoology.valueeducation"
    compileSdk = 35
    defaultConfig {
        applicationId = "org.gasczoology.valueeducation"
        minSdk = 23
        targetSdk = 35
        versionCode = 4
        versionName = "0.4.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.12.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
