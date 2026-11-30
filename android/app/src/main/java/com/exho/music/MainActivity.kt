package com.exho.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.exho.music.ui.ExhoRoot
import com.exho.music.ui.theme.ExhoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ExhoTheme { ExhoRoot() } }
    }
}
