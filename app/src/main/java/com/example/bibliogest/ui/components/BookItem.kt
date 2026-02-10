package com.example.bibliogest.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bibliogest.database.Book
import com.example.bibliogest.database.BookState
import com.example.bibliogest.database.fromBookState
import com.example.bibliogest.ui.theme.BiblioGestTheme


@Composable
fun BookItem(
    book: Book,
    onItemClick: () -> Unit,
    onFavoriteClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onItemClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Section principale avec les informations du livre
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Titre du livre
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Auteur
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Par ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Année et État
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Année de publication
                    Text(
                        text = "📅 ${book.publicationYear ?: "N/A"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )

                    // État du livre avec badge coloré
                    if (book.state != BookState.INCONNU) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = when (book.state) {
                                BookState.NEUF -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                                BookState.ANCIEN -> Color(0xFFFF9800).copy(alpha = 0.2f)
                                else -> Color.Gray.copy(alpha = 0.2f)
                            },
                            modifier = Modifier.clip(RoundedCornerShape(4.dp))
                        ) {
                            Text(
                                text = fromBookState(book.state),
                                style = MaterialTheme.typography.labelSmall,
                                color = when (book.state) {
                                    BookState.NEUF -> Color(0xFF2E7D32)
                                    BookState.ANCIEN -> Color(0xFFE65100)
                                    else -> Color.Gray
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Bouton favoris
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = if (book.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (book.isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
                    tint = if (book.isFavorite) Color(0xFFE91E63) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BookItemPreview() {
    BiblioGestTheme {
        Column {
            BookItem(
                book = Book(
                    id = 1,
                    title = "Le Petit Prince",
                    author = "Antoine de Saint-Exupéry",
                    publicationYear = 1943,
                    description = "Un conte philosophique et poétique",
                    state = BookState.NEUF,
                    isFavorite = true
                ),
                onItemClick = {},
                onFavoriteClick = {}
            )

            Spacer(modifier = Modifier.height(8.dp))

            BookItem(
                book = Book(
                    id = 2,
                    title = "1984",
                    author = "George Orwell",
                    publicationYear = 1949,
                    description = "Un roman dystopique",
                    state = BookState.ANCIEN,
                    isFavorite = false
                ),
                onItemClick = {},
                onFavoriteClick = {}
            )

            Spacer(modifier = Modifier.height(8.dp))

            BookItem(
                book = Book(
                    id = 3,
                    title = "Les Misérables avec un titre très long pour tester",
                    author = "Victor Hugo",
                    publicationYear = null,
                    description = null,
                    state = BookState.INCONNU,
                    isFavorite = false
                ),
                onItemClick = {},
                onFavoriteClick = {}
            )
        }
    }
}