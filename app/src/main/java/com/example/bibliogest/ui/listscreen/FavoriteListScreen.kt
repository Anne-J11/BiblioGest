package com.example.bibliogest.ui.favoritelistscreen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
 * Écran affichant la liste des livres favoris
 *
 * @param viewModel ViewModel contenant les données des livres
 * @param onBookClick Callback appelé lors du clic sur un livre
 * @param onBackClick Callback pour revenir à l'écran précédent
 * @param onAddClick Callback pour naviguer vers l'écran d'ajout/liste complète
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteListScreen(
    viewModel: BookViewModel,
    onBookClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    onAddClick: () -> Unit  // Navigue vers BookListScreen pour ajouter des favoris
) {
    // Récupération de la liste des livres favoris
    val favoriteBooks by viewModel.favoriteBooks.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mes Favoris") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        if (favoriteBooks.isEmpty()) {
            // Affichage de l'EmptyView si aucun favori
            EmptyView(
                text = "Aucun livre favori. Ajoutez des livres à vos favoris depuis la bibliothèque !",
                paddingValues = paddingValues,
                onAddClick = onAddClick  // Redirige vers BookListScreen
            )
        } else {
            // Affichage de la liste des livres favoris
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(favoriteBooks) { book ->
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