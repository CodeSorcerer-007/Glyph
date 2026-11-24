package com.glyph.qr.ui.result

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.glyph.qr.core.encoder.BarcodeEncoder
import com.glyph.qr.core.export.ExportHelper
import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.core.model.ParsedContent
import com.glyph.qr.ui.navigation.Screen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    rawValue: String,
    format: BarcodeFormat,
    navController: NavController,
    viewModel: ResultViewModel = viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    LaunchedEffect(rawValue, format) {
        viewModel.initResult(rawValue, format)
    }

    val uiState by viewModel.uiState.collectAsState()
    val confirmUrlsSetting by viewModel.confirmUrlsSetting.collectAsState()

    var showFolderDialog by remember { mutableStateOf(false) }

    // External URL Confirmation Security Dialog
    if (uiState.showUrlWarningDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.showUrlDialog(false) },
            title = { Text("Open External Link?", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("For security, Glyph never opens scanned links automatically.")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = (uiState.parsedContent as? ParsedContent.Url)?.url ?: rawValue,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.showUrlDialog(false)
                        val url = (uiState.parsedContent as? ParsedContent.Url)?.url ?: rawValue
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Cannot open URL: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Open Browser")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showUrlDialog(false) }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Category folder selector dialog
    if (showFolderDialog) {
        val folders = listOf("General", "Personal", "Business", "Work", "Payments", "Products", "Wi-Fi", "Events")
        AlertDialog(
            onDismissRequest = { showFolderDialog = false },
            title = { Text("Select Folder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    folders.forEach { folder ->
                        OutlinedButton(
                            onClick = {
                                viewModel.updateCategory(folder)
                                showFolderDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(folder)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan Result", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::toggleFavorite) {
                        Icon(
                            if (uiState.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (uiState.isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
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
            // Header Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = format.displayName,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                AssistChip(
                    onClick = { showFolderDialog = true },
                    label = { Text("Folder: ${uiState.currentCategory}") },
                    leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            // Structured Parsed Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = uiState.parsedContent.displayTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.parsedContent.displaySubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Field breakdown by content type
                    when (val content = uiState.parsedContent) {
                        is ParsedContent.Url -> {
                            UrlFieldsView(
                                url = content.url,
                                onOpenClick = {
                                    if (confirmUrlsSetting) {
                                        viewModel.showUrlDialog(true)
                                    } else {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(content.url))
                                        context.startActivity(intent)
                                    }
                                }
                            )
                        }
                        is ParsedContent.Wifi -> {
                            WifiFieldsView(wifi = content, context = context)
                        }
                        is ParsedContent.Contact -> {
                            ContactFieldsView(contact = content, context = context)
                        }
                        is ParsedContent.UpiPayment -> {
                            UpiFieldsView(upi = content, context = context)
                        }
                        is ParsedContent.Product -> {
                            ProductFieldsView(product = content, context = context)
                        }
                        is ParsedContent.Email -> {
                            EmailFieldsView(email = content, context = context)
                        }
                        is ParsedContent.Sms -> {
                            SmsFieldsView(sms = content, context = context)
                        }
                        is ParsedContent.Phone -> {
                            PhoneFieldsView(phone = content, context = context)
                        }
                        is ParsedContent.Geo -> {
                            GeoFieldsView(geo = content, context = context)
                        }
                        is ParsedContent.CalendarEvent -> {
                            CalendarFieldsView(cal = content, context = context)
                        }
                        is ParsedContent.Text -> {
                            TextFieldsView(text = content.rawValue)
                        }
                    }
                }
            }

            // Raw Encoded Content Box
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Raw Encoded Payload", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        IconButton(onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Glyph Code", rawValue))
                            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Raw", modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = rawValue,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Primary Action Buttons
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Glyph Code", rawValue))
                        Toast.makeText(context, "Copied payload to clipboard", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Copy Content")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            coroutineScope.launch {
                                try {
                                    val bitmap = BarcodeEncoder.encodeBitmap(rawValue, format)
                                    ExportHelper.shareBitmap(context, bitmap, "glyph_share")
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Share error: ${e.message}", Toast.LENGTH_SHORT).show()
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

                    OutlinedButton(
                        onClick = {
                            navController.navigate(Screen.Customizer.createRoute(rawValue, BarcodeFormat.QR_CODE.name))
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Customize")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            coroutineScope.launch {
                                try {
                                    val bitmap = BarcodeEncoder.encodeBitmap(rawValue, format)
                                    ExportHelper.printBitmap(context, bitmap, "Glyph Code Print")
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Print error: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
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
                            coroutineScope.launch {
                                try {
                                    val bitmap = BarcodeEncoder.encodeBitmap(rawValue, format)
                                    val uri = ExportHelper.saveToGallery(context, bitmap, "glyph_${System.currentTimeMillis()}")
                                    if (uri != null) {
                                        Toast.makeText(context, "Saved image to Gallery", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Save error: ${e.message}", Toast.LENGTH_SHORT).show()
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
                }

                Button(
                    onClick = {
                        navController.navigate(Screen.Scan.route) {
                            popUpTo(Screen.Scan.route) { inclusive = true }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Scan Another Code")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun UrlFieldsView(url: String, onOpenClick: () -> Unit) {
    Column {
        Text("Web URL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Text(url, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(10.dp))
        FilledTonalButton(onClick = onOpenClick) {
            Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Open Website")
        }
    }
}

@Composable
fun WifiFieldsView(wifi: ParsedContent.Wifi, context: Context) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DetailRow("Network SSID", wifi.ssid)
        DetailRow("Security", wifi.encryption.display)
        if (!wifi.password.isNullOrBlank()) {
            DetailRow("Password", wifi.password)
            FilledTonalButton(onClick = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Wi-Fi Password", wifi.password))
                Toast.makeText(context, "Wi-Fi password copied", Toast.LENGTH_SHORT).show()
            }) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy Wi-Fi Password")
            }
        }
    }
}

@Composable
fun ContactFieldsView(contact: ParsedContent.Contact, context: Context) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        DetailRow("Name", contact.name)
        if (contact.phones.isNotEmpty()) DetailRow("Phones", contact.phones.joinToString(", "))
        if (contact.emails.isNotEmpty()) DetailRow("Emails", contact.emails.joinToString(", "))
        if (!contact.organization.isNullOrBlank()) DetailRow("Organization", contact.organization)
        if (contact.addresses.isNotEmpty()) DetailRow("Address", contact.addresses.joinToString(", "))

        Spacer(modifier = Modifier.height(8.dp))
        FilledTonalButton(onClick = {
            val intent = Intent(Intent.ACTION_INSERT).apply {
                type = ContactsContract.Contacts.CONTENT_TYPE
                putExtra(ContactsContract.Intents.Insert.NAME, contact.name)
                if (contact.phones.isNotEmpty()) {
                    putExtra(ContactsContract.Intents.Insert.PHONE, contact.phones.first())
                }
                if (contact.emails.isNotEmpty()) {
                    putExtra(ContactsContract.Intents.Insert.EMAIL, contact.emails.first())
                }
            }
            context.startActivity(intent)
        }) {
            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add to Contacts")
        }
    }
}

@Composable
fun UpiFieldsView(upi: ParsedContent.UpiPayment, context: Context) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        DetailRow("Payee UPI ID", upi.vpa)
        if (!upi.payeeName.isNullOrBlank()) DetailRow("Payee Name", upi.payeeName)
        if (!upi.amount.isNullOrBlank()) DetailRow("Amount", "${upi.currency} ${upi.amount}")
        if (!upi.note.isNullOrBlank()) DetailRow("Transaction Note", upi.note)

        Spacer(modifier = Modifier.height(8.dp))
        FilledTonalButton(onClick = {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(upi.rawValue))
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "No UPI payment app available", Toast.LENGTH_SHORT).show()
            }
        }) {
            Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Pay via UPI App")
        }
    }
}

@Composable
fun ProductFieldsView(product: ParsedContent.Product, context: Context) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DetailRow("Barcode Number", product.rawValue)
        DetailRow("Standard", product.format.displayName)
        DetailRow("Check Digit Status", if (product.checkDigitValid) "Valid (Verified)" else "Invalid Check Digit")

        Spacer(modifier = Modifier.height(8.dp))
        FilledTonalButton(onClick = {
            val searchUrl = "https://www.google.com/search?q=${Uri.encode(product.rawValue)}"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl))
            context.startActivity(intent)
        }) {
            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Search Product Online")
        }
    }
}

@Composable
fun EmailFieldsView(email: ParsedContent.Email, context: Context) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        DetailRow("Recipient", email.to)
        if (!email.subject.isNullOrBlank()) DetailRow("Subject", email.subject)
        if (!email.body.isNullOrBlank()) DetailRow("Body", email.body)

        Spacer(modifier = Modifier.height(8.dp))
        FilledTonalButton(onClick = {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${email.to}"))
            email.subject?.let { intent.putExtra(Intent.EXTRA_SUBJECT, it) }
            email.body?.let { intent.putExtra(Intent.EXTRA_TEXT, it) }
            context.startActivity(intent)
        }) {
            Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Send Email")
        }
    }
}

@Composable
fun SmsFieldsView(sms: ParsedContent.Sms, context: Context) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        DetailRow("Phone", sms.phoneNumber)
        if (!sms.message.isNullOrBlank()) DetailRow("Message", sms.message)

        Spacer(modifier = Modifier.height(8.dp))
        FilledTonalButton(onClick = {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${sms.phoneNumber}")).apply {
                sms.message?.let { putExtra("sms_body", it) }
            }
            context.startActivity(intent)
        }) {
            Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Send SMS")
        }
    }
}

@Composable
fun PhoneFieldsView(phone: ParsedContent.Phone, context: Context) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        DetailRow("Phone Number", phone.phoneNumber)
        Spacer(modifier = Modifier.height(8.dp))
        FilledTonalButton(onClick = {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.phoneNumber}"))
            context.startActivity(intent)
        }) {
            Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Dial Number")
        }
    }
}

@Composable
fun GeoFieldsView(geo: ParsedContent.Geo, context: Context) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        DetailRow("Coordinates", "${geo.latitude}, ${geo.longitude}")
        if (!geo.query.isNullOrBlank()) DetailRow("Query", geo.query)

        Spacer(modifier = Modifier.height(8.dp))
        FilledTonalButton(onClick = {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(geo.rawValue))
            context.startActivity(intent)
        }) {
            Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Open in Maps")
        }
    }
}

@Composable
fun CalendarFieldsView(cal: ParsedContent.CalendarEvent, context: Context) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        DetailRow("Event", cal.title)
        if (!cal.description.isNullOrBlank()) DetailRow("Description", cal.description)
        if (!cal.location.isNullOrBlank()) DetailRow("Location", cal.location)
    }
}

@Composable
fun TextFieldsView(text: String) {
    DetailRow("Content", text)
}

@Composable
fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}
