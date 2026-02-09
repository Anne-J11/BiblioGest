package com.example.bibliogest.ui.addbookscreen


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bibliogest.database.Book
import com.example.bibliogest.database.BookState
import com.example.bibliogest.model.BookViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.bibliogest.ui.components.BasicInputField
import com.example.bibliogest.ui.components.LoadingView
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBookScreen(
    bookId: Int = 0,
    viewModel: BookViewModel,
    onBackClick: () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()

    // États pour les champs du formulaire - avec des valeurs par défaut plus appropriées
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var publicationYear by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var state by remember { mutableStateOf(BookState.INCONNU) }

    var yearValue: Int? = null

    var isEditMode by remember { mutableStateOf(false) }
    var book by remember { mutableStateOf<Book?>(null) }

    // États pour la validation des champs
    var titleError by remember { mutableStateOf(false) }
    var authorError by remember { mutableStateOf(false) }
    var yearError by remember { mutableStateOf(false) }


    val snackbar = remember { SnackbarHostState() }

    // Charger le livre si on est en mode édition
    LaunchedEffect(bookId) {
        if (bookId != null && bookId > 0) {
            isEditMode = true
            book = viewModel.getBookById(bookId)
            book?.let { loadedBook ->
                title = loadedBook.title
                author = loadedBook.author
                publicationYear = loadedBook.publicationYear?.toString() ?: ""
                description = loadedBook.description ?: ""
                state = loadedBook.state
            }

        }
    }



    // Fonction pour valider
    fun validForm(): Boolean {
        // Réinitialiser les erreurs
        titleError = false
        authorError = false
        yearError = false

        // Valider les champs obligatoires
        if (title.isBlank()) {
            titleError = true
        }

        if (author.isBlank()) {
            authorError = true
        }
        // Gérer l'année correctement
        yearValue = if (publicationYear.isBlank()) {
            null
        } else {
            try {
                val year = publicationYear.toInt()
                if (year <= 0 || year > 2100) {
                    yearError = true
                    null
                } else {
                    year
                }
            } catch (e: NumberFormatException) {
                yearError = true
                null
            }
        }

        if (!titleError && !authorError && !yearError) {
            return true;
        }

        return false

    }

    // Fonction sauvegarder le livre
    fun saveBook() {
        if (!validForm()) {
            return
        }

        // Si tous les champs sont valides
        val book = Book(
            id = if (isEditMode) bookId else 0,
            title = title,
            author = author,
            publicationYear = yearValue,
            description = if (description.isBlank()) null else description,
            state = state
        )

        coroutineScope.launch {
            if (isEditMode) {
                println("DEBUG: Mise à jour du livre ID: $bookId")
                try {
                    viewModel.updateBook(book)
                    snackbar.showSnackbar(message = "Mise à jour du livre: ${title}")
                } catch (e: Exception) {
                    snackbar.showSnackbar(message = "Erreur de mise à jour du livre: ${title}")
                }

            } else {
                try {
                    snackbar.showSnackbar(message = "Ajout d'un nouveau livre: ${title}")
                    viewModel.addBook(book)
                } catch (e: Exception) {
                    snackbar.showSnackbar(message = "Erreur d'Ajout d'un nouveau livre: ${title}")
                }

            }
            title = ""
            author = ""
            publicationYear = ""
            description = ""
            state = BookState.INCONNU

            onBackClick()
        }

    }

    Scaffold(topBar = {
        TopAppBar(title = { Text(if (isEditMode) "Modifier un livre" else "Ajouter un livre") },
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
            })
    }, snackbarHost = { SnackbarHost(snackbar) }

    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isEditMode) {
                book?.let { loadedBook ->
                    // Afficher le formulaire avec les données chargées
                    BookForm(title = title,
                        onTitleChange = { title = it },
                        author = author,
                        onAuthorChange = { author = it },
                        publicationYear = publicationYear,
                        onPublicationYearChange = { publicationYear = it },
                        description = description,
                        onDescriptionChange = { description = it },
                        state = state,
                        onStateChange = { state = it },
                        titleError = titleError,
                        authorError = authorError,
                        yearError = yearError,
                        onSaveClick = { saveBook() },
                        onCancelClick = onBackClick
                    )
                } ?:

                // Afficher une progress bar si book est null
                Box(
                    modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                ) {
                    LoadingView()

                }

            } else {
                // Mode ajout - toujours afficher le formulaire vide
                BookForm(title = title,
                    onTitleChange = { title = it },
                    author = author,
                    onAuthorChange = { author = it },
                    publicationYear = publicationYear,
                    onPublicationYearChange = { publicationYear = it },
                    description = description,
                    onDescriptionChange = { description = it },
                    state = state,
                    onStateChange = { state = it },
                    titleError = titleError,
                    authorError = authorError,
                    yearError = yearError,
                    onSaveClick = { saveBook() },
                    onCancelClick = onBackClick
                )
            }
        }
    }
}


@Composable
fun BookForm(
    title: String,
    onTitleChange: (String) -> Unit,
    author: String,
    onAuthorChange: (String) -> Unit,
    publicationYear: String,
    onPublicationYearChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    state: BookState,
    onStateChange: (BookState) -> Unit,
    titleError: Boolean,
    authorError: Boolean,
    yearError: Boolean,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Champ du titre
        BasicInputField(
            value = title,
            onValueChange = onTitleChange,
            label = "Titre (obligatoire)",
            isError = titleError,
            labelError = "Le titre est obligatoire"
        )
        // Champ de l'auteur
        BasicInputField(
            value = author,
            onValueChange = onAuthorChange,
            label = "Auteur (obligatoire)",
            isError = authorError,
            labelError = "L'auteur est obligatoire"
        )

        // Champ de l'année de publication
        BasicInputField(
            value = publicationYear,
            onValueChange = onPublicationYearChange,
            label = "Année de publication (optionnel)",
            isError = yearError,
            labelError = "L'année doit être un nombre valide"
        )

        // Champ de la description
        TextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = { Text(text = "Description (optionnel)") },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            maxLines = Int.MAX_VALUE,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Text
            ),
            singleLine = false,
        )
        // Sélection de l'état du livre
        Text("État du livre (optionnel):", fontSize = 20.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .clickable { onStateChange(BookState.NEUF) }
                    .padding(end = 20.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = state == BookState.NEUF,
                        onClick = { onStateChange(BookState.NEUF) })
                    Text("Neuf", modifier = Modifier.padding(start = 8.dp), fontSize = 15.sp)
                }
            }
            Column(
                modifier = Modifier
                    .clickable { onStateChange(BookState.ANCIEN) }
                    .padding(end = 20.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = state == BookState.ANCIEN,
                        onClick = { onStateChange(BookState.ANCIEN) })
                    Text("Ancien", modifier = Modifier.padding(start = 8.dp), fontSize = 15.sp)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Boutons d'action
        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onCancelClick, modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text(text = "Annuler")
            }

            Button(
                onClick = onSaveClick, modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            ) {
                Text(text = "Sauvegarder")
            }
        }
    }
}


