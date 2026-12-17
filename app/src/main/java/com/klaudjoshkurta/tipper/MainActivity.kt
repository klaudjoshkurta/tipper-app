package com.klaudjoshkurta.tipper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.klaudjoshkurta.tipper.ui.TipCalculatorRoute
import com.klaudjoshkurta.tipper.ui.theme.TipperTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TipperTheme {
                TipCalculatorRoute(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
