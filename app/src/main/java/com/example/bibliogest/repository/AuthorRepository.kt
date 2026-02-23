package com.example.bibliogest.repository

import com.example.bibliogest.database.Author
import com.example.bibliogest.database.AuthorDao

/**
 * Repository pour gérer les opérations sur les auteurs
 * Centralise l'accès aux données des auteurs
 */
class AuthorRepository(private val authorDao: AuthorDao) {

    /**
     * Ajoute un nouvel auteur
     * @param author L'auteur à ajouter
     * @return L'ID de l'auteur inséré
     */
    suspend fun insertAuthor(author: Author): Long {
        return authorDao.insertAuthor(author)
    }

    /**
     * Récupère un auteur par son ID
     * @param authorId ID de l'auteur
     * @return L'auteur correspondant ou null
     */
    suspend fun getAuthorById(authorId: Long): Author? {
        return authorDao.getAuthorById(authorId)
    }
}