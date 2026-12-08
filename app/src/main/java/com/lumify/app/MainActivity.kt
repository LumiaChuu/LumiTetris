package com.lumify.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lumify.app.ui.navigation.LumiFYNavHost
import com.lumify.app.ui.theme.LumiFYTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LumiFYTheme {
                LumiFYNavHost()
            }
        }
    }
}
