package com.example.bibliogest.ui.addscreen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bibliogest.database.Author
import com.example.bibliogest.model.AuthorViewModel
import com.example.bibliogest.model.BookViewModel
import com.example.bibliogest.ui.components.BasicInputField
import kotlinx.coroutines.launch

/**
 * Écran pour ajouter ou modifier un auteur
 * Met à jour automatiquement le champ "author" et "authorId" du livre associé
 *
 * @param bookId ID du livre auquel on ajoute/modifie l'auteur
 * @param initialAuthorName Nom pré-rempli (depuis le champ author du livre)
 * @param authorViewModel ViewModel pour gérer les auteurs
 * @param bookViewModel ViewModel pour mettre à jour le livre
 * @param onBackClick Callback pour retourner à l'écran précédent
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAuthorScreen(
    bookId: Int,
    initialAuthorName: String = "",
    authorViewModel: AuthorViewModel,
    bookViewModel: BookViewModel,
    onBackClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    // États pour les champs du formulaire
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf(initialAuthorName) }

    // États pour la validation
    var firstNameError by remember { mutableStateOf(false) }
    var lastNameError by remember { mutableStateOf(false) }

    val snackbar = remember { SnackbarHostState() }

    /**
     * Valide le formulaire
     * @return true si le formulaire est valide, false sinon
     */
    fun validForm(): Boolean {
        firstNameError = firstName.isBlank()
        lastNameError = lastName.isBlank()
        return !firstNameError && !lastNameError
    }

    /**
     * Sauvegarde l'auteur et met à jour le livre associé
     */
    fun saveAuthor() {
        if (!validForm()) {
            return
        }

        coroutineScope.launch {
            try {
                // 1. Créer le nouvel auteur
                val newAuthor = Author(
                    firstName = firstName,
                    lastName = lastName
                )

                // 2. Insérer l'auteur et récupérer son ID
                val newAuthorId = authorViewModel.addAuthor(newAuthor)

                // 3. Récupérer le livre
                val book = bookViewModel.getBookById(bookId)

                if (book != null) {
                    // 4. Mettre à jour le livre avec le nom complet et l'ID de l'auteur
                    val fullName = "$firstName $lastName"
                    val updatedBook = book.copy(
                        author = fullName,      // Mise à jour du nom complet
                        authorId = newAuthorId  // Mise à jour de la clé étrangère
                    )

                    // 5. Sauvegarder le livre mis à jour
                    bookViewModel.updateBook(updatedBook)

                    snackbar.showSnackbar("Auteur ajouté: $fullName")
                } else {
                    snackbar.showSnackbar("Erreur: Livre non trouvé")
                }

                onBackClick()
            } catch (e: Exception) {
                snackbar.showSnackbar("Erreur: ${e.message}")
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajouter un auteur") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // En-tête avec icône
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "✍️",
                    style = MaterialTheme.typography.displayLarge
                )
            }

            Text(
                text = "Informations de l'auteur",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Champ Prénom
            BasicInputField(
                value = firstName,
                onValueChange = { firstName = it },
                label = "Prénom (obligatoire)",
                isError = firstNameError,
                labelError = "Le prénom est obligatoire"
            )

            // Champ Nom (pré-rempli avec le champ author du livre)
            BasicInputField(
                value = lastName,
                onValueChange = { lastName = it },
                label = "Nom (obligatoire)",
                isError = lastNameError,
                labelError = "Le nom est obligatoire"
            )

            Spacer(modifier = Modifier.weight(1f))

            // Boutons d'action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text("Annuler")
                }

                Button(
                    onClick = { saveAuthor() },
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                ) {
                    Text("Sauvegarder")
                }
            }
        }
    }
}