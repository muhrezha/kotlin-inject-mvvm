package co.id.rezha.professional.data.local.database


import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import co.id.rezha.professional.data.local.dao.TodoDao
import co.id.rezha.professional.data.local.dao.TokenDao
import co.id.rezha.professional.data.local.tables.Todo
import co.id.rezha.professional.data.local.tables.Token

@Database(
    entities =
    [
        Todo::class, // versi 1
        Token::class // upgrade versi 2
    ],
//    version = 1,
//    version = 2,
//    version = 3, // upgrade versi 3 alter tabel todos - versi
//    version = 4, // upgrade versi 4 alter tabel todos - okelah
//    version = 5, // upgrade versi 5 alter tabel todos - fixed
    version = 6, // upgrade versi 6 alter tabel todos - finish_upgrade
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun todoDao(): TodoDao

    abstract fun tokenDao(): TokenDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "prof_database.db")
                    .addMigrations(
                        AppMigration.MIGRATION_1_2,
                        AppMigration.MIGRATION_2_3,
                        AppMigration.MIGRATION_3_4,
                        AppMigration.MIGRATION_4_5,
                        AppMigration.MIGRATION_5_6,
                    )
                    .fallbackToDestructiveMigration() // untuk development
                    .allowMainThreadQueries()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

object AppMigration{
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            try {
                database.execSQL("""
                        CREATE TABLE IF NOT EXISTS token (
                            refresh_token TEXT,
                            access_token TEXT,
                            token_type TEXT,
                            expires_in INTEGER,
                            fcm_token TEXT,
                            is_pakar_active INTEGER DEFAULT 0,
                            papri_refresh_token TEXT,
                            pakar_refresh_token TEXT,
                            created_at INTEGER NOT NULL,
                            updated_at INTEGER NOT NULL
                        )
                    """.trimIndent())
            } catch (e: Exception) {
                //do nothing
            }
        }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            try {
                database.execSQL("ALTER TABLE `todos` ADD COLUMN `versi` TEXT NOT NULL DEFAULT ''")
            } catch (e: Exception) {
                //do nothing
            }
        }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(database: SupportSQLiteDatabase) {
            try {
                database.execSQL("ALTER TABLE `todos` ADD COLUMN `okelah` TEXT NOT NULL DEFAULT ''")
            } catch (e: Exception) {
                //do nothing
            }
        }
    }

    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(database: SupportSQLiteDatabase) {
            try {
                database.execSQL("ALTER TABLE `todos` ADD COLUMN `fixed` TEXT NOT NULL DEFAULT ''")
            } catch (e: Exception) {
                //do nothing
            }
        }
    }

    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(database: SupportSQLiteDatabase) {
            try {
                database.execSQL("ALTER TABLE `todos` ADD COLUMN `finish_upgrade` TEXT NOT NULL DEFAULT ''")
            } catch (e: Exception) {
                //do nothing
            }
        }
    }
}

