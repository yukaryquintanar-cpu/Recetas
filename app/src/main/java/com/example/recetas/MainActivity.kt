package com.example.recetas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// 1. Modelo de Datos
data class Recipe(val id: Int, val name: String, val description: String, val ingredients: String)

// 2. ViewModel con StateFlow (Gestiona la receta seleccionada)
class RecipeViewModel : ViewModel() {
    private val _selectedRecipe = MutableStateFlow<Recipe?>(null)
    val selectedRecipe: StateFlow<Recipe?> = _selectedRecipe.asStateFlow()

    val recipes = listOf(
        Recipe(1, "Tacos al Pastor", "Clásicos tacos de cerdo adobado.", "Carne de cerdo, adobo, piña, cilantro, cebolla."),
        Recipe(2, "Enchiladas Suizas", "Tortillas con pollo y salsa verde cremosa.", "Pollo, tortillas, salsa verde, queso manchego, crema."),
        Recipe(3, "Chilaquiles Rojos", "Totopos bañados en salsa roja picante.", "Totopos, salsa roja, epazote, queso fresco, crema.")
    )

    fun selectRecipe(recipe: Recipe) {
        _selectedRecipe.value = recipe
    }
}

// 3. Actividad Principal
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    RecipeApp() // Iniciamos la App
                }
            }
        }
    }
}

// 4. NavHost y Configuración de Rutas (Navegación)
@Composable
fun RecipeApp() {
    val navController = rememberNavController()
    val viewModel: RecipeViewModel = viewModel()

    NavHost(navController = navController, startDestination = "Home") {
        // Ruta 1: Lista
        composable("Home") {
            RecipeListScreen(viewModel = viewModel, onRecipeClick = { recipe ->
                viewModel.selectRecipe(recipe)
                navController.navigate("Detail/${recipe.id}") // Pasamos el ID por la ruta
            })
        }

        // Ruta 2: Detalle
        composable(
            route = "Detail/{recipeId}",
            arguments = listOf(navArgument("recipeId") { type = NavType.IntType })
        ) {
            RecipeDetailScreen(viewModel = viewModel, onBack = {
                navController.popBackStack()
            })
        }
    }
}

// 5. Pantalla: Lista de Recetas ("Home")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeListScreen(viewModel: RecipeViewModel, onRecipeClick: (Recipe) -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Mis Recetas") }) }
    ) { padding ->
        LazyColumn(contentPadding = padding) {
            items(viewModel.recipes) { recipe ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clickable { onRecipeClick(recipe) },
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = recipe.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(text = recipe.description, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

// 6. Pantalla: Detalle de Receta ("Detail")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(viewModel: RecipeViewModel, onBack: () -> Unit) {
    val recipe by viewModel.selectedRecipe.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recipe?.name ?: "Detalle") },
                navigationIcon = {
                    Button(onClick = onBack, modifier = Modifier.padding(start = 8.dp)) {
                        Text("<")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            if (recipe != null) {
                Text(text = "Ingredientes:", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = recipe!!.ingredients)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Instrucciones:", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "1. Prepara los ingredientes.\n2. Sigue las instrucciones de la abuela.\n3. ¡Disfruta!")
            } else {
                Text("Error al cargar la receta.")
            }
        }
    }
}
