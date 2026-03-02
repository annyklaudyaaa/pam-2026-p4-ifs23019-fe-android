package org.delcom.pam_p4_ifs23019.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import okhttp3.MultipartBody
import org.delcom.pam_p4_ifs23019.R
import org.delcom.pam_p4_ifs23019.helper.*
import org.delcom.pam_p4_ifs23019.helper.SuspendHelper.SnackBarType
import org.delcom.pam_p4_ifs23019.helper.ToolsHelper.toRequestBodyText
import org.delcom.pam_p4_ifs23019.helper.ToolsHelper.uriToMultipart
import org.delcom.pam_p4_ifs23019.network.desserts.data.ResponseDessertData
import org.delcom.pam_p4_ifs23019.ui.components.BottomNavComponent
import org.delcom.pam_p4_ifs23019.ui.components.LoadingUI
import org.delcom.pam_p4_ifs23019.ui.components.TopAppBarComponent
import org.delcom.pam_p4_ifs23019.ui.viewmodels.DessertActionUIState
import org.delcom.pam_p4_ifs23019.ui.viewmodels.DessertUIState
import org.delcom.pam_p4_ifs23019.ui.viewmodels.DessertViewModel

@Composable
fun DessertsEditScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    dessertViewModel: DessertViewModel,
    dessertId: String
) {
    val uiStateDessert by dessertViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(false) } // State untuk loading solid
    var dessert by remember { mutableStateOf<ResponseDessertData?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true // Aktifkan loading saat ambil data awal
        dessertViewModel.resetActionState()
        dessertViewModel.getDessertById(dessertId)
    }

    LaunchedEffect(uiStateDessert.dessert) {
        if (uiStateDessert.dessert !is DessertUIState.Loading) {
            if (uiStateDessert.dessert is DessertUIState.Success) {
                dessert = (uiStateDessert.dessert as DessertUIState.Success).data
                isLoading = false // Matikan loading jika data sudah siap
            } else {
                RouteHelper.back(navController)
                isLoading = false
            }
        }
    }

    fun onSave(context: Context, nama: String, deskripsi: String, bahanUtama: String, kategori: String, file: Uri? = null) {
        isLoading = true // AKTIFKAN LOADING SOLID SAAT SIMPAN
        val namaBody = nama.toRequestBodyText()
        val deskripsiBody = deskripsi.toRequestBodyText()
        val bahanUtamaBody = bahanUtama.toRequestBodyText()
        val kategoriBody = kategori.toRequestBodyText()

        var filePart: MultipartBody.Part? = null
        if (file != null) {
            filePart = uriToMultipart(context, file, "file")
        }

        dessertViewModel.putDessert(dessertId, namaBody, deskripsiBody, bahanUtamaBody, kategoriBody, filePart)
    }

    // --- PERBAIKAN NAVIGASI & PESAN ---
    LaunchedEffect(uiStateDessert.dessertAction) {
        when (val state = uiStateDessert.dessertAction) {
            is DessertActionUIState.Success -> {
                // Tampilkan pesan sukses dulu
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, "Plade Berhasil Diperbarui!")

                isLoading = false
                dessertViewModel.resetActionState()

                // LANGSUNG PINDAH KE HALAMAN LIST DESSERT
                RouteHelper.to(navController, ConstHelper.RouteNames.Desserts.path, true)
            }
            is DessertActionUIState.Error -> {
                isLoading = false
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message)
                dessertViewModel.resetActionState()
            }
            else -> {}
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Tampilan Utama
        if (dessert != null) {
            Scaffold(
                topBar = { TopAppBarComponent(navController = navController, title = "Ubah Plade", showBackButton = true) },
                bottomBar = { BottomNavComponent(navController = navController) }
            ) { paddingValues ->
                Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
                    DessertsEditUI(dessert = dessert!!, onSave = ::onSave)
                }
            }
        }

        // 2. LAYAR LOADING SOLID (Menutup Halaman Add/Edit)
        if (isLoading) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background // Warna solid (tidak transparan)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    LoadingUI() // Ikon Plade yang berputar
                }
            }
        }
    }
}

@Composable
fun DessertsEditUI(
    dessert: ResponseDessertData,
    onSave: (Context, String, String, String, String, Uri?) -> Unit
) {
    var dataFile by remember { mutableStateOf<Uri?>(null) }
    var dataNama by remember { mutableStateOf(dessert.nama) }
    var dataDeskripsi by remember { mutableStateOf(dessert.deskripsi) }
    var dataBahanUtama by remember { mutableStateOf(dessert.bahanUtama) }
    var dataKategori by remember { mutableStateOf(dessert.kategori) }

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val deskripsiFocus = remember { FocusRequester() }
    val bahanUtamaFocus = remember { FocusRequester() }
    val kategoriFocus = remember { FocusRequester() }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> dataFile = uri }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.size(150.dp).clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    // Pakai Timestamp (?t=...) agar Coil me-refresh gambar baru setelah diubah
                    model = dataFile ?: "${ToolsHelper.getDessertImageUrl(dessert.id)}?t=${System.currentTimeMillis()}",
                    placeholder = painterResource(R.drawable.img_placeholder),
                    error = painterResource(R.drawable.img_placeholder),
                    contentDescription = "Pratinjau Gambar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text("Tap untuk mengganti gambar", style = MaterialTheme.typography.bodySmall)
        }

        OutlinedTextField(
            value = dataNama, onValueChange = { dataNama = it },
            label = { Text("Nama Dessert") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { deskripsiFocus.requestFocus() })
        )

        OutlinedTextField(
            value = dataDeskripsi, onValueChange = { dataDeskripsi = it },
            label = { Text("Deskripsi") },
            modifier = Modifier.fillMaxWidth().height(120.dp).focusRequester(deskripsiFocus),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { bahanUtamaFocus.requestFocus() })
        )

        OutlinedTextField(
            value = dataBahanUtama, onValueChange = { dataBahanUtama = it },
            label = { Text("Bahan Utama") },
            modifier = Modifier.fillMaxWidth().focusRequester(bahanUtamaFocus),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { kategoriFocus.requestFocus() })
        )

        OutlinedTextField(
            value = dataKategori, onValueChange = { dataKategori = it },
            label = { Text("Kategori") },
            modifier = Modifier.fillMaxWidth().focusRequester(kategoriFocus),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
        )

        Spacer(modifier = Modifier.height(80.dp))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FloatingActionButton(
            onClick = {
                if (dataNama.isNotEmpty() && dataBahanUtama.isNotEmpty()) {
                    onSave(context, dataNama, dataDeskripsi, dataBahanUtama, dataKategori, dataFile)
                }
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Default.Save, contentDescription = "Simpan Perubahan")
        }
    }
}