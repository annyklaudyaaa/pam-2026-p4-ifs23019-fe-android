package org.delcom.pam_p4_ifs23019.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import org.delcom.pam_p4_ifs23019.R
import org.delcom.pam_p4_ifs23019.helper.ConstHelper
import org.delcom.pam_p4_ifs23019.helper.RouteHelper
import org.delcom.pam_p4_ifs23019.helper.ToolsHelper
import org.delcom.pam_p4_ifs23019.network.desserts.data.ResponseDessertData
import org.delcom.pam_p4_ifs23019.ui.components.BottomNavComponent
import org.delcom.pam_p4_ifs23019.ui.components.LoadingUI
import org.delcom.pam_p4_ifs23019.ui.components.TopAppBarComponent
import org.delcom.pam_p4_ifs23019.ui.viewmodels.DessertViewModel
import org.delcom.pam_p4_ifs23019.ui.viewmodels.DessertsUIState

@Composable
fun DessertsScreen(
    navController: NavHostController,
    dessertViewModel: DessertViewModel
) {
    val uiStateDessert by dessertViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf(TextFieldValue("")) }
    var desserts by remember { mutableStateOf<List<ResponseDessertData>>(emptyList()) }

    fun fetchDessertsData() {
        isLoading = true
        dessertViewModel.getAllDesserts(searchQuery.text)
    }

    LaunchedEffect(Unit) {
        fetchDessertsData()
    }

    LaunchedEffect(uiStateDessert.desserts) {
        if (uiStateDessert.desserts !is DessertsUIState.Loading) {
            isLoading = false
            desserts = if (uiStateDessert.desserts is DessertsUIState.Success) {
                (uiStateDessert.desserts as DessertsUIState.Success).data
            } else {
                emptyList()
            }
        }
    }

    if (isLoading) {
        LoadingUI()
        return
    }

    fun onOpen(dessertId: String) {
        RouteHelper.to(
            navController = navController,
            destination = ConstHelper.RouteNames.DessertsDetail.path.replace("{dessertId}", dessertId)
        )
    }

    Scaffold(
        topBar = {
            TopAppBarComponent(
                navController = navController,
                title = "Plade", // Nama baru aplikasi kamu
                showBackButton = false,
                withSearch = true,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onSearchAction = { fetchDessertsData() }
            )
        },
        bottomBar = { BottomNavComponent(navController = navController) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.DessertsAdd.path) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Plade")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            DessertsUI(desserts = desserts, onOpen = ::onOpen)
        }
    }
}

@Composable
fun DessertsUI(
    desserts: List<ResponseDessertData>,
    onOpen: (String) -> Unit
) {
    if (desserts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Belum ada menu Plade.", style = MaterialTheme.typography.bodyLarge)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
        ) {
            items(desserts) { dessert ->
                DessertItemUI(dessert, onOpen)
            }
        }
    }
}

@Composable
fun DessertItemUI(
    dessert: ResponseDessertData,
    onOpen: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onOpen(dessert.id) },
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // PERBAIKAN: Gunakan ImageRequest + CachePolicy.DISABLED agar foto langsung refresh
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("${ToolsHelper.getDessertImageUrl(dessert.id)}?t=${System.currentTimeMillis()}")
                    .crossfade(true)
                    .memoryCachePolicy(CachePolicy.DISABLED)
                    .diskCachePolicy(CachePolicy.DISABLED)
                    .build(),
                contentDescription = dessert.nama,
                placeholder = painterResource(R.drawable.img_placeholder),
                error = painterResource(R.drawable.img_placeholder),
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dessert.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Kategori: ${dessert.kategori}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )

                Text(
                    text = "Bahan: ${dessert.bahanUtama}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.tertiary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = dessert.deskripsi,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}