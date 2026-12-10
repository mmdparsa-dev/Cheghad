plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.kotlin.serialization) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.roborazzi) apply false
  alias(libs.plugins.cyclonedx.bom) apply false
}

group = "com.mmdparsadev.cheghad"
version = "1.1.5"

// CycloneDX walks subproject configurations from root, which conflicts with Isolated Projects on normal builds.
if (gradle.startParameter.taskNames.any { it.contains("cyclonedx", ignoreCase = true) }) {
  apply(plugin = libs.plugins.cyclonedx.bom.get().pluginId)
}