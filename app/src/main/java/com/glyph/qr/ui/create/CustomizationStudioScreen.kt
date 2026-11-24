package com.glyph.qr.ui.create

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.glyph.qr.GlyphApp
import com.glyph.qr.core.encoder.BarcodeEncoder
import com.glyph.qr.core.encoder.EyeStyle
import com.glyph.qr.core.encoder.ModuleStyle
import com.glyph.qr.core.encoder.QrStyleOptions
import com.glyph.qr.core.export.ExportHelper
import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.core.model.QrErrorCorrection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizationStudioScreen(
    rawValue: String,
    format: BarcodeFormat,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Studio Configuration States
    var selectedFgColor by remember { mutableStateOf(AndroidColor.BLACK) }
    var selectedBgColor by remember { mutableStateOf(AndroidColor.WHITE) }
    var selectedModuleStyle by remember { mutableStateOf(ModuleStyle.SQUARE) }
    var selectedEyeStyle by remember { mutableStateOf(EyeStyle.SQUARE) }
    var selectedErrorCorrection by remember { mutableStateOf(QrErrorCorrection.HIGH) }
    var marginLevel by remember { mutableFloatStateOf(2f) }
    var captionText by remember { mutableStateOf("") }
    var captionAbove by remember { mutableStateOf(false) }
    var logoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var logoSizePercent by remember { mutableFloatStateOf(0.20f) }

    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isDecodeVerified by remember { mutableStateOf(true) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val stream = context.contentResolver.openInputStream(uri)
                val bmp = android.graphics.BitmapFactory.decodeStream(stream)
                logoBitmap = bmp
            }
        }
    }

    // Re-render and independently verify round-trip scannability
    LaunchedEffect(
        rawValue, selectedFgColor, selectedBgColor, selectedModuleStyle,
        selectedEyeStyle, selectedErrorCorrection, marginLevel, captionText,
        captionAbove, logoBitmap, logoSizePercent
    ) {
        val style = QrStyleOptions(
            foregroundColor = selectedFgColor,
            backgroundColor = selectedBgColor,
            errorCorrection = selectedErrorCorrection,
            moduleStyle = selectedModuleStyle,
            eyeStyle = selectedEyeStyle,
            margin = marginLevel.toInt(),
            centerLogo = logoBitmap,
            logoSizePercent = logoSizePercent,
            captionText = captionText.ifEmpty { null },
            captionAbove = captionAbove
        )

        withContext(Dispatchers.Default) {
            val bmp = BarcodeEncoder.encodeBitmap(
                content = rawValue,
                format = BarcodeFormat.QR_CODE,
                width = 650,
                height = 650,
                qrStyle = style
            )
            val decoded = BarcodeEncoder.verifyRoundtrip(bmp)
            isDecodeVerified = (decoded != null)
            previewBitmap = bmp
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("QR Customization Studio", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Preview Box
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap!!.asImageBitmap(),
                            contentDescription = "Styled QR Code",
                            modifier = Modifier
                                .fillMaxHeight()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        CircularProgressIndicator()
                    }
                }
            }

            // Independent Roundtrip Verification Status Banner
            if (!isDecodeVerified) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Warning: Independent decoder cannot verify this styled QR code. Please increase contrast or reduce logo size.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF10B981).copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Verified Scannable by Independent Decoder",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF10B981),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // 1. Foreground Color
            Text("Foreground Color", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            val fgColors = listOf(
                AndroidColor.BLACK,
                AndroidColor.rgb(15, 23, 42),   // Navy
                AndroidColor.rgb(59, 130, 246), // Electric Blue
                AndroidColor.rgb(16, 185, 129), // Emerald
                AndroidColor.rgb(239, 68, 68),  // Crimson
                AndroidColor.rgb(168, 85, 247), // Purple
                AndroidColor.rgb(245, 158, 11)  // Amber
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(fgColors) { col ->
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(col))
                            .border(
                                width = if (selectedFgColor == col) 3.dp else 1.dp,
                                color = if (selectedFgColor == col) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                            .clickable { selectedFgColor = col }
                    )
                }
            }

            // 2. Background Color
            Text("Background Color", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            val bgColors = listOf(
                AndroidColor.WHITE,
                AndroidColor.rgb(248, 250, 252), // Soft Off-White
                AndroidColor.rgb(254, 243, 199), // Warm Cream
                AndroidColor.rgb(241, 245, 249)  // Slate Tint
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(bgColors) { col ->
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(col))
                            .border(
                                width = if (selectedBgColor == col) 3.dp else 1.dp,
                                color = if (selectedBgColor == col) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                            .clickable { selectedBgColor = col }
                    )
                }
            }

            // 3. Module Pixel Shape
            Text("Module Pixel Shape", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModuleStyle.values().forEach { style ->
                    FilterChip(
                        selected = selectedModuleStyle == style,
                        onClick = { selectedModuleStyle = style },
                        label = { Text(style.name) }
                    )
                }
            }

            // 4. Error Correction Level
            Text("Error Correction Level", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QrErrorCorrection.values().forEach { ec ->
                    FilterChip(
                        selected = selectedErrorCorrection == ec,
                        onClick = { selectedErrorCorrection = ec },
                        label = { Text(ec.label) }
                    )
                }
            }

            // 5. Center Logo Insertion
            Text("Center Logo (Brand)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (logoBitmap != null) "Change Logo" else "Pick Logo Image")
                }
                if (logoBitmap != null) {
                    FilledTonalButton(onClick = { logoBitmap = null }) {
                        Text("Remove Logo")
                    }
                }
            }

            // 6. Text Caption
            OutlinedTextField(
                value = captionText,
                onValueChange = { captionText = it },
                label = { Text("Caption Text (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(10.dp)
            )

            // Save & Export Buttons
            Button(
                onClick = {
                    coroutineScope.launch {
                        val repository = (context.applicationContext as GlyphApp).repository
                        repository.saveCode(
                            rawValue = rawValue,
                            format = BarcodeFormat.QR_CODE,
                            isGenerated = true,
                            categoryFolder = "Customized"
                        )
                        Toast.makeText(context, "Customized QR saved to Library", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save to Library")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val bmp = previewBitmap
                        if (bmp != null) {
                            coroutineScope.launch {
                                val uri = ExportHelper.saveToGallery(context, bmp, "glyph_custom_${System.currentTimeMillis()}")
                                if (uri != null) {
                                    Toast.makeText(context, "Saved PNG to Gallery", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save PNG")
                }

                OutlinedButton(
                    onClick = {
                        val bmp = previewBitmap
                        if (bmp != null) {
                            coroutineScope.launch {
                                ExportHelper.shareBitmap(context, bmp, "glyph_custom")
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
