package com.example.bibliogest.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Book::class, Author::class],
    version = 3,  // Version 3 pour ajouter la table authors
    exportSchema = false
)
abstract class BiblioDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun authorDao(): AuthorDao

    companion object {
        private const val NOM_BD = "book_database"

        @Volatile
        private var INSTANCE: BiblioDatabase? = null

        fun getDatabase(context: Context): BiblioDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BiblioDatabase::class.java,
                    NOM_BD
                )
                    .fallbackToDestructiveMigration()  // Supprime et recrée la BDD
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}