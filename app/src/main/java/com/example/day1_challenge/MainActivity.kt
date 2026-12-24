package com.example.day1_challenge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.day1_challenge.day4.RoastScreen
import com.example.day1_challenge.ui.theme.Day1_ChallengeTheme
import com.google.firebase.Firebase
import com.google.firebase.initialize

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Day1_ChallengeTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    RoastScreen()
}
