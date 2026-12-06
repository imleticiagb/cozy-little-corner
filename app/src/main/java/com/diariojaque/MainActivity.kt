package com.diariojaque

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.diariojaque.core.theme.SketchbookTheme
import com.diariojaque.core.theme.components.PaperSurface

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            SketchbookTheme {
                PaperSurface(Modifier.fillMaxSize()) {}
            }
        }
    }
}
