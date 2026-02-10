package com.example.bibliogest.repository

import com.example.bibliogest.database.Author
import com.example.bibliogest.database.AuthorDao

class AuthorRepository(private val authorDao: AuthorDao) {

    // Ajouter un nouvel auteur
    suspend fun insertAuthor(author: Author): Long {
        return authorDao.insertAuthor(author)
    }
}