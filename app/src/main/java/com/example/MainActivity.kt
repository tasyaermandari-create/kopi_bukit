package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.theme.KopiBukitTheme

/**
 * Activity tunggal untuk aplikasi toko online UMKM Kopi Bukit.
 * Mengaktifkan tampilan edge-to-edge dan memuat HomeScreen di dalam KopiBukitTheme.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KopiBukitTheme {
                HomeScreen()
            }
        }
    }
}
