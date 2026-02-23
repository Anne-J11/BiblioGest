package com.example.bibliogest.repository

import com.example.bibliogest.database.Book
import com.example.bibliogest.database.BookDao
import kotlinx.coroutines.flow.Flow

/**
 * Repository pour gérer les opérations sur les livres
 * Centralise l'accès aux données et fait l'intermédiaire entre le ViewModel et le DAO
 */
class BookRepository(private val bookDao: BookDao) {

    /**
     * Récupère tous les livres
     * @return Flow qui émet la liste de tous les livres
     */
    fun getAllBooks(): Flow<List<Book>> {
        return bookDao.getAllBooks()
    }

    /**
     * Récupère uniquement les livres favoris
     * @return Flow qui émet la liste des livres favoris
     */
    fun getFavoriteBooks(): Flow<List<Book>> {
        return bookDao.getFavoriteBooks()
    }

    /**
     * Récupère un livre par son ID
     * @param id ID du livre
     * @return Le livre correspondant ou null
     */
    suspend fun getBookById(id: Int): Book? {
        return bookDao.getBookById(id)
    }

    /**
     * Ajoute un nouveau livre
     * @param book Le livre à ajouter
     * @return L'ID du livre inséré
     */
    suspend fun insertBook(book: Book): Long {
        return bookDao.insertBook(book)
    }

    /**
     * Met à jour un livre existant
     * @param book Le livre avec les nouvelles valeurs
     */
    suspend fun updateBook(book: Book) {
        bookDao.updateBook(book)
    }

    /**
     * Supprime un livre
     * @param book Le livre à supprimer
     */
    suspend fun deleteBook(book: Book) {
        bookDao.deleteBook(book)
    }
}