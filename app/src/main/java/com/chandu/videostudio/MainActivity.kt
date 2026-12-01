package com.chandu.videostudio

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.compose.ui.viewinterop.AndroidView

private val StudioBg = Color(0xFF090817)
private val Panel = Color(0xFF211B38)
private val Accent = Color(0xFFFFD166)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Accent, background = StudioBg, surface = Panel,
                onPrimary = Color.Black, onBackground = Color.White, onSurface = Color.White
            )) { StudioHome() }
        }
    }
}

@Composable
private fun StudioHome() {
    val context = LocalContext.current
    var selectedVideo by remember { mutableStateOf<Uri?>(null) }
    var status by remember { mutableStateOf("Start by importing a video from your phone.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedVideo = uri
            status = "Video loaded. Preview it below."
        }
    }
    val player = remember { ExoPlayer.Builder(context).build() }

    LaunchedEffect(selectedVideo) {
        selectedVideo?.let {
            player.setMediaItem(MediaItem.fromUri(it))
            player.prepare()
            player.playWhenReady = false
        }
    }
    DisposableEffect(Unit) { onDispose { player.release() } }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF241342), StudioBg, Color(0xFF080B18))))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("SHREE STUDIO  ✦  AI CREATIVE", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("VIDEO EDITOR", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text("AI", color = Accent, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF38245E)), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("మీ ఆలోచనలకు కొత్త రూపం", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Create amazing videos with simple steps", color = Color(0xFFE2D7FF), fontSize = 12.sp)
                Text("మొదట మీ వీడియోను ఎంచుకోండి", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.Black), shape = RoundedCornerShape(18.dp)) {
            Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                if (selectedVideo != null) {
                    AndroidView(
                        factory = { ctx -> PlayerView(ctx).apply { this.player = player; useController = true } },
                        update = { it.player = player },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("▶", color = Accent, fontSize = 42.sp)
                        Text("ఇక్కడ మీ వీడియో కనిపిస్తుంది", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Your video preview", color = Color.LightGray, fontSize = 11.sp)
                    }
                }
            }
        }
        Button(onClick = { picker.launch("video/*") }, modifier = Modifier.fillMaxWidth()) {
            androidx.compose.material3.Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("వీడియో ఎంచుకోండి  |  Choose Video", fontWeight = FontWeight.Bold)
        }
        Text(status, color = Accent, fontSize = 12.sp)
        Text("సులభమైన టూల్స్  |  EDIT TOOLS", color = Accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ToolChip("కట్ చేయండి", "Trim", Icons.Default.ContentCut)
            ToolChip("పాట కలపండి", "Music", Icons.Default.MusicNote)
            ToolChip("అక్షరాలు", "Text", Icons.Default.TextFields)
            ToolChip("మరిన్ని", "More tools", Icons.Default.PlayArrow)
        }
        Text("వీడియో టైమ్‌లైన్  |  TIMELINE", color = Accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (selectedVideo == null) "No clip added yet" else "Video track • 1 clip", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(8) {
                        Box(
                            Modifier.weight(1f).height(34.dp)
                                .background(if (selectedVideo == null) Color(0xFF343B4A) else Color(0xFF426B83), RoundedCornerShape(4.dp))
                        )
                    }
                }
                Text("మీ వీడియో ఎడిటింగ్ సౌకర్యాలు దశలవారీగా జతచేస్తున్నాం.", color = Color.LightGray, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.weight(1f))
        Text("మీ వీడియోలు మీ ఫోన్‌లోనే ఉంటాయి  •  Your files stay on your device", color = Color.Gray, fontSize = 10.sp)
    }
}

@Composable
private fun ToolChip(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            androidx.compose.material3.Icon(icon, contentDescription = description, tint = Accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(6.dp))
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
