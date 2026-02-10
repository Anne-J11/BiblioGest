package com.example.bibliogest.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.bibliogest.database.Author
import com.example.bibliogest.database.Book

@Database(
    entities = [Book::class, Author::class],
    version = 2,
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
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
