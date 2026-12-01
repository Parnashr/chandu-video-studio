package com.chandu.videostudio

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

private val StudioBg = Color(0xFF090817)
private val Panel = Color(0xFF211B38)
private val Accent = Color(0xFFFFD166)
private val ClipColor = Color(0xFF416B88)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Accent, background = StudioBg, surface = Panel,
                onPrimary = Color.Black, onBackground = Color.White, onSurface = Color.White
            )) { StudioEditor() }
        }
    }
}

@Composable
private fun StudioEditor() {
    val context = LocalContext.current
    var clips by remember { mutableStateOf(listOf<Uri>()) }
    var selectedIndex by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("మీ ఫోన్ నుంచి ఒకటి లేదా అంతకంటే ఎక్కువ వీడియోలను జోడించండి.") }
    val player = remember { ExoPlayer.Builder(context).build() }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (uris.isNotEmpty()) {
            clips = clips + uris
            selectedIndex = clips.lastIndex
            status = "${uris.size} వీడియో(లు) జోడించబడ్డాయి. Timelineలో క్లిప్‌ను ఎంచుకోండి."
        }
    }

    LaunchedEffect(clips) {
        if (clips.isNotEmpty()) {
            val items = clips.map { MediaItem.fromUri(it) }
            player.setMediaItems(items, selectedIndex.coerceIn(0, clips.lastIndex), 0L)
            player.prepare()
            player.playWhenReady = false
        } else {
            player.clearMediaItems()
        }
    }
    DisposableEffect(Unit) { onDispose { player.release() } }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF241342), StudioBg, Color(0xFF080B18))))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("SHREE STUDIO  ✦  AI CREATIVE", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("PRO VIDEO EDITOR", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text("✦", color = Accent, fontSize = 28.sp)
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF38245E)), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(13.dp)) {
                Text("మీ కథను మీ స్టైల్‌లో ఎడిట్ చేయండి", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Multi-clip timeline • Video preview • Clip arrangement", color = Color(0xFFE2D7FF), fontSize = 11.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.Black), shape = RoundedCornerShape(16.dp)) {
            Box(Modifier.fillMaxWidth().height(205.dp), contentAlignment = Alignment.Center) {
                if (clips.isNotEmpty()) {
                    AndroidView(
                        factory = { ctx -> PlayerView(ctx).apply { this.player = player; useController = true } },
                        update = { it.player = player },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("▶", color = Accent, fontSize = 42.sp)
                        Text("మీ వీడియో Preview ఇక్కడ కనిపిస్తుంది", color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { videoPicker.launch("video/*") }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(5.dp))
                Text("వీడియోలు జోడించండి", fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = { if (player.isPlaying) player.pause() else player.play() },
                enabled = clips.isNotEmpty(), modifier = Modifier.weight(0.75f)
            ) {
                Icon(if (player.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                Text(if (player.isPlaying) "Pause" else "Play")
            }
        }
        Text(status, color = Accent, fontSize = 11.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("MULTI-TRACK TIMELINE", color = Accent, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Text("${clips.size} Clips", color = Color.LightGray, fontSize = 11.sp)
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (clips.isEmpty()) {
                    Text("ఇంకా క్లిప్‌లు లేవు. పై Add Videos బటన్ నొక్కండి.", color = Color.LightGray, fontSize = 12.sp)
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        itemsIndexed(clips) { index, uri ->
                            Column(
                                Modifier.width(112.dp)
                                    .background(if (index == selectedIndex) Color(0xFF60458D) else ClipColor, RoundedCornerShape(9.dp))
                                    .clickable {
                                        selectedIndex = index
                                        player.seekTo(index, 0L)
                                        player.pause()
                                    }.padding(9.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Default.Movie, contentDescription = null, tint = Accent)
                                Text("CLIP ${index + 1}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(if (index == selectedIndex) "Selected" else "Tap to select", color = Color.White.copy(alpha = .8f), fontSize = 10.sp)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Selected: Clip ${selectedIndex + 1}", color = Color.White, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            if (selectedIndex > 0) {
                                val list = clips.toMutableList()
                                val item = list.removeAt(selectedIndex)
                                list.add(selectedIndex - 1, item)
                                clips = list
                                selectedIndex--
                            }
                        }, enabled = selectedIndex > 0) { Icon(Icons.Default.ArrowBack, contentDescription = "Move clip left", tint = Accent) }
                        IconButton(onClick = {
                            if (selectedIndex < clips.lastIndex) {
                                val list = clips.toMutableList()
                                val item = list.removeAt(selectedIndex)
                                list.add(selectedIndex + 1, item)
                                clips = list
                                selectedIndex++
                            }
                        }, enabled = selectedIndex < clips.lastIndex) { Icon(Icons.Default.ArrowForward, contentDescription = "Move clip right", tint = Accent) }
                        IconButton(onClick = {
                            clips = clips.filterIndexed { index, _ -> index != selectedIndex }
                            selectedIndex = (selectedIndex - 1).coerceAtLeast(0)
                            status = "ఎంచుకున్న క్లిప్ తొలగించబడింది."
                        }) { Icon(Icons.Default.Delete, contentDescription = "Delete clip", tint = Color(0xFFFF8A80)) }
                    }
                }
            }
        }
        Text("EDITING WORKSPACE", color = Accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            FeatureRow("✂️  Trim / Split", "తదుపరి దశలో నిజమైన క్లిప్ కట్ మరియు Split")
            FeatureRow("🎵  Music & Voice", "Background music, voice recording, volume")
            FeatureRow("🔤  Text & Stickers", "Telugu / English titles, captions, stickers")
            FeatureRow("✨  Effects & Transitions", "Filters, transitions, animation, overlays")
            FeatureRow("🟩  Chroma Key & Keyframes", "Green screen, motion controls, speed")
            FeatureRow("📤  Export", "720p / 1080p / 4K — device support ఆధారంగా")
        }
        Spacer(Modifier.weight(1f))
        Text("SHREE STUDIO • Editing stays on your device", color = Color.Gray, fontSize = 10.sp)
    }
}

@Composable
private fun FeatureRow(title: String, detail: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(10.dp)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 8.dp)) {
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = Color.LightGray, fontSize = 10.sp)
        }
    }
}
