package com.tecsup.sem10.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.* // [cite: 258]
import androidx.compose.runtime.Composable // [cite: 259]
import androidx.compose.runtime.collectAsState // [cite: 260]
import androidx.compose.runtime.getValue // [cite: 261]
import androidx.compose.ui.Alignment // [cite: 262]
import androidx.compose.ui.Modifier // [cite: 263]
import androidx.compose.ui.text.font.FontWeight // [cite: 264]
import androidx.compose.ui.unit.dp // [cite: 265]
import androidx.compose.ui.unit.sp // [cite: 266]
import androidx.lifecycle.viewmodel.compose.viewModel // [cite: 267]

import com.tecsup.sem10.data.model.User
import com.tecsup.sem10.viewmodel.UserUiState
import com.tecsup.sem10.viewmodel.UserViewModel

// Componente para la Tarjeta de Usuario [cite: 33]
@Composable
fun UserCard(user: User) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {
            Text(
                text = user.name, //
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(text = user.email) //
            Text(text = user.phone, color = MaterialTheme.colorScheme.secondary) //
        }
    }
}

// Componente para la lista de Usuarios [cite: 32]
@Composable
fun UserList(users: List<User>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp)
    ) {
        items(users) { user ->
            UserCard(user = user)
        }
    }
}

// Componente para el mensaje de Error [cite: 34]
@Composable
fun ErrorMessage(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Error: $message", color = MaterialTheme.colorScheme.error, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Reintentar")
        }
    }
}

// Componente para la barra de Búsqueda (Reto) [cite: 31]
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBarComponent(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit
) {
    SearchBar(
        query = query,
        onQueryChange = onQueryChange,
        onSearch = { onSearch() },
        active = false, // Mantener inactivo para solo mostrar el campo de texto
        onActiveChange = {},
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        placeholder = { Text("Buscar usuario por nombre o email...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
        trailingIcon = {
            if (query.isNotEmpty()) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Limpiar búsqueda",
                    modifier = Modifier.clickable() { onClear() }
                )
            }
        }
    ) {}
}


/**
 * Pantalla principal que muestra la lista de usuarios [cite: 271]
 * @param viewModel ViewModel que maneja el estado y lógica [cite: 272]
 */
@OptIn(ExperimentalMaterial3Api::class) // [cite: 273]
@Composable // [cite: 274]
fun UserListScreen(
    viewModel: UserViewModel = viewModel() // [cite: 277, 278]
) { // [cite: 275, 276]
    // Observar el estado del ViewModel [cite: 279]
    // collectAsState() convierte el StateFlow en State de Compose [cite: 280]
    val uiState by viewModel.uiState.collectAsState() // [cite: 281]
    val searchQuery by viewModel.searchQuery.collectAsState() // Estado de la query

    Scaffold( // [cite: 282]
        topBar = { // [cite: 283]
            TopAppBar( // [cite: 284]
                title = { Text("Lista de Usuarios - Tecsup") }, // [cite: 285]
                colors = TopAppBarDefaults.topAppBarColors( // [cite: 285]
                    containerColor = MaterialTheme.colorScheme.primaryContainer, // [cite: 286]
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer // [cite: 287]
                ) // [cite: 288]
            ) // [cite: 289]
        } // [cite: 290]
    ) { paddingValues -> // [cite: 291]
        Column( // Reemplazamos Box por Column para incluir la barra de búsqueda arriba
            modifier = Modifier
                .fillMaxSize() // [cite: 295]
                .padding(paddingValues) // [cite: 296]
        ) { // [cite: 292, 297]
            // Barra de Búsqueda (Reto)
            SearchBarComponent(
                query = searchQuery,
                onQueryChange = viewModel::updateSearchQuery,
                onSearch = {}, // La búsqueda es automática por el 'combine' en el ViewModel
                onClear = { viewModel.updateSearchQuery("") }
            )

            // Renderizar contenido según el estado actual [cite: 298]
            when (uiState) { // [cite: 299]
                is UserUiState.Loading -> { // [cite: 300]
                    // Estado: Cargando [cite: 301]
                    Box(modifier = Modifier.fillMaxSize()) {
                        CircularProgressIndicator( // [cite: 302]
                            modifier = Modifier.align(Alignment.Center) // [cite: 303, 306, 304]
                        )
                    }
                }
                is UserUiState.Success -> { // [cite: 307]
                    // Estado: Éxito mostrar listo [cite: 308]
                    val users = (uiState as UserUiState.Success).users // [cite: 309]

                    if (users.isEmpty() && searchQuery.isNotEmpty()) {
                        // Mensaje cuando no hay resultados de búsqueda [cite: 35]
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = "No se encontraron resultados para '$searchQuery'.")
                        }
                    } else if (users.isEmpty()) {
                        // Mensaje por si no se cargó nada y no es un error
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = "No hay usuarios disponibles.")
                        }
                    } else {
                        UserList(users = users) // [cite: 309, 310]
                    }
                }
                is UserUiState.Error -> { // [cite: 311]
                    // Estado: Error mostrar mensaje y botón reintentar [cite: 312]
                    val message = (uiState as UserUiState.Error).message // [cite: 313]
                    ErrorMessage( // [cite: 314]
                        message = message, // [cite: 316]
                        onRetry = { viewModel.loadUsers() } // [cite: 317]
                    ) // [cite: 319]
                }
            } // [cite: 320]
        } // [cite: 321, 322]
    } // [cite: 323]
}