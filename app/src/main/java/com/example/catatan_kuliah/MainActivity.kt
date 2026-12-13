package com.example.catatan_kuliah

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.catatan_kuliah.ui.KuliahScreen
import com.example.catatan_kuliah.ui.theme.Catatan_kuliahTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Catatan_kuliahTheme {
                KuliahScreen()
            }
        }
    }
}
