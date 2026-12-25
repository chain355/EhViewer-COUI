plugins {
    alias(libs.plugins.ehviewer.multiplatform.library.compose)
}

kotlin {
    sourceSets {
        androidMain {
            dependencies {
                api(projects.core.common)
                api(libs.compose.material3)
                api(libs.compose.material.icons.core)
                api(libs.compose.material3.adaptive)
                api(libs.androidx.lifecycle.compose)
                api(libs.androidx.lifecycle.viewmodel.compose)
                api(libs.coui)
                api(libs.coui.material3)
                api(libs.coui.icons)
                implementation(libs.compose.ui.backhandler)
                implementation(libs.compose.ui.tooling.preview)
                api(project.dependencies.platform(libs.compose.bom))
                api(libs.compose.foundation)
                implementation(libs.androidx.activity.compose)
            }
        }
    }
}
