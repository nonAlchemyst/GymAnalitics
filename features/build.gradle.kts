plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "ru.koldun.features"
    compileSdk {
        version = release(37)
    }
}

dependencies {
    api(project(":features:main"))
}