@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.bibliogest.ui.bookdetailscreen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bibliogest.database.Author
import com.example.bibliogest.database.Book
import com.example.bibliogest.database.BookState
import com.example.bibliogest.database.fromBookState
import com.example.bibliogest.database.getFullName
import com.example.bibliogest.model.AuthorViewModel
import com.example.bibliogest.model.BookViewModel
import com.example.bibliogest.ui.components.LoadingView
import com.example.bibliogest.ui.theme.BiblioGestTheme
import kotlinx.coroutines.launch

@Composable
fun BookDetailScreen(
    bookId: Int,
    viewModel: BookViewModel,
    onBackClick: () -> Unit,
    onEditClick: (Int) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var book by remember { mutableStateOf<Book?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Chargement des détails du livre
    LaunchedEffect(bookId) {
        book = viewModel.getBookById(bookId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détails du livre") },
                colors = TopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    scrolledContainerColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    // Bouton favoris dans la TopBar
                    book?.let { currentBook ->
                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    viewModel.toggleFavorite(currentBook)
                                    // Recharger le livre pour voir le changement
                                    book = viewModel.getBookById(bookId)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (currentBook.isFavorite)
                                    Icons.Filled.Favorite
                                else
                                    Icons.Filled.FavoriteBorder,
                                contentDescription = if (currentBook.isFavorite)
                                    "Retirer des favoris"
                                else
                                    "Ajouter aux favoris",
                                tint = if (currentBook.isFavorite)
                                    Color(0xFFE91E63)
                                else
                                    MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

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
                }
            )
        }
    ) { paddingValues ->
        // Dialogue de confirmation de suppression
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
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
                }
            )
        }

        book?.let { currentBook ->
            // Affichage des détails du livre avec design amélioré
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Carte principale avec le titre et badge favori
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        // Titre avec icône de livre
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "📚 ",
                                fontSize = 32.sp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentBook.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )

                                // Badge favori si le livre est favori
                                if (currentBook.isFavorite) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color(0xFFE91E63).copy(alpha = 0.2f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = 6.dp
                                            ),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "❤️ Favori",
                                                color = Color(0xFFE91E63),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section Auteur avec bouton d'ajout
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "✍️ ", fontSize = 20.sp)
                                Text(
                                    text = "Auteur(s)",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            // Bouton pour ajouter un auteur
                            IconButton(
                                onClick = {
                                    onAddAuthorClick(bookId, currentBook.author)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "Ajouter un auteur",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Affichage de l'auteur du champ "author" de Book
                        Text(
                            text = currentBook.author,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Section Année de publication
                InfoCard(
                    icon = "📅",
                    label = "Année de publication",
                    value = currentBook.publicationYear?.toString() ?: "Non spécifiée"
                )

                // Section État avec icône dynamique
                InfoCard(
                    icon = when (currentBook.state) {
                        BookState.NEUF -> "✨"
                        BookState.ANCIEN -> "📖"
                        BookState.INCONNU -> "❓"
                    },
                    label = "État",
                    value = fromBookState(currentBook.state),
                    badgeColor = when (currentBook.state) {
                        BookState.NEUF -> Color(0xFF4CAF50)
                        BookState.ANCIEN -> Color(0xFFFF9800)
                        BookState.INCONNU -> Color.Gray
                    }
                )

                // Section Description
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Text(text = "📝 ", fontSize = 20.sp)
                            Text(
                                text = "Description",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = currentBook.description
                                ?: "Aucune description disponible",
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (currentBook.description == null)
                                MaterialTheme.colorScheme.onSurfaceVariant
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        } ?: LoadingView()
    }
}

@Composable
fun InfoCard(
    icon: String,
    label: String,
    value: String,
    badgeColor: Color? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icône
            Text(
                text = icon,
                fontSize = 24.sp,
                modifier = Modifier.padding(end = 12.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(4.dp))

                if (badgeColor != null) {
                    // Afficher comme badge coloré
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeColor.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeColor,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            )
                        )
                    }
                } else {
                    // Afficher comme texte normal
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BookDetailScreenContentPreview() {
    BiblioGestTheme {
        // Simuler l'affichage d'un livre
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "📚 ", fontSize = 32.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Le Petit Prince",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFE91E63).copy(alpha = 0.2f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 6.dp
                                    )
                                ) {
                                    Text(
                                        text = "❤️ Favori",
                                        color = Color(0xFFE91E63),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            InfoCard(icon = "✍️", label = "Auteur", value = "Antoine de Saint-Exupéry")
            InfoCard(icon = "📅", label = "Année de publication", value = "1943")
            InfoCard(
                icon = "✨",
                label = "État",
                value = "Neuf",
                badgeColor = Color(0xFF4CAF50)
            )
        }
    }
}