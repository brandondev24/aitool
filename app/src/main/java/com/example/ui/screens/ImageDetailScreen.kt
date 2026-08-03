package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageDetailScreen(
    imageUrl: String,
    prompt: String,
    filter: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf(filter) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeepSpaceBackground,
        topBar = {
            TopAppBar(
                title = { Text("AI Image Inspector", color = ArcCyan, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("image_back_btn")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ArcCyan)
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            Toast.makeText(context, "Image shared to device apps!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = ArcCyan)
                    }
                    IconButton(
                        onClick = {
                            Toast.makeText(context, "Saved image to Gallery!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("download_image_btn")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Download", tint = NeonGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberCardBackground)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Full Screen Image Frame
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(2.dp, ArcCyan, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DeepSpaceBackground)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.jarvis_arc_reactor),
                        contentDescription = prompt,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Style Filter Presets Selector (Option 1B)
            Text("Art Style Modifiers:", color = ArcCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val filters = listOf("Cyberpunk Neon", "Anime Art", "Photorealistic DSLR", "3D Render", "Vaporwave")
                items(filters) { f ->
                    FilterChip(
                        selected = selectedFilter == f,
                        onClick = {
                            selectedFilter = f
                            Toast.makeText(context, "Filter updated to $f", Toast.LENGTH_SHORT).show()
                        },
                        label = { Text(f, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ArcCyan,
                            selectedLabelColor = Color.Black,
                            containerColor = CyberSurfaceGlow,
                            labelColor = DarkTextPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Prompt Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberCardBackground),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Prompt details:", color = DarkTextSecondary, fontSize = 11.sp)
                    Text(prompt, color = DarkTextPrimary, fontSize = 13.sp)
                }
            }
        }
    }
}
