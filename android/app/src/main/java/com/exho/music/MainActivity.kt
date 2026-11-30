package com.exho.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.exho.music.ui.theme.ExhoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ExhoTheme { ExhoApp() } }
    }
}

private data class HomeTile(val title: String, val subtitle: String, val tint: Color)

@Composable
private fun ExhoApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Home", "Explore", "Search", "Library")
    val icons = listOf(Icons.Rounded.Home, Icons.Rounded.Explore, Icons.Rounded.Search, Icons.Rounded.LibraryMusic)
    val tiles = listOf(
        HomeTile("Late night", "Soft sounds for slow hours", Color(0xFFB7D96A)),
        HomeTile("Indie corner", "Find something different", Color(0xFF8FC9A5)),
        HomeTile("Electronic", "Beats and atmosphere", Color(0xFF9EADD9))
    )
    Surface(Modifier.fillMaxSize(), color = Color(0xFF0B100D)) {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(22.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("EXHO", color = Color(0xFFD2F878), fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                        Text("YOUR SOUND. YOUR SPACE.", color = Color(0xFF879187), fontSize = 9.sp, letterSpacing = 2.sp)
                    }
                    Box(Modifier.size(42.dp).background(Color(0xFF1A241C), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Album, contentDescription = "EXHO", tint = Color(0xFFD2F878))
                    }
                }
                Spacer(Modifier.height(30.dp))
                if (selectedTab == 0) {
                    Text("Good music, good mood.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("A place for the sounds you love.", color = Color(0xFF8E9A90), fontSize = 13.sp, modifier = Modifier.padding(top = 7.dp))
                    Spacer(Modifier.height(24.dp))
                    Text("MADE FOR YOUR MOMENT", color = Color(0xFFD2F878), fontSize = 10.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(end = 8.dp)) {
                        items(tiles) { tile ->
                            Column(Modifier.size(width = 230.dp, height = 150.dp).background(Brush.linearGradient(listOf(tile.tint.copy(alpha = .30f), Color(0xFF172019))), RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.Bottom) {
                                Text(tile.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text(tile.subtitle, color = Color(0xFFB8C2B8), fontSize = 11.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                    Text("YOUR MUSIC, CLOSE BY", color = Color(0xFFD2F878), fontSize = 10.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text("Your library and discoveries will appear here as you explore EXHO.", color = Color(0xFF879187), fontSize = 13.sp, lineHeight = 20.sp)
                } else {
                    Text(tabs[selectedTab], color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("This native section is being built next.", color = Color(0xFF8E9A90), fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                }
            }
            NavigationBar(containerColor = Color(0xFF111813), contentColor = Color(0xFFD2F878)) {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(selected = selectedTab == index, onClick = { selectedTab = index }, icon = { Icon(icons[index], contentDescription = title) }, label = { Text(title, fontSize = 10.sp) })
                }
            }
        }
    }
}
