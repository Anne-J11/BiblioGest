package com.example.bibliogest.ui.addscreen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibliogest.database.Author
import com.example.bibliogest.model.AuthorViewModel
import com.example.bibliogest.ui.components.BasicInputField
import com.example.bibliogest.ui.theme.BiblioGestTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAuthorScreen(
    viewModel: AuthorViewModel,
    onBackClick: () -> Unit,
    bookId: Int
) {
    val coroutineScope = rememberCoroutineScope()

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf(initialAuthorName) }

    var firstNameError by remember { mutableStateOf(false) }
    var lastNameError by remember { mutableState of(false) }

    val snackbar = remember { SnackbarHostState() }

    fun validForm(): Boolean {
        firstNameError = firstName.isBlank()
        lastNameError = lastName.isBlank()
        return !firstNameError && !lastNameError
    }

    fun saveAuthor() {
        if (!validForm()) {
            return
        }

        val newAuthor = Author(
            firstName = firstName,
            lastName = lastName
        )

        viewModel.addAuthor(newAuthor)
        onBackClick()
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
        AuthorForm(
            modifier = Modifier.padding(paddingValues),
            firstName = firstName,
            onFirstNameChange = { firstName = it },
            lastName = lastName,
            onLastNameChange = { lastName = it },
            firstNameError = firstNameError,
            lastNameError = lastNameError,
            onSaveClick = { saveAuthor() },
            onCancelClick = onBackClick
        )
    }
}

@Composable
fun AuthorForm(
    modifier: Modifier = Modifier,
    firstName: String,
    onFirstNameChange: (String) -> Unit,
    lastName: String,
    onLastNameChange: (String) -> Unit,
    firstNameError: Boolean,
    lastNameError: Boolean,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Informations de l'auteur",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        BasicInputField(
            value = firstName,
            onValueChange = onFirstNameChange,
            label = "Prénom (obligatoire)",
            isError = firstNameError,
            labelError = "Le prénom est obligatoire"
        )

        BasicInputField(
            value = lastName,
            onValueChange = onLastNameChange,
            label = "Nom (obligatoire)",
            isError = lastNameError,
            labelError = "Le nom est obligatoire"
        )

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onCancelClick,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text("Annuler")
            }

            Button(
                onClick = onSaveClick,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            ) {
                Text("Sauvegarder")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AuthorFormPreview() {
    BiblioGestTheme {
        AuthorForm(
            firstName = "Victor",
            onFirstNameChange = {},
            lastName = "Hugo",
            onLastNameChange = {},
            firstNameError = false,
            lastNameError = false,
            onSaveClick = {},
            onCancelClick = {}
        )
    }
}
