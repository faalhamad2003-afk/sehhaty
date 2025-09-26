package com.uni.sehhaty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.uni.sehhaty.Utilitie.AppNavigation
import com.uni.sehhaty.ui.theme.SehhatyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SehhatyTheme {
                AppNavigation()
                }
            }
        }
    }


