package com.example.boovie.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.boovie.domain.model.Audiobook
import com.example.boovie.presentation.navigation.BottomNavBar
import com.example.boovie.presentation.navigation.Screen
import com.example.boovie.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    navController: NavController,
    viewModel: SearchViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    val currentQuery = uiState.query

    Scaffold(
        bottomBar = { BottomNavBar(navController = navController) },
        containerColor = Stone900
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            OutlinedTextField(
                value = currentQuery,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Title or Author...", color = Stone400) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Stone400) },
                trailingIcon = {
                    if (currentQuery.isNotEmpty()) {
                        IconButton(onClick = viewModel::clearQuery) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Stone400)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold400,
                    unfocusedBorderColor = Stone700,
                    focusedTextColor = Stone50,
                    unfocusedTextColor = Stone100,
                    cursorColor = Gold400,
                    focusedContainerColor = Stone800,
                    unfocusedContainerColor = Stone800
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            if (uiState.hasSearched && uiState.results.isEmpty()) {
                EmptySearchState(query = currentQuery)
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(uiState.results) { book ->
                        SearchResultCard(
                            book = book,
                            onClick = {
                                navController.navigate(Screen.Player.createRoute(book.id))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultCard(book: Audiobook, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Мини-обложка
        AsyncImage(
            model = book.coverPath,
            contentDescription = "Cover",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Stone800)
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Текст
        Column {
            Text(
                text = book.title,
                color = Stone50,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = book.author,
                color = Stone400,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EmptySearchState(query: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = Stone600,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No results found for:",
                color = Stone400,
                fontSize = 16.sp
            )
            Text(
                text = "«$query»",
                color = Stone100,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
    }
}