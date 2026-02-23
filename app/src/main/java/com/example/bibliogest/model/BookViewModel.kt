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

/**
 * ViewModel pour gérer la logique métier des livres
 * Gère l'état de l'interface utilisateur et communique avec le Repository
 */
class BookViewModel(application: Application) : AndroidViewModel(application) {
    private val bookDao = BiblioDatabase.getDatabase(application).bookDao()
    private val repository = BookRepository(bookDao)

    // Flux de données pour tous les livres
    private val _books: MutableStateFlow<List<Book>> = MutableStateFlow(emptyList())
    val books: StateFlow<List<Book>> = _books

    // Flux de données pour les livres favoris
    private val _favoriteBooks: MutableStateFlow<List<Book>> = MutableStateFlow(emptyList())
    val favoriteBooks: StateFlow<List<Book>> = _favoriteBooks

    init {
        loadBooks()
        loadFavoriteBooks()
    }

    /**
     * Charge tous les livres depuis la base de données
     */
    fun loadBooks() = viewModelScope.launch {
        repository.getAllBooks().collect {
            _books.value = it
        }
    }

    /**
     * Charge uniquement les livres favoris
     */
    fun loadFavoriteBooks() = viewModelScope.launch {
        repository.getFavoriteBooks().collect {
            _favoriteBooks.value = it
        }
    }

    /**
     * Ajoute un nouveau livre
     * @param book Le livre à ajouter
     */
    fun addBook(book: Book) = viewModelScope.launch {
        try {
            repository.insertBook(book)
        } catch (e: Exception) {
            println("Erreur lors de l'ajout du livre: ${e.message}")
        }
    }

    /**
     * Met à jour un livre existant
     * @param book Le livre avec les nouvelles valeurs
     */
    fun updateBook(book: Book) = viewModelScope.launch {
        try {
            repository.updateBook(book)
        } catch (e: Exception) {
            println("Erreur lors de la mise à jour du livre: ${e.message}")
        }
    }

    /**
     * Supprime un livre
     * @param book Le livre à supprimer
     */
    fun deleteBook(book: Book) = viewModelScope.launch {
        try {
            repository.deleteBook(book)
        } catch (e: Exception) {
            println("Erreur lors de la suppression du livre: ${e.message}")
        }
    }

    /**
     * Récupère un livre par son ID
     * @param id ID du livre
     * @return Le livre correspondant ou null
     */
    suspend fun getBookById(id: Int): Book? {
        return try {
            repository.getBookById(id)
        } catch (e: Exception) {
            println("Erreur lors de la récupération du livre: ${e.message}")
            null
        }
    }

    /**
     * Bascule le statut favori d'un livre (favori <-> non favori)
     * @param book Le livre dont on veut changer le statut
     */
    fun toggleFavorite(book: Book) = viewModelScope.launch {
        try {
            val updatedBook = book.copy(isFavorite = !book.isFavorite)
            repository.updateBook(updatedBook)
        } catch (e: Exception) {
            println("Erreur lors de la mise à jour du favori: ${e.message}")
        }
    }
}