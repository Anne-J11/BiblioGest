package com.example.bibliogest.repository

import com.example.bibliogest.database.AuthorDao
import com.example.bibliogest.database.Author
import kotlinx.coroutines.flow.Flow

class AuthorRepository(private val authorDao: AuthorDao) {

    fun getAllAuthors(): Flow<List<Author>> {
        return authorDao.getAllAuthors()
    }

    suspend fun insertAuthor(author: Author) {
        authorDao.insert(author)
    }
}
