# Glyph — Professional QR & Barcode Toolkit for Android

> **Precision. Reliability. Privacy. Craftsmanship.**  
> A production-grade, offline-first native Android utility engineered with Swiss modernist design aesthetics, Helvetica typography, and zero-compromise barcode encoding and decoding standards.

---

## 1. Overview

**Glyph** is an all-in-one QR and barcode utility for Android built with Kotlin, Jetpack Compose, Material 3, CameraX, Google ML Kit, and ZXing Core. Designed with a clean, functionalist Swiss aesthetic, Glyph prioritizes data accuracy, scannability, zero-latency local operations, and strict user privacy over superficial gimmicks.

### Core Tenets
- **Offline-First & Local-First**: 100% of encoding, decoding, custom styling, batch processing, and database storage happens directly on the device. No remote servers, no analytics beacons, and no network permissions requested.
- **Independent Round-Trip Verification**: Every customized QR code and linear barcode generated is immediately passed through an independent decode engine before export. If contrast, quiet zones, or logo obstruction impairs scannability, Glyph proactively alerts the user with actionable remediation tips.
- **Helvetica Neo-Grotesque Typography**: Consistent, legibly scaled typographic hierarchy built with high-contrast surfaces, restrained elevations, and functional data density.
- **Zero Placeholder Guarantee**: Every button, setting, format, batch tool, check-digit calculator, and export pipeline is fully implemented and tested.

---

## 2. Technical Stack & Architecture

| Layer | Technology | Purpose |
|---|---|---|
| **Language** | Kotlin 2.0.21 | Type safety, coroutines, reactive Flows |
| **UI Framework** | Jetpack Compose (BOM 2024.10.01) | Declarative UI, Material 3, Edge-to-Edge |
| **Typography** | Helvetica / Neo-Grotesque (`FontFamily.SansSerif`) | High-legibility Swiss modernist design |
| **Camera & Analysis** | CameraX 1.4.0 | Hardware lifecycle-aware viewfinder & image analysis |
| **Live Scanning** | Google ML Kit Barcode Scanning 17.3.0 | Bundled offline model for instant real-time detection |
| **Generation & Verification** | ZXing Core 3.5.3 | BitMatrix generation, SVG vector export, independent round-trip decode |
| **Local Database** | AndroidX Room 2.6.1 + KSP | Persistent reactive record history, collections, and batch sessions |
| **Preferences** | AndroidX DataStore Preferences 1.1.1 | Reactive scan and theme settings |
| **Export & Print** | Android PrintHelper, MediaStore, PDF | Multi-page PDF sheets, ZIP archives, SVG vector files, and native printing |
| **Testing** | JUnit 4, Robolectric 4.14.1 | Automated JVM unit tests with full Android Graphics & Canvas emulation |

---

## 3. Comprehensive Feature Modules

### A. Home Dashboard
- **Central Action Hub**: Quick access to Live Scan, QR Generator, Barcode Generator, Gallery Scan, Clipboard Scan, Batch Scanner, and Batch Generator.
- **Recent Activity**: Displays recent scans and creations with immediate one-tap access.
- **Favorites & Search**: Instant cross-field search across raw values, titles, folders, and formats.

### B. Universal QR Code Generator
Supports structured, standards-compliant encoding for:
1. **Plain Text**: Raw arbitrary text with full UTF-8 Unicode support.
2. **Web & Custom URLs**: Secure URL validation and domain breakdown.
3. **Wi-Fi Networks**: WPA/WPA2/WPA3, WEP, Open networks, and hidden SSID toggle (`WIFI:S:...;T:...;P:...;H:...;;`).
4. **vCard 3.0 & MeCard**: Formatted contact cards with full name, phone, email, organization, address, and notes.
5. **UPI Payments**: Verified UPI URL queries (`upi://pay?pa=...&pn=...&am=...&cu=INR&tn=...`) with currency and transaction note support.
6. **Calendar Events (iCal / VEVENT)**: Timezone-aware date/time handling, title, location, description, and timestamps.
7. **Email Messages**: Standard `mailto:` and `MATMSG:` with recipient, subject, and body.
8. **SMS & Phone**: `smsto:` and `tel:` formatting.
9. **Geographic Coordinates**: `geo:latitude,longitude` with map launcher queries.

### C. Advanced QR Customization Studio
- **Palette Controls**: Foreground, background, and eye colors with dynamic contrast verification.
- **Module & Eye Shaping**: Square, Rounded, and Dots module styles with distinct outer and inner eye styles.
- **Center Logo Ingestion**: Safe logo placement with configurable size and automatic quiet padding.
- **Live Round-Trip Decodability Banner**: Real-time decode verification using an independent decoder. Alerts if contrast is insufficient or if a logo obscures too much of the Reed-Solomon data capacity.
- **Custom Captions & Borders**: Clean Helvetica labels positioned neatly above or below the matrix.

### D. Universal Barcode Generator & Verifier
Full support for 1D and 2D symbologies with format-specific validation and Modulo-10 check-digit calculations:
- **Retail & EAN/UPC**: EAN-13, EAN-8, UPC-A, UPC-E (with strict check-digit verification and calculation).
- **Industrial & Logistics**: Code 128 (ASCII 128), Code 39 (alphanumeric + symbol validation), Code 93, Codabar, ITF (Interleaved 2 of 5, even-length numeric).
- **2D Symbologies**: QR Code, Data Matrix, Aztec, PDF417.
- **Output Customization**: Barcode height, width, quiet zones, show/hide human-readable text, and custom font scaling.

### E. Professional Live Scanner
- **CameraX + ML Kit**: Hardware-accelerated viewfinder with `KEEP_ONLY_LATEST` backpressure strategy to eliminate latency.
- **Smart Viewfinder**: Animated Swiss scanning reticle, pinch-to-zoom, tap-to-focus, flashlight toggle, and front/rear lens switching.
- **Intelligent Feedback**: Optional sound tone and haptic vibration upon successful decode.
- **Single vs. Batch Scan**: Switch between immediate single-code inspection and high-speed continuous batch scanning with duplicate suppression.

### F. Scan from Image & System Clipboard
- **Photo Picker & Storage**: Pick any image or screenshot from the device gallery.
- **System Intent Filter**: Accepts shared images directly via Android Sharesheet (`android.intent.action.SEND` with `image/*`).
- **Decoder Fallback Pipeline**: Attempts ML Kit first, falling back to ZXing LuminanceSource image decoding to maximize decode rates on difficult codes.

### G. Intelligent Result Screen & Security Guardrails
- **Untrusted Input Protection**: Does **not** automatically execute URLs or open external apps.
- **Security Confirmation**: Highlights destination URLs, reveals redirect domains, and prompts the user before launching external browsers.
- **Format-Specific Detail Cards**: Tailored view layouts for Wi-Fi networks (with password reveal/copy), vCard contacts, UPI payments, calendar events, and raw barcodes.
- **Direct Actions**: Copy raw/formatted, share payload, save to library, customize as QR, print, or export.

### H. Batch Processing Engines
- **Batch Generator**: Bulk generate dozens of barcodes or QR codes from multi-line text or CSV inputs. Export everything as a ZIP archive (individual PNGs + CSV manifest) or as a multi-up printable PDF sheet.
- **Batch Scanner**: Rapid continuous scanning session counter with duplicate suppression, session history, and CSV export.

### I. Local Code Library & Organization
- **Smart Filtering**: Filter by Scans, Creations, Favorites, or Custom Folders (Personal, Work, Business, Payments, Wi-Fi, Retail).
- **Full History Search**: Instant real-time search across raw text, format names, and custom notes.
- **Backup & Restore**: Export complete database to a clean, human-readable JSON backup file; import and restore without data loss.
- **Complete Privacy Purge**: Single-tap "Delete All Data" option with confirmation.

### J. Advanced Utilities & Developer Tools
- **Barcode Check-Digit Calculator**: Interactive Modulo-10 checksum calculator with full step-by-step arithmetic breakdown (odds sum, evens sum, weighted multiples, and final check digit).
- **Symbology Handbook**: Complete technical reference for all 13 supported barcode symbologies (character sets, density, structure, and real-world applications).
- **QR Error Correction Guide**: In-depth explanation of Reed-Solomon recovery thresholds (Level L: 7%, Level M: 15%, Level Q: 25%, Level H: 30%) and design rules for custom logos.

---

## 4. Barcode Symbology Support Matrix

| Symbology | Format Type | Generation | Live & Image Scan | Check-Digit Validation | Round-Trip Verified |
|---|---|:---:|:---:|:---:|:---:|
| **QR Code** | 2D Matrix | Yes | Yes | Reed-Solomon | Yes (100%) |
| **Data Matrix** | 2D Matrix | Yes | Yes | Reed-Solomon | Yes (100%) |
| **Aztec** | 2D Matrix | Yes | Yes | Reed-Solomon | Yes (100%) |
| **PDF417** | 2D Stacked | Yes | Yes | Reed-Solomon | Yes (100%) |
| **EAN-13** | 1D Retail | Yes | Yes | Modulo-10 Weight 3 | Yes (100%) |
| **EAN-8** | 1D Retail | Yes | Yes | Modulo-10 Weight 3 | Yes (100%) |
| **UPC-A** | 1D Retail | Yes | Yes | Modulo-10 Weight 3 | Yes (100%) |
| **UPC-E** | 1D Retail | Yes | Yes | Zero-Suppressed Mod-10 | Yes (100%) |
| **Code 128** | 1D High Density | Yes | Yes | Modulo-103 | Yes (100%) |
| **Code 39** | 1D Industrial | Yes | Yes | Character Set Check | Yes (100%) |
| **Code 93** | 1D Industrial | Yes | Yes | Modulo-47 (C & K) | Yes (100%) |
| **Codabar** | 1D Libraries/Blood | Yes | Yes | Start/Stop (A,B,C,D) | Yes (100%) |
| **ITF (Interleaved 2 of 5)**| 1D Shipping | Yes | Yes | Even-Length Mod-10 | Yes (100%) |

---

## 5. Privacy & Security Architecture

Glyph is engineered from the ground up as a zero-trust, private utility:
- **No Internet Permission**: The `android.permission.INTERNET` permission is deliberately omitted from `AndroidManifest.xml` for core builds. The application cannot transmit data over the network even if compromised.
- **Hardware Permissions**: Only `CAMERA` is requested, and only when the user explicitly navigates to the live scanner or taps a camera action. Clear educational rationales are presented before system permission dialogs.
- **Scoped Storage & File Sharing**: Files are exported using Android's modern Scoped Storage `MediaStore` APIs and shared via secure `androidx.core.content.FileProvider` content URIs with temporary read grants.
- **No Analytics / No Crash Reporting**: Zero third-party telemetry, trackers, or behavioral analytics SDKs are embedded.

---

## 6. Build & Installation Instructions

### Prerequisites
- **JDK**: OpenJDK 21 (e.g. Microsoft OpenJDK 21 at `C:\Program Files\Android\openjdk\jdk-21.0.8`)
- **Android SDK**: API 35 (`C:\Users\vishwa\AppData\Local\Android\Sdk`)
- **Gradle**: 8.10.2 (via Gradle wrapper or `run_gradle.cmd`)

### Build Commands
To compile the debug APK:
```bash
.\run_gradle.cmd :app:assembleDebug
```
The output APK will be placed at:
```
e:\Glyph\app\build\outputs\apk\debug\app-debug.apk
```

### Running Automated Tests
To run all unit tests and Robolectric round-trip verification tests:
```bash
.\run_gradle.cmd :app:testDebugUnitTest
```
Test results and HTML reports will be generated at:
```
e:\Glyph\app\build\reports\tests\testDebugUnitTest\index.html
```

---

## 7. Project Structure

```
e:\Glyph
├── app
│   ├── build.gradle.kts                 # Application build config (SDK 35, Java 21, Compose)
│   └── src
│       ├── main
│       │   ├── AndroidManifest.xml      # Scoped permissions, FileProvider, Send Intent
│       │   ├── java/com/glyph/qr
│       │   │   ├── GlyphApp.kt          # Application singleton
│       │   │   ├── MainActivity.kt      # Main Activity with edge-to-edge Compose
│       │   │   ├── core
│       │   │   │   ├── batch            # BatchEngine (ZIP/PDF multi-record generators)
│       │   │   │   ├── decoder          # ImageBarcodeDecoder (ML Kit + ZXing fallback)
│       │   │   │   ├── encoder          # BarcodeEncoder (BitMatrix, SVG, Styled QR, Round-trip)
│       │   │   │   ├── export           # ExportHelper (MediaStore, Sharesheet, PrintHelper)
│       │   │   │   ├── model            # BarcodeFormat, ParsedContent, QrStyleOptions
│       │   │   │   ├── parser           # ContentParser (Wi-Fi, vCard, UPI, iCal, URL, Retail)
│       │   │   │   └── validator        # BarcodeValidator (Modulo-10, Code 39, ITF rules)
│       │   │   ├── data
│       │   │   │   ├── db               # Room DB, Entities, DAOs, Converters
│       │   │   │   ├── preferences      # DataStore UserPreferencesRepository
│       │   │   │   └── repository       # GlyphRepository (Flow queries, JSON Backup/Restore)
│       │   │   └── ui
│       │   │       ├── batch            # BatchScreen (bulk generation, ZIP/PDF export)
│       │   │       ├── create           # GeneratorScreen & CustomizationStudioScreen
│       │   │       ├── home             # HomeScreen & HomeViewModel
│       │   │       ├── library          # LibraryScreen & LibraryViewModel
│       │   │       ├── navigation       # MainScaffold & NavRoutes
│       │   │       ├── result           # ResultScreen & ResultViewModel (Security guardrails)
│       │   │       ├── scanner          # ScannerScreen, CameraScanAnalyzer, FeedbackHelper
│       │   │       ├── settings         # SettingsScreen & Privacy Policy declaration
│       │   │       ├── theme            # Color, Type (Helvetica), Theme
│       │   │       └── utilities        # Check-digit calculator, Symbology handbook
│       │   └── res                      # XML configurations, icons, FileProvider paths
│       └── test/java/com/glyph/qr       # Unit and Robolectric round-trip test suites
│           ├── BarcodeValidatorTest.kt  # Checksum & validation unit tests
│           ├── ContentParserTest.kt     # Payload parsing unit tests
│           ├── PayloadEncodersTest.kt   # Formatting & URI encoding tests
│           └── RoundTripBarcodeTest.kt  # End-to-end generate + decode tests
├── gradle
│   └── libs.versions.toml               # Dependency version catalog
├── build.gradle.kts                     # Top-level Gradle script
├── settings.gradle.kts                  # Project settings
└── run_gradle.cmd                       # Configured Gradle wrapper runner
```
