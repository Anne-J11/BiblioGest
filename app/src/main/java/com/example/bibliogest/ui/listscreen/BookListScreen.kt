package com.example.bibliogest.ui.booklistscreen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bibliogest.model.BookViewModel
import com.example.bibliogest.ui.components.BookItem
import com.example.bibliogest.ui.components.EmptyView

/**
 * Écran principal affichant la liste de tous les livres
 *
 * @param viewModel ViewModel contenant les données des livres
 * @param onBookClick Callback appelé lors du clic sur un livre
 * @param onAddClick Callback pour ajouter un nouveau livre
 * @param onFavoritesClick Callback pour afficher les favoris
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookListScreen(
    viewModel: BookViewModel,
    onBookClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onFavoritesClick: () -> Unit
) {
    val books by viewModel.books.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ma Bibliothèque") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    // Bouton pour accéder aux favoris
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Favoris"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Ajouter un livre")
            }
        }
    ) { paddingValues ->
        if (books.isEmpty()) {
            EmptyView(
                text = "Aucun livre dans la bibliothèque.",
                paddingValues = paddingValues,
                onAddClick = onAddClick
            )
        } else {
            // Affichage de la liste des livres
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(books) { book ->
                    BookItem(
                        book = book,
                        onItemClick = { onBookClick(book.id) },
                        onFavoriteClick = { viewModel.toggleFavorite(book) }
                    )
                }
            }
        }
    }
}