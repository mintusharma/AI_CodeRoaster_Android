package com.example.ai_roaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ai_roaster.roaster.RoastScreen
import com.example.ai_roaster.ui.theme.Day1_ChallengeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Day1_ChallengeTheme {
                RoastScreen()
            }
        }
    }
}
