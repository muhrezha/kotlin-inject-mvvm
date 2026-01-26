package co.id.rezha.professional.utils

import android.content.Context
import androidx.room.Room
import co.id.rezha.professional.data.local.database.AppDatabase
import co.id.rezha.professional.data.local.database.AppMigration.MIGRATION_1_2
import co.id.rezha.professional.data.local.database.AppMigration.MIGRATION_2_3

// get default AppDatabase
//val Context.defaultAppDatabase
//    get() = Room.databaseBuilder(this, AppDatabase::class.java, "app_database")
//        .addMigrations(
//            MIGRATION_1_2,
//            MIGRATION_2_3,
//        )
//        .allowMainThreadQueries()
//        .fallbackToDestructiveMigration()
//        .build()