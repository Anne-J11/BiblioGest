@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.bibliogest.ui.bookdetailscreen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bibliogest.database.Book
import com.example.bibliogest.database.fromBookState
import com.example.bibliogest.model.BookViewModel
import com.example.bibliogest.ui.components.LoadingView
import kotlinx.coroutines.launch

@Composable
fun BookDetailScreen(
    bookId: Int, viewModel: BookViewModel, onBackClick: () -> Unit, onEditClick: (Int) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()


    var book by remember { mutableStateOf<Book?>(null) }

    var showDeleteDialog by remember { mutableStateOf(false) }

    // Chargement des détails du livre
    LaunchedEffect(bookId) {
        book = viewModel.getBookById(bookId)
    }


    Scaffold(topBar = {
        TopAppBar(title = { Text("Détails du livre") }, colors = TopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            scrolledContainerColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
        ), navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Retour")
            }
        }, actions = {
            // Bouton d'édition
            IconButton(onClick = {
                book?.let { onEditClick(it.id) }
            }) {
                Icon(Icons.Filled.Edit, contentDescription = "Modifier")
            }

            // Bouton de suppression
            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(Icons.Filled.Delete, contentDescription = "Supprimer")
            }
        })
    }) { paddingValues ->
        // Dialogue de confirmation de suppression
        if (showDeleteDialog) {
            AlertDialog(onDismissRequest = { showDeleteDialog = false },
                title = { Text("Confirmation") },
                text = { Text("Voulez-vous vraiment supprimer ce livre ?") },
                confirmButton = {
                    Button(onClick = {
                        coroutineScope.launch {
                            book?.let { viewModel.deleteBook(it) }
                            onBackClick()
                        }
                        showDeleteDialog = false
                    }) {
                        Text("Supprimer")
                    }
                },
                dismissButton = {
                    Button(onClick = { showDeleteDialog = false }) {
                        Text("Annuler")
                    }
                })
        }
        book?.let { currentBook ->
            // Affichage des détails du livre
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                Text(
                    text = currentBook.title,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Auteur: ",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = currentBook.author,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Année de publication: ",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = currentBook.publicationYear?.toString() ?: "Non spécifié",
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "État: ",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = fromBookState(currentBook.state),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Description: ",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = currentBook.description ?: "Aucune description disponible",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } ?: LoadingView()
    }
}