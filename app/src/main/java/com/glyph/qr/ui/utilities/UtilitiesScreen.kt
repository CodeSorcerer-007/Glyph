package com.glyph.qr.ui.utilities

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.core.validator.BarcodeValidator
import com.glyph.qr.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtilitiesScreen(navController: NavController) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Check Digit Tool", "Format Handbook", "QR Recovery Guide")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Utilities & Reference", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            when (selectedTab) {
                0 -> CheckDigitCalculatorTab(navController = navController)
                1 -> BarcodeHandbookTab()
                2 -> QrRecoveryGuideTab()
            }
        }
    }
}

@Composable
fun CheckDigitCalculatorTab(navController: NavController) {
    var selectedFormat by remember { mutableStateOf(BarcodeFormat.EAN_13) }
    var inputDigits by remember { mutableStateOf("400638133393") }
    var calculationResult by remember { mutableStateOf<String?>(null) }
    var calculationSteps by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Calculate and verify modulo-10 check digits for standard retail packaging.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val supported = listOf(BarcodeFormat.EAN_13, BarcodeFormat.EAN_8, BarcodeFormat.UPC_A)
            supported.forEach { fmt ->
                FilterChip(
                    selected = selectedFormat == fmt,
                    onClick = {
                        selectedFormat = fmt
                        inputDigits = when (fmt) {
                            BarcodeFormat.EAN_13 -> "400638133393"
                            BarcodeFormat.EAN_8 -> "9638507"
                            BarcodeFormat.UPC_A -> "01234567890"
                            else -> ""
                        }
                        calculationResult = null
                        calculationSteps = null
                    },
                    label = { Text(fmt.displayName) }
                )
            }
        }

        OutlinedTextField(
            value = inputDigits,
            onValueChange = { inputDigits = it },
            label = {
                Text(
                    when (selectedFormat) {
                        BarcodeFormat.EAN_13 -> "12 payload digits for EAN-13"
                        BarcodeFormat.EAN_8 -> "7 payload digits for EAN-8"
                        BarcodeFormat.UPC_A -> "11 payload digits for UPC-A"
                        else -> "Digits"
                    }
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Button(
            onClick = {
                val clean = inputDigits.trim()
                when (selectedFormat) {
                    BarcodeFormat.EAN_13 -> {
                        if (clean.length == 12 && clean.all { it.isDigit() }) {
                            val cd = BarcodeValidator.calculateEan13CheckDigit(clean)
                            calculationResult = "Check Digit: $cd -> Full Code: $clean$cd"
                            calculationSteps = "Algorithm: Modulo 10 (Weight 1 for even index, 3 for odd index). Remainder subtracted from 10."
                        } else {
                            calculationResult = "Error: EAN-13 requires exactly 12 numeric digits."
                            calculationSteps = null
                        }
                    }
                    BarcodeFormat.EAN_8 -> {
                        if (clean.length == 7 && clean.all { it.isDigit() }) {
                            val cd = BarcodeValidator.calculateEan8CheckDigit(clean)
                            calculationResult = "Check Digit: $cd -> Full Code: $clean$cd"
                            calculationSteps = "Algorithm: Modulo 10 (Weight 3 for even index, 1 for odd index). Remainder subtracted from 10."
                        } else {
                            calculationResult = "Error: EAN-8 requires exactly 7 numeric digits."
                            calculationSteps = null
                        }
                    }
                    BarcodeFormat.UPC_A -> {
                        if (clean.length == 11 && clean.all { it.isDigit() }) {
                            val cd = BarcodeValidator.calculateUpcACheckDigit(clean)
                            calculationResult = "Check Digit: $cd -> Full Code: $clean$cd"
                            calculationSteps = "Algorithm: Modulo 10 (Weight 3 for odd positions, 1 for even positions)."
                        } else {
                            calculationResult = "Error: UPC-A requires exactly 11 numeric digits."
                            calculationSteps = null
                        }
                    }
                    else -> {}
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Calculate, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Compute Check Digit")
        }

        if (calculationResult != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = calculationResult!!,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (calculationSteps != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = calculationSteps!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BarcodeHandbookTab() {
    val scrollState = rememberScrollState()
    val specs = listOf(
        "QR Code" to "ISO/IEC 18004 2D matrix symbology capable of encoding up to 7,089 numeric or 4,296 alphanumeric characters with 4 levels of Reed-Solomon error correction.",
        "Data Matrix" to "Two-dimensional matrix consisting of black and white square modules arranged in either a square or rectangular pattern. Widely used for aerospace, defense, and electronics marking.",
        "Aztec Code" to "High-density 2D matrix with a central square bullseye finder pattern. Space-efficient because it does not require a surrounding quiet zone.",
        "PDF417" to "Stacked linear 2D barcode format used extensively in transportation, airline boarding passes, logistics, and state IDs.",
        "EAN-13" to "13-digit retail barcode standard used worldwide for consumer items at point of sale, with a mandatory Modulo-10 checksum digit.",
        "UPC-A" to "12-digit point-of-sale barcode format predominant in North America, consisting of 11 data digits and 1 check digit.",
        "Code 128" to "High-density, variable-length linear barcode encoding all 128 ASCII characters. The enterprise standard for shipping labels and GS1-128 logistics.",
        "Code 39" to "Discrete, self-checking variable-length symbology encoding 43 alphanumeric characters. Widely adopted in automotive and military logistics.",
        "ITF (Interleaved 2 of 5)" to "Continuous two-width barcode symbology encoding pairs of digits. Commonly used for marking outer corrugated packaging boxes."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        specs.forEach { (name, desc) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun QrRecoveryGuideTab() {
    val scrollState = rememberScrollState()
    val levels = listOf(
        "Level L (Low)" to "Recovers ~7% of lost data. Maximizes module density for small physical footprint when codes are digitally rendered on screens.",
        "Level M (Medium)" to "Recovers ~15% of lost data. Standard default for general business and retail use without decorative logos.",
        "Level Q (Quartile)" to "Recovers ~25% of lost data. Ideal for industrial outdoor labels exposed to minor scratches, scuffs, or harsh lighting.",
        "Level H (High)" to "Recovers ~30% of lost data. Essential when inserting custom company logos or brand avatars into the center of the QR matrix."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Reed-Solomon Error Correction enables QR codes to remain completely readable even when damaged, dirtied, or partially obscured by a brand logo.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        levels.forEach { (lvl, exp) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(lvl, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(exp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
