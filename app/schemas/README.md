# Room schema exports

`AppDatabase` has `exportSchema = true` and `app/build.gradle.kts` sets
`room.schemaLocation` to this directory, but no schema JSON baseline has
been committed yet (only `.gitkeep`). Without a committed baseline,
`MigrationTestHelper` cannot validate migrations against the real Room
schema, which is why `AppDatabaseMigrationTest` currently asserts the exact
table/column/index shape of each migration by hand.

Do **not** hand-write a schema JSON here — an invented baseline that does
not match Room's generated identity hash is worse than none.

To establish the baseline, run the manual **CI → generate-baselines** job
(workflow_dispatch only; it compiles, writes lockfiles, and uploads
`generated-baselines` artifact), download it, and commit the files as-is.
Or on a machine with the Android SDK:

1. Compile once, e.g. `./gradlew :app:compileDebugKotlin` (the Room
   compiler writes `com.example.data.local.AppDatabase/17.json` here).
2. Commit the generated JSON as-is.
3. Add a `MigrationTestHelper` test that creates a v12 database from the
   baseline history and migrates to 17, alongside the existing direct
   migration tests.

Repeat for every future version bump: generate, commit, extend the helper
test. Note the distributor-ledger amounts are `Long` minor units in Kotlin
but plain `INTEGER` in SQLite; MIGRATION_13_14 converts v13 whole-unit
amounts to minor units exactly once. A future foreign-key/CHECK hardening
of `distributor_ledger_entries` would need a future v18 migration (after v17 is device-verified).
