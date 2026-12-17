package dk.rpix.launcher.databases

import androidx.room.migration.Migration

/**
 * Every migration of [AppsDatabase], from version [AppsDatabase.BASE_VERSION] on.
 *
 * Version 5 is where Rpix Launcher started: Fossify removed its older migrations, and the new
 * app ID means nobody updates from those databases. For each schema change:
 *
 * 1. raise [AppsDatabase.VERSION] and build, so that Room exports the new schema to app/schemas,
 * 2. add a migration here, e.g. `Migration(5, 6) { db -> db.execSQL("ALTER TABLE ...") }`,
 * 3. run AppsDatabaseMigrationTest, which migrates every exported schema to the current one.
 *
 * Never use fallbackToDestructiveMigration: it would delete the users' home screens.
 */
object AppsDatabaseMigrations {
    val ALL: Array<Migration> = arrayOf()
}
