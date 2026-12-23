package com.hayriyenisaozkan.kitapligim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hayriyenisaozkan.kitapligim.ui.theme.KitapligimTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KitapligimTheme {
                KitapligimNavHost()
            }
        }
    }
}
