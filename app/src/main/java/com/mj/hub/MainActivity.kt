package com.mj.hub

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HubHome(::openFeature) }
    }

    private fun openFeature(className: String) {
        startActivity(Intent().setComponent(ComponentName(packageName, className)))
    }
}

@Composable
private fun HubHome(open: (String) -> Unit) {
    val bg = Color(0xFF090B13)
    Surface(Modifier.fillMaxSize(), color = bg) {
        Column(
            Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF17172A), bg)))
                .padding(horizontal = 22.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("MJ Hub", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("Everything MJ, together.", color = Color(0xFFB9B9CB), fontSize = 14.sp)
            Spacer(Modifier.height(30.dp))
            FeatureCard("MJ Player", "Music, video, radio and playback", Icons.Default.MusicNote, Color(0xFF9A82FF)) {
                open("com.example.MainActivity")
            }
            Spacer(Modifier.height(14.dp))
            FeatureCard("MJ Files", "Browse, organise and manage files", Icons.Default.Folder, Color(0xFF63C7C1)) {
                open("com.mj.app.MainActivity")
            }
            Spacer(Modifier.height(14.dp))
            FeatureCard("MJ Gallery", "Photos, albums and favourites", Icons.Default.Image, Color(0xFFFF9DAB)) {
                open("com.mj.gallery.MainActivity")
            }
        }
    }
}

@Composable
private fun FeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF202235))
    ) {
        Row(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent)
            Column(Modifier.weight(1f).padding(start = 16.dp)) {
                Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Color(0xFFB9B9CB), fontSize = 12.sp)
            }
        }
    }
}
