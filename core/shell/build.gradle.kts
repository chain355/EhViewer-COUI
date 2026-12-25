plugins {
    alias(libs.plugins.ehviewer.multiplatform.library.compose)
}

kotlin {
    sourceSets {
        androidMain {
            dependencies {
                api(projects.core.common)
                api(projects.core.data)
                api(projects.core.i18n)
                api(projects.core.ui)
                api(libs.androidx.paging.compose)
                api(libs.material.kolor)
                implementation(project.dependencies.platform(libs.coil.bom))
                implementation(libs.coil.compose)
                implementation(libs.moko.resources.compose)
                implementation(libs.compose.ui.backhandler)
                implementation(libs.compose.ui.tooling.preview)
                api(project.dependencies.platform(libs.compose.bom))
                api(libs.compose.foundation)
                implementation(libs.androidx.activity.compose)
            }
        }
    }
}
