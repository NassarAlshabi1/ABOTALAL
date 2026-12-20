// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.kotlin.jvm) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.roborazzi) apply false
  alias(libs.plugins.secrets) apply false
}

// Dependency locking: every version in the catalog is already pinned exactly (no dynamic
// ranges), and locking additionally freezes the transitive graph. Lock state is generated
// once with `./gradlew :app:dependencies :l2tp-core:dependencies --write-locks` and the
// resulting gradle.lockfile files are committed; from then on this block enforces them.
// Until a lockfile exists, normal builds stay unlocked so a fresh checkout still builds,
// while --write-locks itself activates locking so the state can be created.
allprojects {
  dependencyLocking {
    if (gradle.startParameter.isWriteDependencyLocks || file("gradle.lockfile").exists()) {
      lockAllConfigurations()
    }
  }
}
