package com.example.bibliogest.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import com.example.bibliogest.database.Author

@Entity(
    tableName = "books",
    foreignKeys = [
        ForeignKey(
            entity = Author::class,
            parentColumns = ["authorId"],
            childColumns = ["authorId"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class Book(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val authorId: Long? = null,
    val title: String,
    val publicationYear: Int? = null,
    val description: String? = null,
    val state: BookState = BookState.INCONNU,
    val isFavorite: Boolean = false
)

enum class BookState {
    NEUF, ANCIEN, INCONNU
}

fun fromBookState(state: BookState): String {
    return when (state) {
        BookState.NEUF -> "Neuf"
        BookState.ANCIEN -> "Ancien"
        BookState.INCONNU -> "Non spécifié"
    }
}
