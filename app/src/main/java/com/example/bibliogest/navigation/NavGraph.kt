package com.example.bibliogest.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bibliogest.model.AuthorViewModel
import com.example.bibliogest.model.BookViewModel
import com.example.bibliogest.ui.addscreen.AddEditAuthorScreen
import com.example.bibliogest.ui.addscreen.AddEditBookScreen
import com.example.bibliogest.ui.bookdetailscreen.BookDetailScreen
import com.example.bibliogest.ui.booklistscreen.BookListScreen

// Routes de navigation
const val BOOKS_ROUTE = "books"
const val BOOK_DETAIL_ROUTE = "book_detail"
const val ADD_BOOK_ROUTE = "add_book"
const val EDIT_BOOK_ROUTE = "edit_book"
const val ADD_AUTHOR_ROUTE = "add_author"

@Composable
fun NavGraph(navController: NavHostController = rememberNavController()) {
    val bookViewModel: BookViewModel = viewModel()
    val authorViewModel: AuthorViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = BOOKS_ROUTE
    ) {
        // Écran liste des livres
        composable(route = BOOKS_ROUTE) {
            BookListScreen(
                viewModel = bookViewModel,
                onBookClick = { bookId ->
                    navController.navigate("$BOOK_DETAIL_ROUTE/$bookId")
                },
                onAddClick = {
                    navController.navigate(ADD_BOOK_ROUTE)
                }
            )
        }

        // Route: Ajout d'un livre
        composable(route = ADD_BOOK_ROUTE) {
            AddEditBookScreen(
                onBackClick = { navController.popBackStack() },
                viewModel = bookViewModel,
            )
        }

        // Route: Modification d'un livre
        composable(
            route = "$EDIT_BOOK_ROUTE/{bookId}",
            arguments = listOf(
                navArgument("bookId") { type = NavType.IntType }
            )
        ) {
            AddEditBookScreen(
                bookId = it.arguments?.getInt("bookId") ?: 0,
                onBackClick = { navController.popBackStack() },
                viewModel = bookViewModel,
            )
        }

        // Écran détail d'un livre
        composable(
            route = "$BOOK_DETAIL_ROUTE/{bookId}",
            arguments = listOf(
                navArgument("bookId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getInt("bookId") ?: 0

            BookDetailScreen(
                bookId = bookId,
                bookViewModel = bookViewModel,
                onBackClick = { navController.popBackStack() },
                onEditClick = { bookId ->
                    navController.navigate("$EDIT_BOOK_ROUTE/$bookId")
                },
                onAddAuthorClick = { bookId, authorName ->
                    navController.navigate("$ADD_AUTHOR_ROUTE/$bookId?authorName=$authorName")
                }
            )
        }

        // Route: Ajouter un auteur
        composable(
            route = "$ADD_AUTHOR_ROUTE/{bookId}?authorName={authorName}",
            arguments = listOf(
                navArgument("bookId") { type = NavType.IntType },
                navArgument("authorName") { 
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getInt("bookId") ?: 0
            val authorName = backStackEntry.arguments?.getString("authorName") ?: ""

            AddEditAuthorScreen(
                bookId = bookId,
                initialAuthorName = authorName,
                authorViewModel = authorViewModel,
                bookViewModel = bookViewModel, // <-- Ajout du BookViewModel
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
