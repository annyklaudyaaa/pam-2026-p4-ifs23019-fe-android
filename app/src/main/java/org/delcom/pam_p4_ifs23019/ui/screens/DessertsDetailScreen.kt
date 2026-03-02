package org.delcom.pam_p4_ifs23019.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p4_ifs23019.R
import org.delcom.pam_p4_ifs23019.helper.ConstHelper
import org.delcom.pam_p4_ifs23019.helper.RouteHelper
import org.delcom.pam_p4_ifs23019.helper.SuspendHelper
import org.delcom.pam_p4_ifs23019.helper.SuspendHelper.SnackBarType
import org.delcom.pam_p4_ifs23019.helper.ToolsHelper
import org.delcom.pam_p4_ifs23019.network.desserts.data.ResponseDessertData
import org.delcom.pam_p4_ifs23019.ui.components.BottomDialog
import org.delcom.pam_p4_ifs23019.ui.components.BottomDialogType
import org.delcom.pam_p4_ifs23019.ui.components.BottomNavComponent
import org.delcom.pam_p4_ifs23019.ui.components.LoadingUI
import org.delcom.pam_p4_ifs23019.ui.components.TopAppBarComponent
import org.delcom.pam_p4_ifs23019.ui.components.TopAppBarMenuItem
import org.delcom.pam_p4_ifs23019.ui.viewmodels.DessertActionUIState
import org.delcom.pam_p4_ifs23019.ui.viewmodels.DessertUIState
import org.delcom.pam_p4_ifs23019.ui.viewmodels.DessertViewModel

@Composable
fun DessertsDetailScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    dessertViewModel: DessertViewModel,
    dessertId: String
) {
    val uiStateDessert by dessertViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(false) }
    var isConfirmDelete by remember { mutableStateOf(false) }
    var dessert by remember { mutableStateOf<ResponseDessertData?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        dessertViewModel.getDessertById(dessertId)
    }

    LaunchedEffect(uiStateDessert.dessert) {
        when (val state = uiStateDessert.dessert) {
            is DessertUIState.Success -> {
                dessert = state.data
                isLoading = false
            }
            is DessertUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message)
                RouteHelper.back(navController)
            }
            else -> {}
        }
    }

    fun onDelete() {
        isLoading = true
        dessertViewModel.deleteDessert(dessertId)
    }

    LaunchedEffect(uiStateDessert.dessertAction) {
        when (val state = uiStateDessert.dessertAction) {
            is DessertActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, "Menu berhasil dihapus!")
                RouteHelper.to(navController, ConstHelper.RouteNames.Desserts.path, true)
                isLoading = false
            }
            is DessertActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message)
                isLoading = false
            }
            else -> {}
        }
    }

    if (isLoading || dessert == null) {
        LoadingUI()
        return
    }

    val detailMenuItems = listOf(
        TopAppBarMenuItem(
            text = "Ubah Data",
            icon = Icons.Filled.Edit,
            route = null,
            onClick = {
                RouteHelper.to(
                    navController,
                    ConstHelper.RouteNames.DessertsEdit.path.replace("{dessertId}", dessert!!.id),
                )
            }
        ),
        TopAppBarMenuItem(
            text = "Hapus Data",
            icon = Icons.Filled.Delete,
            route = null,
            onClick = { isConfirmDelete = true }
        ),
    )

    Scaffold(
        topBar = {
            TopAppBarComponent(
                navController = navController,
                title = dessert!!.nama,
                showBackButton = true,
                customMenuItems = detailMenuItems
            )
        },
        bottomBar = { BottomNavComponent(navController = navController) }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            DessertsDetailUI(dessert = dessert!!)

            BottomDialog(
                type = BottomDialogType.ERROR,
                show = isConfirmDelete,
                onDismiss = { isConfirmDelete = false },
                title = "Konfirmasi Hapus",
                message = "Apakah kamu yakin ingin menghapus '${dessert!!.nama}'?",
                confirmText = "Ya, Hapus",
                onConfirm = {
                    isConfirmDelete = false
                    onDelete()
                },
                cancelText = "Batal",
                destructiveAction = true
            )
        }
    }
}

@Composable
fun DessertsDetailUI(dessert: ResponseDessertData) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        AsyncImage(
            model = ToolsHelper.getDessertImageUrl(dessert.id),
            contentDescription = dessert.nama,
            placeholder = painterResource(R.drawable.img_placeholder),
            error = painterResource(R.drawable.img_placeholder),
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            contentScale = ContentScale.Fit
        )

        Text(
            text = dessert.nama,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )

        // Detail Informasi dalam Card
        DetailCard(title = "Deskripsi", content = dessert.deskripsi)

        // Label UI diganti menjadi "Bahan Utama" (Sesuai BE)
        DetailCard(title = "Bahan Utama", content = dessert.bahanUtama)

        DetailCard(title = "Kategori", content = dessert.kategori)

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun DetailCard(title: String, content: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}