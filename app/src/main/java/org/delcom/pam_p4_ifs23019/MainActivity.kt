package org.delcom.pam_p4_ifs23019

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dagger.hilt.android.AndroidEntryPoint
import org.delcom.pam_p4_ifs23019.ui.UIApp
import org.delcom.pam_p4_ifs23019.ui.theme.DelcomTheme
import org.delcom.pam_p4_ifs23019.ui.viewmodels.DessertViewModel
import org.delcom.pam_p4_ifs23019.ui.viewmodels.PlantViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Inisialisasi ViewModel untuk Plants
    private val plantViewModel: PlantViewModel by viewModels()

    // Menambahkan inisialisasi ViewModel untuk Desserts
    private val dessertViewModel: DessertViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DelcomTheme {
                // Mengirimkan kedua ViewModel ke UIApp
                UIApp(
                    plantViewModel = plantViewModel,
                    dessertViewModel = dessertViewModel
                )
            }
        }
    }
}