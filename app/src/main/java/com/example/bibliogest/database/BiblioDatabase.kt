package com.example.bibliogest.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de données principale de l'application BiblioGest
 * Contient les tables: books et authors
 */
@Database(
    entities = [Book::class, Author::class],
    version = 4,  // Incrémenté à 4 pour les nouvelles modifications
    exportSchema = false
)
abstract class BiblioDatabase : RoomDatabase() {

    /**
     * Accès au DAO des livres
     */
    abstract fun bookDao(): BookDao

    /**
     * Accès au DAO des auteurs
     */
    abstract fun authorDao(): AuthorDao

    companion object {
        private const val NOM_BD = "book_database"

        @Volatile
        private var INSTANCE: BiblioDatabase? = null

        /**
         * Retourne l'instance unique de la base de données (Singleton)
         * Utilise fallbackToDestructiveMigration pour recréer la BDD si nécessaire
         */
        fun getDatabase(context: Context): BiblioDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BiblioDatabase::class.java,
                    NOM_BD
                )
                    .fallbackToDestructiveMigration()  // Recrée la BDD en cas de changement de version
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}