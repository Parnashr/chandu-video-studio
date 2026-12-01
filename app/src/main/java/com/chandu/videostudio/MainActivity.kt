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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TextFields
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

private val Bg = Color(0xFF080B12)
private val Panel = Color(0xFF171D29)
private val Cyan = Color(0xFF76F4F5)
private val Violet = Color(0xFFB58CFF)
private val Gold = Color(0xFFFFD979)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Cyan, secondary = Violet, background = Bg, surface = Panel,
                onPrimary = Color.Black, onBackground = Color.White, onSurface = Color.White
            )) { ShreeStudioEditor() }
        }
    }
}

@Composable
private fun ShreeStudioEditor() {
    val context = LocalContext.current
    var clips by remember { mutableStateOf(listOf<Uri>()) }
    var selected by remember { mutableIntStateOf(0) }
    var audioTracks by remember { mutableStateOf(listOf<Uri>()) }
    var overlayText by remember { mutableStateOf("") }
    var showTextDialog by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("వీడియోను జోడించి ఎడిటింగ్ ప్రారంభించండి") }
    val player = remember { ExoPlayer.Builder(context).build() }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { result ->
        if (result.isNotEmpty()) {
            clips = clips + result
            selected = clips.lastIndex
            status = "${result.size} వీడియో క్లిప్(లు) జోడించబడ్డాయి"
        }
    }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { result ->
        if (result.isNotEmpty()) {
            audioTracks = audioTracks + result
            status = "${result.size} ఆడియో ఫైల్(లు) జోడించబడ్డాయి. పూర్తి audio mixing ఇంకా అమలులో లేదు."
        }
    }
    LaunchedEffect(clips, selected) {
        if (clips.isNotEmpty()) {
            player.setMediaItems(clips.map { MediaItem.fromUri(it) }, selected.coerceIn(0, clips.lastIndex), 0L)
            player.prepare()
            player.playWhenReady = false
        } else player.clearMediaItems()
    }
    DisposableEffect(Unit) { onDispose { player.release() } }

    if (showTextDialog) {
        AlertDialog(
            onDismissRequest = { showTextDialog = false },
            title = { Text("వీడియోపై అక్షరాలు") },
            text = {
                OutlinedTextField(value = overlayText, onValueChange = { overlayText = it }, label = { Text("Telugu / English text") })
            },
            confirmButton = { TextButton(onClick = { showTextDialog = false; status = "Previewలో text overlay చూపబడుతుంది" }) { Text("సరే") } },
            dismissButton = { TextButton(onClick = { showTextDialog = false }) { Text("రద్దు") } }
        )
    }

    Column(Modifier.fillMaxSize().background(Bg).padding(9.dp)) {
        Row(Modifier.fillMaxWidth().height(42.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("✦", color = Violet, fontSize = 27.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text("SHREE STUDIO", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                Text("PRO VIDEO EDITOR  •  AI CREATIVE WORKSPACE", color = Cyan, fontSize = 8.sp, letterSpacing = 1.sp)
            }
            TextButton(onClick = { status = "Export engine ఇంకా జోడించాల్సి ఉంది. ప్రస్తుతం Export ఫైల్ తయారు చేయదు." }) {
                Text("ఎగుమతి  ↑", color = Cyan, fontWeight = FontWeight.Bold)
            }
        }
        Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Card(Modifier.weight(2.2f).fillMaxHeight(), colors = CardDefaults.cardColors(containerColor = Color(0xFF030609)), shape = RoundedCornerShape(15.dp)) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (clips.isNotEmpty()) {
                        AndroidView(
                            factory = { ctx -> PlayerView(ctx).apply { this.player = player; useController = true } },
                            update = { it.player = player },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.VideoLibrary, contentDescription = null, tint = Cyan, modifier = Modifier.size(38.dp))
                            Text("మీ వీడియో Preview", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Import video to start", color = Color.LightGray, fontSize = 10.sp)
                        }
                    }
                    if (overlayText.isNotBlank()) {
                        Text(overlayText, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.align(Alignment.Center).background(Color.Black.copy(alpha = .35f), RoundedCornerShape(7.dp)).padding(8.dp))
                    }
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                StudioAction("↑  దిగుమతి", "Video / Image", Cyan) { videoPicker.launch("video/*") }
                StudioAction("▱  లేయర్", "Add text layer", Violet) { showTextDialog = true }
                StudioAction("♫  ఆడియో", "${audioTracks.size} audio track(s)", Gold) { audioPicker.launch("audio/*") }
                StudioAction("🎙  REC", "Voice recording", Color(0xFFFF8A9B)) { status = "Voice recording ఫీచర్ ఇంకా అమలు కాలేదు." }
                StudioAction("✦  AI", "AI tools", Cyan) { status = "AI tools తదుపరి అభివృద్ధి దశలో జోడిస్తాం." }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    OutlinedButton(onClick = { if (player.isPlaying) player.pause() else player.play() }, enabled = clips.isNotEmpty(), modifier = Modifier.weight(1f), contentPadding = PaddingValues(2.dp)) {
                        Icon(if (player.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Cyan)
                    }
                    OutlinedButton(onClick = { player.seekTo(0); player.pause() }, enabled = clips.isNotEmpty(), modifier = Modifier.weight(1f), contentPadding = PaddingValues(2.dp)) {
                        Text("↺", color = Cyan, fontSize = 18.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(status, color = Gold, fontSize = 9.sp, maxLines = 1)
        Card(Modifier.fillMaxWidth().height(143.dp), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(13.dp)) {
            Column(Modifier.fillMaxSize().padding(horizontal = 9.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("TIMELINE", color = Cyan, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("00:00", color = Color.LightGray, fontSize = 9.sp)
                    Spacer(Modifier.width(14.dp))
                    Text(" ${clips.size} VIDEO  •  ${audioTracks.size} AUDIO", color = Violet, fontSize = 9.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("VIDEO", color = Cyan, fontSize = 8.sp, modifier = Modifier.width(43.dp))
                    Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        clips.forEachIndexed { index, _ ->
                            Box(Modifier.width(94.dp).height(35.dp).background(if (index == selected) Color(0xFF3B4770) else Color(0xFF26394A), RoundedCornerShape(5.dp))
                                .clickable { selected = index; player.seekTo(index, 0L); player.pause() }.padding(5.dp)) {
                                Text("▣ CLIP ${index + 1}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (clips.isEmpty()) Text("+ Add video", color = Color.Gray, fontSize = 9.sp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("AUDIO", color = Gold, fontSize = 8.sp, modifier = Modifier.width(43.dp))
                    Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        audioTracks.forEachIndexed { index, _ ->
                            Box(Modifier.width(94.dp).height(23.dp).background(Color(0xFF55452B), RoundedCornerShape(5.dp)).padding(5.dp)) {
                                Text("♫ AUDIO ${index + 1}", color = Gold, fontSize = 8.sp)
                            }
                        }
                        if (audioTracks.isEmpty()) Text("+ Add music", color = Color.Gray, fontSize = 9.sp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("LAYER", color = Violet, fontSize = 8.sp, modifier = Modifier.width(43.dp))
                    Box(Modifier.weight(1f).height(21.dp).background(Color(0xFF392B52), RoundedCornerShape(5.dp)).padding(4.dp)) {
                        Text(if (overlayText.isBlank()) "+ Add text layer" else "T  $overlayText", color = Color(0xFFE7D8FF), fontSize = 8.sp, maxLines = 1)
                    }
                    if (clips.isNotEmpty()) {
                        IconButton(onClick = {
                            clips = clips.filterIndexed { index, _ -> index != selected }
                            selected = (selected - 1).coerceAtLeast(0)
                            status = "Selected clip removed"
                        }, modifier = Modifier.size(26.dp)) { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF8A9B), modifier = Modifier.size(16.dp)) }
                        IconButton(onClick = {
                            if (selected > 0) {
                                val m = clips.toMutableList(); val c = m.removeAt(selected); m.add(selected - 1, c); clips = m; selected--
                            }
                        }, enabled = selected > 0, modifier = Modifier.size(26.dp)) { Icon(Icons.Default.ArrowBack, null, tint = Cyan, modifier = Modifier.size(16.dp)) }
                        IconButton(onClick = {
                            if (selected < clips.lastIndex) {
                                val m = clips.toMutableList(); val c = m.removeAt(selected); m.add(selected + 1, c); clips = m; selected++
                            }
                        }, enabled = selected < clips.lastIndex, modifier = Modifier.size(26.dp)) { Icon(Icons.Default.ArrowForward, null, tint = Cyan, modifier = Modifier.size(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioAction(title: String, subtitle: String, tint: Color, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().height(47.dp).clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Color(0xFF182331)), shape = RoundedCornerShape(12.dp), border = androidx.compose.foundation.BorderStroke(1.dp, tint.copy(alpha = .55f))) {
        Column(Modifier.fillMaxSize().padding(horizontal = 8.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, color = tint, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color.LightGray, fontSize = 8.sp, maxLines = 1)
        }
    }
}
