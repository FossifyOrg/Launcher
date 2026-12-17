package dk.rpix.launcher.databases

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dk.rpix.launcher.helpers.Converters
import dk.rpix.launcher.interfaces.AppLaunchersDao
import dk.rpix.launcher.interfaces.HiddenIconsDao
import dk.rpix.launcher.interfaces.HomeScreenGridItemsDao
import dk.rpix.launcher.models.AppLauncher
import dk.rpix.launcher.models.HiddenIcon
import dk.rpix.launcher.models.HomeScreenGridItem

@Database(
    entities = [AppLauncher::class, HomeScreenGridItem::class, HiddenIcon::class],
    version = AppsDatabase.VERSION
)
@TypeConverters(Converters::class)
abstract class AppsDatabase : RoomDatabase() {

    abstract fun AppLaunchersDao(): AppLaunchersDao

    abstract fun HomeScreenGridItemsDao(): HomeScreenGridItemsDao

    abstract fun HiddenIconsDao(): HiddenIconsDao

    companion object {
        /** The current schema version. Raising it needs a migration in [AppsDatabaseMigrations]. */
        const val VERSION = 5

        /** The oldest version a user can have: where Rpix Launcher started. */
        const val BASE_VERSION = 5

        const val NAME = "apps.db"

        private var db: AppsDatabase? = null

        fun getInstance(context: Context): AppsDatabase {
            if (db == null) {
                synchronized(AppsDatabase::class) {
                    if (db == null) {
                        db = Room.databaseBuilder(
                            context.applicationContext,
                            AppsDatabase::class.java,
                            NAME
                        )
                            .addMigrations(*AppsDatabaseMigrations.ALL)
                            .build()
                    }
                }
            }
            return db!!
        }
    }
}
