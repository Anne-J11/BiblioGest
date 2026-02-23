package com.example.bibliogest.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) pour l'entité Book
 * Définit toutes les opérations de base de données pour les livres
 */
@Dao
interface BookDao {

    /**
     * Récupère tous les livres triés par titre
     * @return Flow qui émet la liste de tous les livres
     */
    @Query("SELECT * FROM books ORDER BY title ASC")
    fun getAllBooks(): Flow<List<Book>>

    /**
     * Récupère uniquement les livres marqués comme favoris
     * @return Flow qui émet la liste des livres favoris
     */
    @Query("SELECT * FROM books WHERE isFavorite = 1 ORDER BY title ASC")
    fun getFavoriteBooks(): Flow<List<Book>>

    /**
     * Récupère un livre par son ID
     * @param bookId ID du livre à récupérer
     * @return Le livre correspondant ou null si non trouvé
     */
    @Query("SELECT * FROM books WHERE id = :bookId")
    suspend fun getBookById(bookId: Int): Book?

    /**
     * Insère un nouveau livre dans la base de données
     * @param book Le livre à insérer
     * @return L'ID du livre inséré
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: Book): Long

    /**
     * Met à jour un livre existant
     * @param book Le livre avec les nouvelles valeurs
     */
    @Update
    suspend fun updateBook(book: Book)

    /**
     * Supprime un livre de la base de données
     * @param book Le livre à supprimer
     */
    @Delete
    suspend fun deleteBook(book: Book)
}