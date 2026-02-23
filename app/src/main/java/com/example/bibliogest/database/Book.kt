package com.example.bibliogest.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entité représentant un livre dans la base de données.
 *
 * Relations:
 * - authorId: Clé étrangère vers la table authors (SET_NULL si l'auteur est supprimé)
 * - author: Champ texte pour le nom complet de l'auteur (synchronisé avec la table authors)
 */
@Entity(
    tableName = "books",
    foreignKeys = [
        ForeignKey(
            entity = Author::class,
            parentColumns = ["authorId"],
            childColumns = ["authorId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["authorId"])]
)
data class Book(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Nom complet de l'auteur (ex: "Victor Hugo")
    val author: String,

    // Clé étrangère vers la table authors
    val authorId: Long? = null,

    // Informations du livre
    val title: String,
    val publicationYear: Int? = null,
    val description: String? = null,
    val state: BookState = BookState.INCONNU,
    val isFavorite: Boolean = false
)

/**
 * États possibles d'un livre
 */
enum class BookState {
    NEUF,      // Livre neuf
    ANCIEN,    // Livre ancien/occasion
    INCONNU    // État non spécifié
}

/**
 * Convertit un BookState en chaîne lisible
 */
fun fromBookState(state: BookState): String {
    return when (state) {
        BookState.NEUF -> "Neuf"
        BookState.ANCIEN -> "Ancien"
        BookState.INCONNU -> "Non spécifié"
    }
}