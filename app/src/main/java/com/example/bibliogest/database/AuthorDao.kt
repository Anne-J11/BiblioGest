package com.example.bibliogest.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * DAO (Data Access Object) pour l'entité Author
 * Définit toutes les opérations de base de données pour les auteurs
 */
@Dao
interface AuthorDao {

    /**
     * Insère un nouvel auteur dans la base de données
     * @param author L'auteur à insérer
     * @return L'ID de l'auteur inséré
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuthor(author: Author): Long

    /**
     * Récupère un auteur par son ID
     * @param authorId ID de l'auteur
     * @return L'auteur correspondant ou null si non trouvé
     */
    @Query("SELECT * FROM authors WHERE authorId = :authorId")
    suspend fun getAuthorById(authorId: Long): Author?
}