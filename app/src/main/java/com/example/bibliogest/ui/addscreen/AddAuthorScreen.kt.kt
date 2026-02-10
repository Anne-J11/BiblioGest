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
import com.example.bibliogest.ui.components.BasicInputField
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAuthorScreen(
    bookId: Int,
    initialAuthorName: String = "",  // Nom pré-rempli depuis AddBookScreen
    viewModel: AuthorViewModel,
    onBackClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    // États pour les champs du formulaire
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf(initialAuthorName) }  // Pré-rempli

    // États pour la validation
    var firstNameError by remember { mutableStateOf(false) }
    var lastNameError by remember { mutableStateOf(false) }

    val snackbar = remember { SnackbarHostState() }

    // Fonction pour valider le formulaire
    fun validForm(): Boolean {
        firstNameError = firstName.isBlank()
        lastNameError = lastName.isBlank()
        return !firstNameError && !lastNameError
    }

    // Fonction pour sauvegarder l'auteur
    fun saveAuthor() {
        if (!validForm()) {
            return
        }

        val newAuthor = Author(
            firstName = firstName,
            lastName = lastName
        )

        viewModel.addAuthor(newAuthor) {
            coroutineScope.launch {
                snackbar.showSnackbar("Auteur ajouté: $firstName $lastName")
            }
            onBackClick()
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

            // Champ Nom (pré-rempli)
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