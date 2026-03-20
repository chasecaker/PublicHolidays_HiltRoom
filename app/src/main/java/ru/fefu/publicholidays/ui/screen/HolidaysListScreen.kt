package ru.fefu.publicholidays.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.fefu.publicholidays.ui.state.HolidaysUiState
import ru.fefu.publicholidays.ui.viewmodel.HolidaysViewModel
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.OutlinedTextField


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolidaysListScreen(
    viewModel: HolidaysViewModel,
    onItemClick: (String) -> Unit,
    onOpenFavourites: () -> Unit
) {
    val state = viewModel.uiState
    var query by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadHolidays()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Государственные праздники 2026") },
                actions = {
                    IconButton(onClick = onOpenFavourites) {
                        Icon(Icons.Filled.Star, contentDescription = "Любимые праздники", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    titleContentColor = MaterialTheme.colorScheme.onSecondary
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            when (state) {
                is HolidaysUiState.Loading -> {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }

                is HolidaysUiState.Error -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Ошибка: ${state.message}")
                        Button(onClick = { viewModel.loadHolidays() }) {
                            Text("Перезагрузить")
                        }
                    }
                }

                is HolidaysUiState.Empty -> {
                    Text("Праздники не найдены")
                }

                is HolidaysUiState.Success -> {
                    val filtered = remember(state.data, query) {
                        val q = query.trim().lowercase()
                        if (q.isEmpty()) state.data
                        else state.data.filter { h ->
                            h.name.lowercase().contains(q) ||
                                    h.localName.lowercase().contains(q) ||
                                    h.date.lowercase().contains(q)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Поиск") }
                        )

                        Spacer(Modifier.height(12.dp))

                        if (filtered.isEmpty()) {
                            Text("Ничего не найдено :(")
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 16.dp)
                            ) {
                                items(filtered) { holiday ->
                                    val isFav = state.favourites.contains(holiday.date)

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 8.dp),
                                        onClick = { onItemClick(holiday.date) }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    holiday.name,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    holiday.localName,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(
                                                        alpha = 0.6f
                                                    )
                                                )
                                                Text(
                                                    holiday.date,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }

                                            IconButton(onClick = { viewModel.toggleFavourite(holiday.date) }) {
                                                Icon(
                                                    imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                                    contentDescription = "Любимые праздники",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
