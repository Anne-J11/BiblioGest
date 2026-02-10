package com.example.bibliogest.model

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibliogest.database.AuthorDao
import com.example.bibliogest.database.BiblioDatabase
import com.example.bibliogest.repository.AuthorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class AuthorViewModel(application: Application) : AndroidViewModel(application) {

    private val authorDao: AuthorDao = BiblioDatabase.getDatabase(application).authorDao()
    private val repository: AuthorRepository = AuthorRepository(authorDao)

    val allAuthors: Flow<List<Author>> = repository.getAllAuthors()

    fun getAuthorById(id: Int): Author? {
        // This should be a suspend function or return a Flow
        return null
    }

    fun addAuthor(author: Author) {
        viewModelScope.launch {
            repository.insertAuthor(author)
        }
    }
}
