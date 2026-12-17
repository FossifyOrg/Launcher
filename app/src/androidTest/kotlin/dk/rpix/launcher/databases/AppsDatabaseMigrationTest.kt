package dk.rpix.launcher.databases

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dk.rpix.launcher.helpers.ITEM_TYPE_FOLDER
import dk.rpix.launcher.helpers.ITEM_TYPE_ICON
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Every exported schema must migrate to the current one without losing the home screen,
 * because a crash or an empty home screen after an update is the worst thing a launcher can do.
 */
@RunWith(AndroidJUnit4::class)
class AppsDatabaseMigrationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val testDbName = "migration-test.db"

    @get:Rule
    val helper = MigrationTestHelper(instrumentation, AppsDatabase::class.java)

    @After
    fun deleteTestDatabase() {
        context.deleteDatabase(testDbName)
    }

    private fun exportedVersions(): List<Int> =
        instrumentation.context.assets.list(AppsDatabase::class.java.name).orEmpty()
            .map { it.removeSuffix(".json").toInt() }
            .sorted()

    @Test
    fun everyVersionFromTheBaseOnIsExported() {
        val expected = (AppsDatabase.BASE_VERSION..AppsDatabase.VERSION).toList()
        assertEquals(
            "Build once after raising AppsDatabase.VERSION, so that Room exports the schema",
            expected,
            exportedVersions().filter { it >= AppsDatabase.BASE_VERSION }
        )
    }

    @Test
    fun thereIsAMigrationForEveryVersionStep() {
        val steps = AppsDatabaseMigrations.ALL.map { it.startVersion to it.endVersion }.toSet()
        for (version in AppsDatabase.BASE_VERSION until AppsDatabase.VERSION) {
            assertTrue("No migration from $version to ${version + 1}", (version to version + 1) in steps)
        }
    }

    @Test
    fun everyExportedVersionMigratesAndKeepsTheHomeScreen() {
        for (version in exportedVersions().filter { it >= AppsDatabase.BASE_VERSION }) {
            context.deleteDatabase(testDbName)
            helper.createDatabase(testDbName, version).use { insertHomeScreen(it) }

            // checks that the migrated schema is exactly the current one
            helper.runMigrationsAndValidate(
                testDbName, AppsDatabase.VERSION, true, *AppsDatabaseMigrations.ALL
            ).close()

            // and that the app itself can open it and read everything back
            val db = Room.databaseBuilder(context, AppsDatabase::class.java, testDbName)
                .addMigrations(*AppsDatabaseMigrations.ALL)
                .allowMainThreadQueries()
                .build()
            try {
                val items = db.HomeScreenGridItemsDao().getAllItems().sortedBy { it.id }
                assertEquals("home screen items from version $version", 3, items.size)
                val (icon, folder, iconInFolder) = items
                assertEquals("org.example.mail", icon.packageName)
                assertEquals(2 to 1, icon.left to icon.top)
                assertEquals(1, icon.page)
                assertEquals(ITEM_TYPE_FOLDER, folder.type)
                assertTrue(folder.docked)
                assertEquals(folder.id, iconInFolder.parentId)

                assertEquals(listOf("org.example.mail"), db.AppLaunchersDao().getAppLaunchers().map { it.packageName })
                assertEquals(listOf("org.example.hidden"), db.HiddenIconsDao().getHiddenIcons().map { it.packageName })
            } finally {
                db.close()
            }
        }
    }

    // Written with SQL in the columns of version 5. A later version that removes or renames one
    // of these columns needs its own insert here.
    private fun insertHomeScreen(db: SupportSQLiteDatabase) {
        db.execSQL(
            "INSERT INTO apps (id, title, package_name, activity_name, `order`, thumbnail_color) " +
                "VALUES (1, 'Mail', 'org.example.mail', 'org.example.mail.Main', 0, -16777216)"
        )
        db.execSQL(
            "INSERT INTO home_screen_grid_items (id, `left`, `top`, `right`, bottom, page, package_name, " +
                "activity_name, title, type, class_name, widget_id, shortcut_id, icon, docked, parent_id) VALUES " +
                "(1, 2, 1, 2, 1, 1, 'org.example.mail', 'org.example.mail.Main', 'Mail', $ITEM_TYPE_ICON, '', -1, '', NULL, 0, NULL), " +
                "(2, 0, 4, 0, 4, 0, '', '', 'Folder', $ITEM_TYPE_FOLDER, '', -1, '', NULL, 1, NULL), " +
                "(3, 0, 0, 0, 0, 0, 'org.example.notes', 'org.example.notes.Main', 'Notes', $ITEM_TYPE_ICON, '', -1, '', NULL, 0, 2)"
        )
        db.execSQL(
            "INSERT INTO hidden_icons (id, package_name, activity_name, title) " +
                "VALUES (1, 'org.example.hidden', 'org.example.hidden.Main', 'Hidden')"
        )
    }
}
