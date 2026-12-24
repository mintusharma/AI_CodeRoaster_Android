package com.example.day1_challenge.day4

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import java.io.File
import com.example.day1_challenge.day4.Prompts.Style

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoastScreen(viewModel: RoastViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var codeInput by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val graphicsLayer = rememberGraphicsLayer()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Roast My Code") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = codeInput,
                onValueChange = { codeInput = it },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                placeholder = { Text("Paste your Kotlin code here...", fontFamily = FontFamily.Monospace) },
                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace)
            )

            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Style.entries.forEach { style ->
                    FilterChip(
                        selected = state.selectedStyle == style,
                        onClick = { viewModel.updateStyle(style) },
                        label = {
                            val label = when (style) {
                                Style.PLAIN -> "Plain"
                                Style.PERSONA -> "Persona"
                                Style.EXAMPLES -> "Persona + Examples"
                            }
                            Text(label, maxLines = 1)
                        },
                        modifier = Modifier.height(36.dp)
                    )
                }
            }

            Button(
                onClick = { viewModel.roastCode(codeInput) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isStreaming && codeInput.isNotBlank()
            ) {
                Text("Roast me")
            }

            if (state.isStreaming && state.roast == null && state.plainReply == null) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            state.error?.let {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = it, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.roastCode(codeInput) }) { Text("Retry") }
                    }
                }
            }

            // Roast Card
            if (state.roast != null || state.plainReply != null) {
                val score = state.score ?: 0
                val animatedScore by animateIntAsState(
                    targetValue = score,
                    animationSpec = tween(1500)
                )
                val scoreColor = when (score) {
                    in 0..4 -> Color(0xFFF44336) // Red
                    in 5..7 -> Color(0xFFFF9800) // Amber
                    else -> Color(0xFF4CAF50)    // Green
                }

                val gradientTopColor = when (score) {
                    in 0..4 -> Color(0xFF5C1A1A) // Dark Red
                    in 5..7 -> Color(0xFF5C401A) // Dark Amber
                    else -> Color(0xFF1A5C20)    // Dark Green
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawWithContent {
                            graphicsLayer.record { this@drawWithContent.drawContent() }
                            drawLayer(graphicsLayer)
                        }
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(gradientTopColor, Color(0xFF1E1E1E))
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Original code snippets (up to 6 lines)
                        val snippet = codeInput.lines().take(6).joinToString("\n")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Verdict",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = animatedScore.toString(),
                                    color = scoreColor,
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "/10",
                                    color = Color.Gray,
                                    fontSize = 24.sp,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = Color.DarkGray)

                        Text(
                            text = "Your Code:",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 0.dp)
                        )
                        Text(
                            text = snippet,
                            color = Color(0xFFAAAAAA),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF2D2D2D), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        )

                        if (state.plainReply != null) {
                            Text(
                                text = state.plainReply!!,
                                color = Color.White,
                                fontSize = 16.sp
                            )
                        } else {
                            Text(
                                text = "Roast:",
                                color = Color.Gray,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Text(
                                text = "“${state.roast ?: ""}”",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                fontWeight = FontWeight.Bold
                            )

                            state.fix?.let { fix ->
                                Text(
                                    text = "Suggested Fix:",
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Text(
                                    text = fix,
                                    color = Color(0xFF4CAF50),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF2D2D2D), RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Roasted by my own AI app · #31DaysOfAndroidAI",
                            color = Color.Gray,
                            fontSize = 10.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }

                Button(
                    onClick = {
                        coroutineScope.launch {
                            val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                            val file = File(context.cacheDir, "roast.png")
                            file.outputStream().use { out ->
                                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                            }
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "image/png"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Roast"))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Share")
                }
            }
        }
    }
}