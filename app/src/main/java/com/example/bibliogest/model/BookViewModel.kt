package com.example.bibliogest.model

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibliogest.database.Book
import com.example.bibliogest.database.BookDatabase
import com.example.bibliogest.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class BookViewModel(application: Application) : AndroidViewModel(application) {
    private val bookDao = BookDatabase.getDatabase(application).bookDao()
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
        try {
            return repository.getBookById(id)

        } catch (e: Exception) {
            println("Erreur lors de la récuérpation du livre: ${e.message}")

        }
        return null
    }


}