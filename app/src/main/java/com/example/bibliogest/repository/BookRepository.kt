package com.example.bibliogest.repository

import com.example.bibliogest.database.Book
import com.example.bibliogest.database.BookDao
import kotlinx.coroutines.flow.Flow

class BookRepository(private val bookDao: BookDao) {

    // Récupérer tous les livres
    fun getAllBooks(): Flow<List<Book>> {
        return bookDao.getAllBooks()
    }

    // Récupérer un livre par son ID
    suspend fun getBookById(id: Int): Book? {
        return bookDao.getBookById(id)
    }

    // Ajouter un nouveau livre
    suspend fun insertBook(book: Book): Long {
        return bookDao.insertBook(book)
    }

    // Mettre à jour un livre
    suspend fun updateBook(book: Book) {
        bookDao.updateBook(book)
    }

    // Supprimer un livre
    suspend fun deleteBook(book: Book) {
        bookDao.deleteBook(book)
    }
}