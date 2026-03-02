package org.delcom.pam_p4_ifs23019.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.delcom.pam_p4_ifs23019.ui.components.BottomNavComponent
import org.delcom.pam_p4_ifs23019.ui.components.TopAppBarComponent
import org.delcom.pam_p4_ifs23019.ui.theme.DelcomTheme

@Composable
fun HomeScreen(
    navController: NavHostController,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar
        TopAppBarComponent(navController = navController, title = "Home", false)

        // Content dengan Scroll agar jika data banyak tidak terpotong
        Box(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            HomeUI()
        }

        // Bottom Nav
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun HomeUI() {
    Column(
        modifier = Modifier.padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // --- BAGIAN 1: DELCOM PLANTS ---
        Column {
            SectionHeader(title = "🌳 Delcom Plants 🌳")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                EmojiCard(text = "🌱")
                EmojiCard(text = "🌿")
                EmojiCard(text = "☘️")
                EmojiCard(text = "🥬")
            }
        }

        // --- BAGIAN 2: DELCOM DESSERTS ---
        Column {
            SectionHeader(title = "🍰 Delcom Desserts 🍰")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                EmojiCard(text = "🧁")
                EmojiCard(text = "🍦")
                EmojiCard(text = "🍩")
                EmojiCard(text = "🍮")
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Text(
            style = MaterialTheme.typography.headlineMedium,
            text = title,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

@Composable
fun EmojiCard(text: String) {
    Card(
        modifier = Modifier.padding(4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Text(
            style = MaterialTheme.typography.headlineLarge,
            text = text,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Preview(showBackground = true, name = "Light Mode")
@Composable
fun PreviewHomeUI() {
    DelcomTheme {
        Surface {
            HomeUI()
        }
    }
}