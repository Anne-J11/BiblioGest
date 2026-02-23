package com.example.bibliogest.model

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.bibliogest.database.Author
import com.example.bibliogest.database.BiblioDatabase
import com.example.bibliogest.repository.AuthorRepository

/**
 * ViewModel pour gérer la logique métier des auteurs
 */
class AuthorViewModel(application: Application) : AndroidViewModel(application) {

    private val authorDao = BiblioDatabase.getDatabase(application).authorDao()
    private val repository = AuthorRepository(authorDao)

    /**
     * Ajoute un nouvel auteur dans la base de données
     * @param author L'auteur à ajouter
     * @return L'ID de l'auteur inséré
     */
    suspend fun addAuthor(author: Author): Long {
        return repository.insertAuthor(author)
    }

    /**
     * Récupère un auteur par son ID
     * @param authorId ID de l'auteur
     * @return L'auteur correspondant ou null
     */
    suspend fun getAuthorById(authorId: Long): Author? {
        return repository.getAuthorById(authorId)
    }
}