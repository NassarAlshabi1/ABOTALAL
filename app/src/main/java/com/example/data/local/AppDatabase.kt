package com.example.data.local

import android.content.Context
import com.example.core.security.CryptoManager
import com.example.core.telemetry.OperationTelemetry
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        RouterConnection::class,
        ActivityLog::class,
        CachedHotspotUser::class,
        CachedUserManagerUser::class,
        CachedUserManagerProfile::class,
        CachedHotspotProfile::class,
        CachedRouterStats::class,
        GeneratedBatchEntity::class,
        ExpiredCardArchiveEntry::class,
        BatchJournalEntity::class,
        MaintenanceStateEntity::class,
        CardOutboxEntity::class,
        DistributorEntity::class,
        LedgerEntryEntity::class,
        CredentialChangeJournalEntity::class,
        BatchCredentialStaleEntity::class,
        DistributorProfilePriceEntity::class
    ],
    version = 18,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun routerDao(): RouterDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun cacheDao(): CacheDao
    abstract fun generatedBatchDao(): GeneratedBatchDao
    abstract fun expiredCardArchiveDao(): ExpiredCardArchiveDao
    abstract fun batchJournalDao(): BatchJournalDao
    abstract fun maintenanceStateDao(): MaintenanceStateDao
    abstract fun cardOutboxDao(): CardOutboxDao
    abstract fun distributorDao(): DistributorDao
    abstract fun credentialChangeJournalDao(): CredentialChangeJournalDao
    abstract fun batchCredentialStaleDao(): BatchCredentialStaleDao

    companion object {
        private const val DB_NAME = "netcraft_db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * REAL migration v3 → v4: adds the persisted generated_batches table.
         * No destructive rebuild — cached routers/users/profiles survive updates.
         * Internal (not private) so AppDatabaseMigrationTest can exercise
         * migrate() directly against a bare SupportSQLiteDatabase.
         */
        internal val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `generated_batches` (
                        `batchId` TEXT NOT NULL,
                        `date` TEXT NOT NULL,
                        `profileName` TEXT NOT NULL,
                        `count` INTEGER NOT NULL,
                        `pricePerCard` INTEGER NOT NULL,
                        `prefix` TEXT NOT NULL,
                        `routerHost` TEXT NOT NULL DEFAULT '',
                        `cardsJson` TEXT NOT NULL DEFAULT '[]',
                        PRIMARY KEY(`batchId`)
                    )
                    """.trimIndent()
                )
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.STORAGE_MIGRATION,
                    operation = OperationTelemetry.Operation.DATABASE_MIGRATION,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    storageVersion = 4
                )
            }
        }

        /**
         * REAL migration v4 → v5: adds the expired_card_archive table used by the
         * "صيانة الكروت المنتهية" wizard's local financial-accounts migration step
         * and by the Financial Accounts screen. No destructive rebuild.
         * Internal (not private) so AppDatabaseMigrationTest can exercise
         * migrate() directly against a bare SupportSQLiteDatabase.
         */
        internal val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `expired_card_archive` (
                        `id` TEXT NOT NULL,
                        `routerHost` TEXT NOT NULL,
                        `username` TEXT NOT NULL,
                        `profile` TEXT NOT NULL,
                        `price` REAL NOT NULL DEFAULT 0.0,
                        `archivedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.STORAGE_MIGRATION,
                    operation = OperationTelemetry.Operation.DATABASE_MIGRATION,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    storageVersion = 5
                )
            }
        }

        /**
         * REAL migration v5 → v6: changes `price` from REAL to INTEGER (whole
         * currency units) on cached_usermanager_profiles and
         * expired_card_archive — matches GeneratedBatchEntity.pricePerCard and
         * avoids float rounding drift in financial totals/sums. Confirmed with
         * the app owner that fractional pricing isn't used in real
         * deployments, so CAST(ROUND(price) AS INTEGER) is a no-op for all
         * real existing rows; it's included defensively in case a stray
         * fractional value ever slipped in.
         *
         * SQLite has no ALTER COLUMN TYPE, so each table is rebuilt: create a
         * `_new` table with the correct column type, copy every row across,
         * drop the old table, rename the new one into place. No data is lost
         * — cached_usermanager_profiles is a router-state cache anyway (fully
         * re-synced on the next real fetch), and expired_card_archive rows
         * are copied across with only the price column's representation
         * changing. Internal (not private) so AppDatabaseMigrationTest can
         * exercise migrate() directly against a bare SupportSQLiteDatabase.
         */
        internal val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cached_usermanager_profiles_new` (
                        `name` TEXT NOT NULL,
                        `routerHost` TEXT NOT NULL,
                        `validity` TEXT NOT NULL DEFAULT '30d',
                        `price` INTEGER NOT NULL DEFAULT 0,
                        `sharedUsers` INTEGER NOT NULL DEFAULT 1,
                        `downloadLimit` TEXT NOT NULL DEFAULT 'unlimited',
                        `uptimeLimit` TEXT NOT NULL DEFAULT 'unlimited',
                        `templateName` TEXT NOT NULL DEFAULT '',
                        PRIMARY KEY(`name`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `cached_usermanager_profiles_new`
                        (name, routerHost, validity, price, sharedUsers, downloadLimit, uptimeLimit, templateName)
                    SELECT name, routerHost, validity, CAST(ROUND(price) AS INTEGER), sharedUsers, downloadLimit, uptimeLimit, templateName
                    FROM `cached_usermanager_profiles`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `cached_usermanager_profiles`")
                db.execSQL("ALTER TABLE `cached_usermanager_profiles_new` RENAME TO `cached_usermanager_profiles`")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `expired_card_archive_new` (
                        `id` TEXT NOT NULL,
                        `routerHost` TEXT NOT NULL,
                        `username` TEXT NOT NULL,
                        `profile` TEXT NOT NULL,
                        `price` INTEGER NOT NULL DEFAULT 0,
                        `archivedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `expired_card_archive_new`
                        (id, routerHost, username, profile, price, archivedAt)
                    SELECT id, routerHost, username, profile, CAST(ROUND(price) AS INTEGER), archivedAt
                    FROM `expired_card_archive`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `expired_card_archive`")
                db.execSQL("ALTER TABLE `expired_card_archive_new` RENAME TO `expired_card_archive`")

                OperationTelemetry.record(
                    event = OperationTelemetry.Event.STORAGE_MIGRATION,
                    operation = OperationTelemetry.Operation.DATABASE_MIGRATION,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    storageVersion = 6
                )
            }
        }

        /** v6 → v7: remember the router-computed expiry flag so hydrated
         *  cache rows keep the same expired-card count before the next sync. */
        internal val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `cached_usermanager_users` ADD COLUMN `profileExpired` INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        /** v7 → v8: batch write-ahead journal + maintenance-wizard state.
         *  Purely additive; no existing table is touched. */
        internal val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `batch_journal` (
                        `batchId` TEXT NOT NULL,
                        `routerHost` TEXT NOT NULL DEFAULT '',
                        `profileName` TEXT NOT NULL DEFAULT '',
                        `state` TEXT NOT NULL DEFAULT 'IN_PROGRESS',
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `cardsJson` TEXT NOT NULL DEFAULT '[]',
                        PRIMARY KEY(`batchId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `maintenance_state` (
                        `id` INTEGER NOT NULL,
                        `routerHost` TEXT NOT NULL DEFAULT '',
                        `statusesCsv` TEXT NOT NULL DEFAULT '',
                        `disabledHotspotIdsCsv` TEXT NOT NULL DEFAULT '',
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.STORAGE_MIGRATION,
                    operation = OperationTelemetry.Operation.DATABASE_MIGRATION,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    storageVersion = 8
                )
            }
        }

        /**
         * v8 → v9: encrypt card passwords / batch & journal cardsJson at rest
         * (AES-GCM via Keystore, no Context needed) and scope cache/batches
         * by stable router identity. Existing rows get legacy host-only keys
         * and are preserved for explicit reconciliation — see
         * DatabaseMigration8To9. Internal so tests can inject a fake encryptor
         * via DatabaseMigration8To9.migration(...).
         */
        internal val MIGRATION_8_9 =
            DatabaseMigration8To9.migration(CryptoManager::encryptCardSecret)

        /**
         * v9 → v10: record which menu (User Manager / hotspot) each batch
         * journal belongs to, so an interrupted batch can be resumed
         * against the right menu without guessing. Purely additive; legacy
         * rows default to USER_MANAGER and legacy voucher journals are
         * refused auto-resume by batch-id shape (their mode is unknowable).
         */
        internal val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `batch_journal` ADD COLUMN `mode` TEXT NOT NULL " +
                        "DEFAULT 'USER_MANAGER'"
                )
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.STORAGE_MIGRATION,
                    operation = OperationTelemetry.Operation.DATABASE_MIGRATION,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    storageVersion = 10
                )
            }
        }

        /** v10 → v11: printed-at timestamp per generated batch (B24). */
        internal val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `generated_batches` ADD COLUMN `printedAtEpochMs` " +
                        "INTEGER NOT NULL DEFAULT 0"
                )
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.STORAGE_MIGRATION,
                    operation = OperationTelemetry.Operation.DATABASE_MIGRATION,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    storageVersion = 11
                )
            }
        }

        /** v11 → v12: card-batch outbox (pending-operation bookkeeping over
         *  the journal; no credentials). Backfills one PENDING row per
         *  IN_PROGRESS journal so interrupted batches gain retry tracking;
         *  operationId is a fresh UUID per row. Purely additive. */
        internal val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `card_outbox` (
                        `operationId` TEXT NOT NULL,
                        `batchId` TEXT NOT NULL,
                        `routerKey` TEXT NOT NULL,
                        `state` TEXT NOT NULL DEFAULT 'PENDING',
                        `attempts` INTEGER NOT NULL DEFAULT 0,
                        `lastError` TEXT NOT NULL DEFAULT '',
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`operationId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_card_outbox_batchId` " +
                        "ON `card_outbox` (`batchId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_card_outbox_routerKey_state_createdAt` " +
                        "ON `card_outbox` (`routerKey`, `state`, `createdAt`)"
                )
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO `card_outbox`
                        (operationId, batchId, routerKey, state, attempts, lastError, createdAt, updatedAt)
                    SELECT
                        lower(hex(randomblob(4))) || '-' || lower(hex(randomblob(2))) || '-4' ||
                            substr(lower(hex(randomblob(2))), 2) || '-' ||
                            substr('89ab', abs(random()) % 4 + 1, 1) ||
                            substr(lower(hex(randomblob(2))), 2) || '-' ||
                            lower(hex(randomblob(6))),
                        batchId, routerKey, 'PENDING', 0, '', createdAt, updatedAt
                    FROM `batch_journal` WHERE state = 'IN_PROGRESS'
                    """.trimIndent()
                )
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.STORAGE_MIGRATION,
                    operation = OperationTelemetry.Operation.DATABASE_MIGRATION,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    storageVersion = 12
                )
            }
        }

        /** v12 → v13: local distributor ledger (distributors + entries with
         *  a unique idempotency key). Purely additive; no existing table is
         *  touched and no card/router data moves. */
        internal val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `distributors` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `phone` TEXT NOT NULL DEFAULT '',
                        `note` TEXT NOT NULL DEFAULT '',
                        `createdAtEpochMs` INTEGER NOT NULL,
                        `archived` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `distributor_ledger_entries` (
                        `id` TEXT NOT NULL,
                        `distributorId` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `amount` INTEGER NOT NULL,
                        `cardCount` INTEGER NOT NULL DEFAULT 0,
                        `note` TEXT NOT NULL DEFAULT '',
                        `idempotencyKey` TEXT NOT NULL,
                        `createdAtEpochMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS " +
                        "`index_distributor_ledger_entries_idempotencyKey` " +
                        "ON `distributor_ledger_entries` (`idempotencyKey`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS " +
                        "`index_distributor_ledger_entries_distributorId_createdAtEpochMs` " +
                        "ON `distributor_ledger_entries` (`distributorId`, `createdAtEpochMs`)"
                )
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.STORAGE_MIGRATION,
                    operation = OperationTelemetry.Operation.DATABASE_MIGRATION,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    storageVersion = 13
                )
            }
        }

        /** v13 → v14: credential-change journal (batch password/rename
         *  write-ahead record, items AES-GCM encrypted like batch journal
         *  cards) + stale generated-batch marks. Purely additive; no
         *  existing table is touched and no credential moves. */
        internal val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // v13 ledger amounts were whole units; v14 reads minor units
                // (1/100). Convert once only: the journal table's absence
                // marks a database that has not run this migration yet, so
                // a repeated migrate() cannot multiply amounts again.
                val alreadyMigrated = db.query(
                    "SELECT name FROM sqlite_master WHERE type='table' " +
                        "AND name='credential_change_journal'"
                ).use { it.moveToFirst() }
                val ledgerExists = db.query(
                    "SELECT name FROM sqlite_master WHERE type='table' " +
                        "AND name='distributor_ledger_entries'"
                ).use { it.moveToFirst() }
                if (!alreadyMigrated && ledgerExists) {
                    db.execSQL(
                        "UPDATE `distributor_ledger_entries` SET `amount` = `amount` * 100"
                    )
                }
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `credential_change_journal` (
                        `operationId` TEXT NOT NULL,
                        `routerKey` TEXT NOT NULL,
                        `routerHost` TEXT NOT NULL DEFAULT '',
                        `kind` TEXT NOT NULL DEFAULT 'PASSWORD',
                        `state` TEXT NOT NULL DEFAULT 'IN_PROGRESS',
                        `attempts` INTEGER NOT NULL DEFAULT 0,
                        `lastError` TEXT NOT NULL DEFAULT '',
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `itemsJson` TEXT NOT NULL DEFAULT '[]',
                        PRIMARY KEY(`operationId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS " +
                        "`index_credential_change_journal_routerKey_state_createdAt` " +
                        "ON `credential_change_journal` (`routerKey`, `state`, `createdAt`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS " +
                        "`index_credential_change_journal_state_createdAt` " +
                        "ON `credential_change_journal` (`state`, `createdAt`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `batch_credential_stale` (
                        `batchId` TEXT NOT NULL,
                        `routerKey` TEXT NOT NULL,
                        `markedAt` INTEGER NOT NULL,
                        `reason` TEXT NOT NULL DEFAULT '',
                        PRIMARY KEY(`batchId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS " +
                        "`index_batch_credential_stale_routerKey_markedAt` " +
                        "ON `batch_credential_stale` (`routerKey`, `markedAt`)"
                )
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.STORAGE_MIGRATION,
                    operation = OperationTelemetry.Operation.DATABASE_MIGRATION,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    storageVersion = 14
                )
            }
        }

        /** v14 → v15: which menu (User Manager / Hotspot) each generated
         *  batch belongs to, so Hotspot batches get the same encrypted
         *  local registry, reprint and drift checks as UM batches.
         *  Purely additive; legacy rows default to USER_MANAGER because
         *  Hotspot batches were never recorded before v15. */
        internal val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `generated_batches` ADD COLUMN `mode` TEXT NOT NULL " +
                        "DEFAULT 'USER_MANAGER'"
                )
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.STORAGE_MIGRATION,
                    operation = OperationTelemetry.Operation.DATABASE_MIGRATION,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    storageVersion = 15
                )
            }
        }

        /** v15 → v16: distributor per-profile prices + custody-to-batch
         *  link columns on ledger entries. Purely additive; existing
         *  entries stay unlinked (empty batch/profile/mode) and no
         *  amount or balance changes. */
        internal val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `distributor_ledger_entries` ADD COLUMN " +
                        "`batchId` TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE `distributor_ledger_entries` ADD COLUMN " +
                        "`profileName` TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE `distributor_ledger_entries` ADD COLUMN " +
                        "`mode` TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `distributor_profile_prices` (
                        `distributorId` TEXT NOT NULL,
                        `mode` TEXT NOT NULL,
                        `profileName` TEXT NOT NULL,
                        `priceMinor` INTEGER NOT NULL,
                        `updatedAtEpochMs` INTEGER NOT NULL,
                        PRIMARY KEY(`distributorId`, `mode`, `profileName`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS " +
                        "`index_distributor_profile_prices_distributorId` " +
                        "ON `distributor_profile_prices` (`distributorId`)"
                )
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.STORAGE_MIGRATION,
                    operation = OperationTelemetry.Operation.DATABASE_MIGRATION,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    storageVersion = 16
                )
            }
        }

        /** v16 → v17: grocery points of sale share the distributor
         *  ledger; kind separates lists/totals, location is the shop
         *  area. Purely additive; legacy rows are distributors. */
        internal val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `distributors` ADD COLUMN `kind` TEXT NOT NULL " +
                        "DEFAULT 'DISTRIBUTOR'"
                )
                db.execSQL(
                    "ALTER TABLE `distributors` ADD COLUMN `location` TEXT NOT NULL " +
                        "DEFAULT ''"
                )
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.STORAGE_MIGRATION,
                    operation = OperationTelemetry.Operation.DATABASE_MIGRATION,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    storageVersion = 17
                )
            }
        }

        /** v17 → v18: ledger referential integrity + credential-journal
         *  AAD. Entries/prices gain a foreign key to distributors;
         *  distributors/entries/prices gain CHECK constraints via
         *  table rebuilds. Orphan money rows are preserved under an
         *  archived placeholder distributor (never deleted, never
         *  silently dropped from export); invalid kind normalizes to
         *  DISTRIBUTOR and negative amounts/counts clamp to 0 (domain
         *  always wrote positive; a negative was corrupt and reversed
         *  the balance direction). Credential-journal itemsJson is
         *  re-encrypted from the batch-journal AAD it historically
         *  shared to its own column AAD; rows that cannot decrypt are
         *  left untouched and fail closed on read, as corrupt rows
         *  already did. */
        internal val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1) Distributors with CHECKs.
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `distributors_new` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `phone` TEXT NOT NULL DEFAULT '',
                        `note` TEXT NOT NULL DEFAULT '',
                        `createdAtEpochMs` INTEGER NOT NULL,
                        `archived` INTEGER NOT NULL DEFAULT 0,
                        `kind` TEXT NOT NULL DEFAULT 'DISTRIBUTOR',
                        `location` TEXT NOT NULL DEFAULT '',
                        PRIMARY KEY(`id`),
                        CHECK(`kind` IN ('DISTRIBUTOR', 'GROCERY')),
                        CHECK(`archived` IN (0, 1))
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "INSERT INTO `distributors_new` " +
                        "(id, name, phone, note, createdAtEpochMs, archived, kind, location) " +
                        "SELECT id, name, phone, note, createdAtEpochMs, " +
                        "CASE WHEN archived = 0 THEN 0 ELSE 1 END, " +
                        "CASE WHEN kind IN ('DISTRIBUTOR', 'GROCERY') " +
                        "THEN kind ELSE 'DISTRIBUTOR' END, location " +
                        "FROM `distributors`"
                )
                // Placeholder parties for orphan ledger/price rows so
                // the foreign key can land without deleting money.
                db.execSQL(
                    "INSERT OR IGNORE INTO `distributors_new` " +
                        "(id, name, phone, note, createdAtEpochMs, archived, kind, location) " +
                        "SELECT DISTINCT distributorId, '(موزع محذوف)', '', " +
                        "'سجل يتيم حُفظ عند ترحيل v18', 0, 1, 'DISTRIBUTOR', '' " +
                        "FROM `distributor_ledger_entries` " +
                        "WHERE distributorId NOT IN (SELECT id FROM `distributors_new`)"
                )
                db.execSQL(
                    "INSERT OR IGNORE INTO `distributors_new` " +
                        "(id, name, phone, note, createdAtEpochMs, archived, kind, location) " +
                        "SELECT DISTINCT distributorId, '(موزع محذوف)', '', " +
                        "'سجل يتيم حُفظ عند ترحيل v18', 0, 1, 'DISTRIBUTOR', '' " +
                        "FROM `distributor_profile_prices` " +
                        "WHERE distributorId NOT IN (SELECT id FROM `distributors_new`)"
                )
                db.execSQL("DROP TABLE `distributors`")
                db.execSQL("ALTER TABLE `distributors_new` RENAME TO `distributors`")

                // 2) Ledger entries with FK + CHECKs.
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `distributor_ledger_entries_new` (
                        `id` TEXT NOT NULL,
                        `distributorId` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `amount` INTEGER NOT NULL,
                        `cardCount` INTEGER NOT NULL DEFAULT 0,
                        `note` TEXT NOT NULL DEFAULT '',
                        `idempotencyKey` TEXT NOT NULL,
                        `createdAtEpochMs` INTEGER NOT NULL,
                        `batchId` TEXT NOT NULL DEFAULT '',
                        `profileName` TEXT NOT NULL DEFAULT '',
                        `mode` TEXT NOT NULL DEFAULT '',
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`distributorId`) REFERENCES `distributors`(`id`)
                            ON UPDATE NO ACTION ON DELETE NO ACTION,
                        CHECK(`amount` >= 0),
                        CHECK(`cardCount` >= 0)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "INSERT INTO `distributor_ledger_entries_new` " +
                        "(id, distributorId, type, amount, cardCount, note, " +
                        "idempotencyKey, createdAtEpochMs, batchId, profileName, mode) " +
                        "SELECT id, distributorId, type, MAX(amount, 0), " +
                        "MAX(cardCount, 0), note, idempotencyKey, " +
                        "createdAtEpochMs, batchId, profileName, mode " +
                        "FROM `distributor_ledger_entries`"
                )
                db.execSQL("DROP TABLE `distributor_ledger_entries`")
                db.execSQL(
                    "ALTER TABLE `distributor_ledger_entries_new` " +
                        "RENAME TO `distributor_ledger_entries`"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS " +
                        "`index_distributor_ledger_entries_idempotencyKey` " +
                        "ON `distributor_ledger_entries` (`idempotencyKey`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS " +
                        "`index_distributor_ledger_entries_distributorId_createdAtEpochMs` " +
                        "ON `distributor_ledger_entries` (`distributorId`, `createdAtEpochMs`)"
                )

                // 3) Profile prices with FK + CHECK.
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `distributor_profile_prices_new` (
                        `distributorId` TEXT NOT NULL,
                        `mode` TEXT NOT NULL,
                        `profileName` TEXT NOT NULL,
                        `priceMinor` INTEGER NOT NULL,
                        `updatedAtEpochMs` INTEGER NOT NULL,
                        PRIMARY KEY(`distributorId`, `mode`, `profileName`),
                        FOREIGN KEY(`distributorId`) REFERENCES `distributors`(`id`)
                            ON UPDATE NO ACTION ON DELETE NO ACTION,
                        CHECK(`priceMinor` >= 0)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "INSERT INTO `distributor_profile_prices_new` " +
                        "(distributorId, mode, profileName, priceMinor, updatedAtEpochMs) " +
                        "SELECT distributorId, mode, profileName, " +
                        "MAX(priceMinor, 0), updatedAtEpochMs " +
                        "FROM `distributor_profile_prices`"
                )
                db.execSQL("DROP TABLE `distributor_profile_prices`")
                db.execSQL(
                    "ALTER TABLE `distributor_profile_prices_new` " +
                        "RENAME TO `distributor_profile_prices`"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS " +
                        "`index_distributor_profile_prices_distributorId` " +
                        "ON `distributor_profile_prices` (`distributorId`)"
                )

                // 4) Credential-journal AAD: decrypt under the historic
                // batch-journal label, re-encrypt under its own.
                val journalExists = db.query(
                    "SELECT name FROM sqlite_master WHERE type='table' " +
                        "AND name='credential_change_journal'"
                ).use { it.moveToFirst() }
                if (journalExists) {
                    val rows = mutableListOf<Pair<String, String>>()
                    db.query(
                        "SELECT operationId, itemsJson FROM credential_change_journal"
                    ).use { cursor ->
                        while (cursor.moveToNext()) {
                            rows += cursor.getString(0) to
                                (cursor.getString(1) ?: "")
                        }
                    }
                    for ((operationId, stored) in rows) {
                        if (!stored.startsWith("enc:v2:")) continue
                        val plain = try {
                            CryptoManager.decryptCardSecret(
                                stored, CardSecretAad.BATCH_JOURNAL_CARDS,
                            )
                        } catch (_: Exception) {
                            // Already new-AAD or corrupt: leave it;
                            // corrupt rows fail closed on read.
                            continue
                        }
                        val reencrypted = CryptoManager.encryptCardSecret(
                            plain, CardSecretAad.CREDENTIAL_JOURNAL_ITEMS,
                        )
                        db.execSQL(
                            "UPDATE credential_change_journal " +
                                "SET itemsJson = ? WHERE operationId = ?",
                            arrayOf(reencrypted, operationId),
                        )
                    }
                }
                OperationTelemetry.record(
                    event = OperationTelemetry.Event.STORAGE_MIGRATION,
                    operation = OperationTelemetry.Operation.DATABASE_MIGRATION,
                    outcome = OperationTelemetry.Outcome.SUCCESS,
                    storageVersion = 18
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                )
                    // Real migrations going forward. v1/v2 databases predate schema
                    // tracking (they were always rebuilt destructively), so only
                    // those two legacy versions keep the destructive fallback.
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16, MIGRATION_16_17, MIGRATION_17_18)
                    .fallbackToDestructiveMigrationFrom(false, 1, 2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
