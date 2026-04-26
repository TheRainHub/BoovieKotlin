package com.example.boovie.presentation.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.boovie.presentation.navigation.BottomNavBar
import com.example.boovie.presentation.theme.*


@Composable
fun NotesScreen(
    onNavigateToEdit: (Long) -> Unit,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Stone900)
    ) {
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text("📝 Notes — will be aded soon ",
                color = Stone100)
        }
        BottomNavBar(navController = navController)
    }
}
