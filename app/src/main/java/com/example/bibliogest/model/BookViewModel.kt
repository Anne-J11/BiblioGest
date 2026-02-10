package com.example.bibliogest.model

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibliogest.database.BiblioDatabase
import com.example.bibliogest.database.Book
import com.example.bibliogest.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookViewModel(application: Application) : AndroidViewModel(application) {
    private val bookDao = BiblioDatabase.getDatabase(application).bookDao()
    private val repository = BookRepository(bookDao)

    // Flux de données pour tous les livres
    private val _books: MutableStateFlow<List<Book>> = MutableStateFlow(emptyList())
    val books: StateFlow<List<Book>> = _books

    init {
        loadBooks()
    }

    fun loadBooks() = viewModelScope.launch {
        repository.getAllBooks().collect {
            _books.value = it
        }
    }

    // Ajouter un livre
    fun addBook(book: Book) = viewModelScope.launch {
        try {
            repository.insertBook(book)
        } catch (e: Exception) {
            println("Erreur lors de l'ajout du livre: ${e.message}")
        }
    }

    // Mettre à jour un livre
    fun updateBook(book: Book) = viewModelScope.launch {
        try {
            repository.updateBook(book)
        } catch (e: Exception) {
            println("Erreur lors de la mise à jour du livre: ${e.message}")
        }
    }

    // Supprimer un livre
    fun deleteBook(book: Book) = viewModelScope.launch {
        try {
            repository.deleteBook(book)
        } catch (e: Exception) {
            println("Erreur lors de la suppression du livre: ${e.message}")
        }
    }

    // Récupérer un livre par son ID
    suspend fun getBookById(id: Int): Book? {
        return try {
            repository.getBookById(id)
        } catch (e: Exception) {
            println("Erreur lors de la récupération du livre: ${e.message}")
            null
        }
    }

    // Basculer le statut favori d'un livre
    fun toggleFavorite(book: Book) = viewModelScope.launch {
        try {
            val updatedBook = book.copy(isFavorite = !book.isFavorite)
            repository.updateBook(updatedBook)
        } catch (e: Exception) {
            println("Erreur lors de la mise à jour du favori: ${e.message}")
        }
    }
}