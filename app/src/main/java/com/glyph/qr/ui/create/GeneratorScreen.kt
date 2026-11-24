package com.glyph.qr.ui.create

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.glyph.qr.core.export.ExportHelper
import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.core.model.WifiEncryption
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneratorScreen(
    navController: NavController,
    onNavigateToCustomizer: (String, BarcodeFormat) -> Unit,
    viewModel: GeneratorViewModel = viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Code Generator", fontWeight = FontWeight.Bold) },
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
            // Segmented 2D vs 1D Control
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = uiState.is2DSelected,
                    onClick = { viewModel.selectTab(true) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text("QR Code (2D)", fontWeight = FontWeight.SemiBold)
                }
                SegmentedButton(
                    selected = !uiState.is2DSelected,
                    onClick = { viewModel.selectTab(false) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text("Barcode (1D)", fontWeight = FontWeight.SemiBold)
                }
            }

            if (uiState.is2DSelected) {
                // QR Content Type Chips
                ScrollableTabRow(
                    selectedTabIndex = uiState.selectedQrType.ordinal,
                    edgePadding = 0.dp,
                    containerColor = Color.Transparent,
                    divider = {}
                ) {
                    QrContentType.values().forEach { type ->
                        Tab(
                            selected = uiState.selectedQrType == type,
                            onClick = { viewModel.selectQrType(type) },
                            text = { Text(type.displayName, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                // Dynamic QR Input Fields
                when (uiState.selectedQrType) {
                    QrContentType.URL -> {
                        OutlinedTextField(
                            value = uiState.inputUrl,
                            onValueChange = { viewModel.updateField { copy(inputUrl = it) } },
                            label = { Text("Website URL") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                    QrContentType.TEXT -> {
                        OutlinedTextField(
                            value = uiState.inputText,
                            onValueChange = { viewModel.updateField { copy(inputText = it) } },
                            label = { Text("Plain Text") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                    QrContentType.WIFI -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = uiState.wifiSsid,
                                onValueChange = { viewModel.updateField { copy(wifiSsid = it) } },
                                label = { Text("Network Name (SSID)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = uiState.wifiPassword,
                                onValueChange = { viewModel.updateField { copy(wifiPassword = it) } },
                                label = { Text("Password (optional)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FilterChip(
                                    selected = uiState.wifiEncryption == WifiEncryption.WPA,
                                    onClick = { viewModel.updateField { copy(wifiEncryption = WifiEncryption.WPA) } },
                                    label = { Text("WPA/WPA2/WPA3") }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                FilterChip(
                                    selected = uiState.wifiEncryption == WifiEncryption.OPEN,
                                    onClick = { viewModel.updateField { copy(wifiEncryption = WifiEncryption.OPEN) } },
                                    label = { Text("Open (No Password)") }
                                )
                            }
                        }
                    }
                    QrContentType.CONTACT -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = uiState.contactName,
                                onValueChange = { viewModel.updateField { copy(contactName = it) } },
                                label = { Text("Full Name") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = uiState.contactPhone,
                                onValueChange = { viewModel.updateField { copy(contactPhone = it) } },
                                label = { Text("Phone Number") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = uiState.contactEmail,
                                onValueChange = { viewModel.updateField { copy(contactEmail = it) } },
                                label = { Text("Email Address") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = uiState.contactOrg,
                                onValueChange = { viewModel.updateField { copy(contactOrg = it) } },
                                label = { Text("Company / Organization") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                    QrContentType.UPI -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = uiState.upiVpa,
                                onValueChange = { viewModel.updateField { copy(upiVpa = it) } },
                                label = { Text("Payee UPI VPA (e.g. name@upi)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = uiState.upiName,
                                onValueChange = { viewModel.updateField { copy(upiName = it) } },
                                label = { Text("Payee Name") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = uiState.upiAmount,
                                onValueChange = { viewModel.updateField { copy(upiAmount = it) } },
                                label = { Text("Amount (INR)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = uiState.upiNote,
                                onValueChange = { viewModel.updateField { copy(upiNote = it) } },
                                label = { Text("Transaction Note") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                    QrContentType.EMAIL -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = uiState.emailTo,
                                onValueChange = { viewModel.updateField { copy(emailTo = it) } },
                                label = { Text("Recipient Email") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = uiState.emailSubject,
                                onValueChange = { viewModel.updateField { copy(emailSubject = it) } },
                                label = { Text("Subject") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = uiState.emailBody,
                                onValueChange = { viewModel.updateField { copy(emailBody = it) } },
                                label = { Text("Body") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                    QrContentType.SMS -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = uiState.smsPhone,
                                onValueChange = { viewModel.updateField { copy(smsPhone = it) } },
                                label = { Text("Recipient Phone") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = uiState.smsMessage,
                                onValueChange = { viewModel.updateField { copy(smsMessage = it) } },
                                label = { Text("Message") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                    QrContentType.PHONE -> {
                        OutlinedTextField(
                            value = uiState.phoneInput,
                            onValueChange = { viewModel.updateField { copy(phoneInput = it) } },
                            label = { Text("Phone Number") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                    QrContentType.CALENDAR -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = uiState.calTitle,
                                onValueChange = { viewModel.updateField { copy(calTitle = it) } },
                                label = { Text("Event Title") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = uiState.calLocation,
                                onValueChange = { viewModel.updateField { copy(calLocation = it) } },
                                label = { Text("Location") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                    QrContentType.GEO -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = uiState.geoLat,
                                onValueChange = { viewModel.updateField { copy(geoLat = it) } },
                                label = { Text("Latitude") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            OutlinedTextField(
                                value = uiState.geoLng,
                                onValueChange = { viewModel.updateField { copy(geoLng = it) } },
                                label = { Text("Longitude") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                }
            } else {
                // 1D Barcode Formats Selector
                val formats = listOf(
                    BarcodeFormat.CODE_128,
                    BarcodeFormat.EAN_13,
                    BarcodeFormat.UPC_A,
                    BarcodeFormat.EAN_8,
                    BarcodeFormat.CODE_39,
                    BarcodeFormat.ITF,
                    BarcodeFormat.CODABAR,
                    BarcodeFormat.CODE_93,
                    BarcodeFormat.DATA_MATRIX,
                    BarcodeFormat.PDF_417,
                    BarcodeFormat.AZTEC
                )

                ScrollableTabRow(
                    selectedTabIndex = formats.indexOf(uiState.selectedBarcodeFormat).coerceAtLeast(0),
                    edgePadding = 0.dp,
                    containerColor = Color.Transparent,
                    divider = {}
                ) {
                    formats.forEach { fmt ->
                        Tab(
                            selected = uiState.selectedBarcodeFormat == fmt,
                            onClick = { viewModel.selectBarcodeFormat(fmt) },
                            text = { Text(fmt.displayName, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                OutlinedTextField(
                    value = uiState.barcodeInput,
                    onValueChange = { viewModel.updateField { copy(barcodeInput = it) } },
                    label = { Text("${uiState.selectedBarcodeFormat.displayName} Data") },
                    isError = uiState.barcodeValidationError != null,
                    supportingText = {
                        if (uiState.barcodeValidationError != null) {
                            Text(uiState.barcodeValidationError!!, color = MaterialTheme.colorScheme.error)
                        } else if (uiState.calculatedCheckDigit != null) {
                            Text("Calculated Check Digit: ${uiState.calculatedCheckDigit}", color = MaterialTheme.colorScheme.primary)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }

            // Live Preview Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 260.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.previewBitmap != null) {
                        Image(
                            bitmap = uiState.previewBitmap!!.asImageBitmap(),
                            contentDescription = "Barcode Preview",
                            modifier = Modifier
                                .size(240.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        Text(
                            text = uiState.barcodeValidationError ?: "Enter valid data to generate preview",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Primary Actions
            if (uiState.is2DSelected) {
                Button(
                    onClick = {
                        onNavigateToCustomizer(uiState.encodedPayload, BarcodeFormat.QR_CODE)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Palette, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Advanced Customization Studio")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.saveToLibrary {
                            Toast.makeText(context, "Saved code to Library", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save")
                }

                OutlinedButton(
                    onClick = {
                        val bmp = uiState.previewBitmap
                        if (bmp != null) {
                            coroutineScope.launch {
                                ExportHelper.shareBitmap(context, bmp, "glyph_export")
                            }
                        } else {
                            Toast.makeText(context, "No valid code to share", Toast.LENGTH_SHORT).show()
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val bmp = uiState.previewBitmap
                        if (bmp != null) {
                            ExportHelper.printBitmap(context, bmp, "Glyph Code Print")
                        } else {
                            Toast.makeText(context, "No valid code to print", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Print")
                }

                OutlinedButton(
                    onClick = {
                        val bmp = uiState.previewBitmap
                        if (bmp != null) {
                            coroutineScope.launch {
                                val uri = ExportHelper.saveToGallery(context, bmp, "glyph_${System.currentTimeMillis()}")
                                if (uri != null) {
                                    Toast.makeText(context, "Saved image to Gallery", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } else {
                            Toast.makeText(context, "No valid code to save", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save PNG")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
