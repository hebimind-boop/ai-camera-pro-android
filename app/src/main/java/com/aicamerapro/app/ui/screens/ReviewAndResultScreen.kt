package com.aicamerapro.app.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aicamerapro.app.data.EnhanceTemplates
import com.aicamerapro.app.ui.theme.AmberGold
import com.aicamerapro.app.ui.theme.MutedGray
import com.aicamerapro.app.ui.theme.OledBlack
import com.aicamerapro.app.ui.theme.OledBorder
import com.aicamerapro.app.ui.theme.OledCard
import com.aicamerapro.app.ui.theme.PureWhite
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun ReviewAndResultScreen(
    originalBitmap: Bitmap,
    enhancedBitmap: Bitmap?,
    processingMs: Long?,
    selectedTemplate: String,
    isEnhancing: Boolean,
    isSaving: Boolean,
    onSelectTemplate: (String) -> Unit,
    onEnhanceClick: () -> Unit,
    onSaveClick: () -> Unit,
    onTryTemplateClick: () -> Unit,
    onShareClick: () -> Unit,
    onRetakeClick: () -> Unit
) {
    val loadingSteps = remember {
        listOf(
            "Analyzing lighting & blur...",
            "Reconstructing DSLR sharpness...",
            "Finalizing optical depth & color..."
        )
    }
    var stepIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(isEnhancing) {
        stepIndex = 0
        while (isEnhancing) {
            delay(2200)
            stepIndex = (stepIndex + 1) % loadingSteps.size
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onRetakeClick, enabled = !isEnhancing) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retake",
                    tint = PureWhite
                )
            }
            Text(
                text = if (enhancedBitmap != null) "AI DSLR Result" else "Review & Enhance",
                color = PureWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Box(modifier = Modifier.width(48.dp), contentAlignment = Alignment.Center) {
                if (processingMs != null && enhancedBitmap != null) {
                    Text(
                        text = String.format("%.1fs", processingMs / 1000f),
                        color = AmberGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Main Photo / Before-After Slider Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(OledCard),
            contentAlignment = Alignment.Center
        ) {
            if (enhancedBitmap != null) {
                BeforeAfterSlider(
                    beforeBitmap = originalBitmap,
                    afterBitmap = enhancedBitmap,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    bitmap = originalBitmap.asImageBitmap(),
                    contentDescription = "Captured Photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Scanning shimmer overlay while enhancing
            if (isEnhancing) {
                ScanningShimmerOverlay(
                    statusText = loadingSteps[stepIndex],
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Bottom Controls
        if (enhancedBitmap == null) {
            // Optional Templates Horizontal Strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(EnhanceTemplates.ALL) { tmpl ->
                    val active = tmpl == selectedTemplate
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) AmberGold else OledCard)
                            .border(
                                1.dp,
                                if (active) AmberGold else OledBorder,
                                RoundedCornerShape(50)
                            )
                            .clickable(enabled = !isEnhancing) { onSelectTemplate(tmpl) }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = tmpl,
                            color = if (active) OledBlack else PureWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Prominent Gold "Enhance with AI" CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Button(
                    onClick = onEnhanceClick,
                    enabled = !isEnhancing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberGold,
                        contentColor = OledBlack,
                        disabledContainerColor = AmberGold.copy(alpha = 0.45f),
                        disabledContentColor = OledBlack
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isEnhancing) "Enhancing..." else "Enhance with AI",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        } else {
            // Result Action Bar: Save to Gallery, Try Template, Retake, Share
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onSaveClick,
                    enabled = !isSaving,
                    modifier = Modifier
                        .weight(1.35f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberGold,
                        contentColor = OledBlack
                    )
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isSaving) "Saving..." else "Save HD",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }

                ResultActionChip(
                    icon = Icons.Default.Tune,
                    label = "Template",
                    onClick = onTryTemplateClick,
                    modifier = Modifier.weight(1f)
                )

                ResultActionChip(
                    icon = Icons.Default.Refresh,
                    label = "Retake",
                    onClick = onRetakeClick,
                    modifier = Modifier.weight(0.9f)
                )

                ResultActionChip(
                    icon = Icons.Default.Share,
                    label = "Share",
                    onClick = onShareClick,
                    modifier = Modifier.weight(0.9f)
                )
            }
        }
    }
}

@Composable
private fun ResultActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(OledCard)
            .border(1.dp, OledBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = PureWhite, modifier = Modifier.size(18.dp))
        Text(text = label, color = MutedGray, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun BeforeAfterSlider(
    beforeBitmap: Bitmap,
    afterBitmap: Bitmap,
    modifier: Modifier = Modifier
) {
    var splitFraction by remember { mutableFloatStateOf(0.5f) }
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    val widthPx = size.width.toFloat().coerceAtLeast(1f)
                    splitFraction = (splitFraction + dragAmount / widthPx).coerceIn(0.03f, 0.97f)
                }
            }
    ) {
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val splitX = maxWidthPx * splitFraction

        // Base layer: Enhanced ("AFTER")
        Image(
            bitmap = afterBitmap.asImageBitmap(),
            contentDescription = "AI Enhanced",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        // Clipped layer: Original ("BEFORE") on the left
        Image(
            bitmap = beforeBitmap.asImageBitmap(),
            contentDescription = "Original",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    clipRect(left = 0f, top = 0f, right = size.width * splitFraction, bottom = size.height) {
                        this@drawWithContent.drawContent()
                    }
                }
        )

        // Vertical Divider Line
        Box(
            modifier = Modifier
                .offset { IntOffset((splitX - 1.dp.toPx()).roundToInt(), 0) }
                .width(2.dp)
                .fillMaxHeight()
                .background(AmberGold)
        )

        // Gold Drag Handle
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset((splitX - 18.dp.toPx()).roundToInt(), 0) }
                .size(36.dp)
                .clip(CircleShape)
                .background(AmberGold)
                .border(2.dp, OledBlack, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CompareArrows,
                contentDescription = "Compare",
                tint = OledBlack,
                modifier = Modifier.size(20.dp)
            )
        }

        // BEFORE / AFTER badges
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(OledBlack.copy(alpha = 0.72f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text("BEFORE", color = PureWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AmberGold)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text("AI DSLR", color = OledBlack, fontSize = 10.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun ScanningShimmerOverlay(
    statusText: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "scanShimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    Box(
        modifier = modifier.background(OledBlack.copy(alpha = 0.58f)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    val y = size.height * progress
                    val brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            AmberGold.copy(alpha = 0.45f),
                            AmberGold,
                            AmberGold.copy(alpha = 0.45f),
                            Color.Transparent
                        ),
                        startY = (y - 70f).coerceAtLeast(0f),
                        endY = (y + 70f).coerceAtMost(size.height)
                    )
                    drawRect(brush = brush)
                    drawLine(
                        color = AmberGold,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 3f
                    )
                }
        )

        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(OledBlack.copy(alpha = 0.85f))
                .border(1.dp, AmberGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = AmberGold,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = statusText,
                color = PureWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
