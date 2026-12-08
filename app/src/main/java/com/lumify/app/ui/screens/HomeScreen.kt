package com.lumify.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavController

@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Halo! Saya Lumi ✨",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "Asisten pribadi kamu untuk catatan, alarm, dan obrolan seru.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Button(
            onClick = { navController.navigate("notes") },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Catatan")
        }

        Button(
            onClick = { navController.navigate("alarms") },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Alarm & Reminder")
        }

        Button(
            onClick = { navController.navigate("chat") },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Chat dengan Lumi")
        }

        Button(
            onClick = { navController.navigate("tetris") },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Mainkan Tetris")
        }
    }
}
