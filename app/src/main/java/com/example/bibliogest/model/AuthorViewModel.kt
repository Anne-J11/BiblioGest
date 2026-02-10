package com.example.bibliogest.model

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.bibliogest.database.Author
import com.example.bibliogest.database.BiblioDatabase
import com.example.bibliogest.repository.AuthorRepository

class AuthorViewModel(application: Application) : AndroidViewModel(application) {

    private val authorDao = BiblioDatabase.getDatabase(application).authorDao()
    private val repository = AuthorRepository(authorDao)

    /**
     * Ajoute un auteur et retourne son nouvel ID.
     * C'est une fonction suspendue, elle doit être appelée depuis une coroutine.
     */
    suspend fun addAuthor(author: Author): Long {
        return repository.insertAuthor(author)
    }
}
