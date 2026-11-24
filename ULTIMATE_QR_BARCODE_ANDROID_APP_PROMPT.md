# PROJECT: THE ULTIMATE QR & BARCODE TOOLKIT
## Production-grade native Android application — complete implementation brief

Act as a world-class Android engineer, software architect, barcode technology specialist, security engineer, and product designer.

Your task is to design, develop, test, and deliver an exceptional native Android application for creating, scanning, decoding, managing, customizing, and sharing QR codes and barcodes.

This is not a basic QR scanner.

The goal is to create an all-in-one QR and barcode utility that is substantially more capable than ordinary QR apps, while remaining fast, intuitive, reliable, private, and genuinely useful.

The application must prioritize **FUNCTIONALITY, ACCURACY, RELIABILITY, and USER EXPERIENCE** over flashy visuals or unnecessary features.

Every feature must be implemented properly. Never create fake buttons, placeholder functionality, simulated results, or UI elements that do nothing.

Do not merely generate a project scaffold or a development plan. Build the complete working application.

---

# 1. NON-NEGOTIABLE DEVELOPMENT PRINCIPLES

1. Build a genuinely native Android application.
2. Use Kotlin as the primary programming language.
3. Use Jetpack Compose for the UI.
4. Use Material 3 as the foundation, with a custom premium design system.
5. Use CameraX for camera access and real-time image analysis.
6. Use Google ML Kit Barcode Scanning or another properly justified, proven scanning engine.
7. Use a reliable barcode-generation engine with verified encoding support.
8. Use Room for persistent local data.
9. Use Kotlin Coroutines and Flow for asynchronous operations and reactive state.
10. Use DataStore for application preferences.
11. Follow a clean, modular, maintainable architecture.
12. Use current stable Android development tools and compatible dependency versions at implementation time.
13. Design primarily for offline operation.
14. Never transmit scanned content, generated content, or user history to external servers without explicit user consent.
15. Do not compromise data accuracy for visual presentation.

Target the latest stable Android SDK available during development. Use a sensible minimum SDK, preferably API 26 or higher unless a technical dependency requires otherwise.

The app should adapt properly to different screen sizes, densities, Android versions, and camera hardware.

# 2. COMPLETE APPLICATION FEATURE SET

The application must contain the following functional modules.

## A. HOME DASHBOARD

Create a polished utility-focused home screen.

Include:

- Scan QR / Barcode.
- Create QR Code.
- Create Barcode.
- Scan from Image.
- Scan from Clipboard.
- Batch Scan.
- Batch Generate.
- Recent Scans.
- Recent Creations.
- Favorites.
- History.
- Quick-access templates.
- Search across saved codes and history.

The dashboard must make the primary actions immediately accessible.

Include useful recent activity without cluttering the screen.

The application must open quickly and should not require an account, login, subscription, or internet connection for its core functionality.

## B. UNIVERSAL QR CODE GENERATOR

Create a comprehensive QR code generator.

Support these QR content types:

### Basic content
- Plain text.
- Website URLs.
- Custom URLs.
- Email addresses.
- Phone numbers.
- SMS messages.
- Telephone call links.
- Geographic coordinates and map links.

### Personal information
- vCard contact information.
- MECARD contact information.
- Name and organization.
- Phone number.
- Email.
- Website.
- Physical address.
- Contact notes.

### Connectivity
- Wi-Fi network QR codes.
- SSID.
- Password.
- Security type: WPA/WPA2/WPA3 where the supported payload format permits.
- Open networks.
- Hidden network option where supported.

Clearly explain any interoperability restrictions in Wi-Fi QR payloads.

### Communication
- Email QR codes with recipient, subject, and body.
- SMS QR codes with number and predefined message.
- Phone QR codes.
- Messaging application links.

### Calendar and location
- Calendar event QR codes.
- Event title.
- Description.
- Start and end time.
- Location.
- Timezone-aware date handling.
- Location QR codes.

### Business and professional
- Business profile.
- Company details.
- Social media profile URLs.
- Website links.
- App download links.
- Product information.
- Custom landing-page links.

### Payment QR codes
- Support validated UPI payment QR payload creation where technically appropriate.
- Include payee UPI ID, payee name, amount, currency, and transaction note.
- Validate required fields.
- Provide an accurate preview of the encoded payload.
- Preserve correct URL encoding.
- Clearly distinguish static payment QR codes from payment confirmation.

Never claim that a payment has been made or verified merely because a payment QR code was generated.

## C. ADVANCED QR CUSTOMIZATION STUDIO

Create a complete QR design and customization interface.

Features:

- Foreground color selection.
- Background color selection.
- Custom color picker.
- Transparent background export when supported.
- Multiple pixel/module styles where technically supported.
- Different corner and eye styles.
- Error correction settings: L, M, Q, H.
- QR size control.
- Margin and quiet-zone control.
- Background customization.
- Gradient options only when supported and still reliably scannable.
- Center logo insertion.
- Image import for logo placement.
- Logo size control.
- Logo positioning.
- Logo background and padding options.
- Text caption below or above the QR code.
- Border options.
- Preview at different sizes.
- Real-time preview.

### Critical QR reliability rules

Customization must never silently compromise scan reliability.

Implement:
- Contrast verification.
- Quiet-zone preservation.
- Minimum module-size checks.
- Error correction compatibility.
- Logo obstruction warnings.
- Color combinations that maintain sufficient contrast.
- Validation of the finished customized QR code.

Automatically test the generated output by decoding it with an independent decoder.

When a customized code cannot be reliably decoded, display a clear warning and suggest corrections.

Never label a customized code as verified merely because the image was successfully rendered.

## D. UNIVERSAL BARCODE GENERATOR

Support the following formats wherever reliable encoding libraries permit.

### Linear 1D barcodes
- Code 128.
- Code 39.
- Code 93.
- Codabar.
- EAN-8.
- EAN-13.
- UPC-A.
- UPC-E.
- ITF / Interleaved 2 of 5.

### 2D barcodes
- QR Code.
- Data Matrix.
- Aztec.
- PDF417.

### Advanced business and retail encoding
- GS1-128.
- GS1 DataMatrix.
- GS1-compatible QR payloads where supported.

Do not claim GS1 compliance unless the implementation correctly handles the required encoding rules, application identifiers, separators, and relevant standards.

### Barcode generator capabilities

- Manual data entry.
- Format selection.
- Automatic format detection where appropriate.
- Input validation.
- Check-digit calculation where applicable.
- Check-digit verification.
- Barcode width and height adjustment.
- Image resolution control.
- Foreground and background colors.
- Human-readable text display.
- Font size and positioning.
- Margin adjustment.
- Preview.
- PNG export.
- SVG export when supported.
- PDF export.
- Printing.

### Important validation requirements

Implement proper format-specific validation.

For example:
- EAN-13 must correctly handle its check digit.
- EAN-8 must correctly handle its check digit.
- UPC-A must correctly handle its check digit.
- UPC-E must follow its actual compression and check-digit rules.
- Code 39 must reject unsupported characters.
- Code 128 must correctly encode its supported character sets.
- ITF must enforce the selected encoding library's valid input rules.

Never silently modify user-entered data.

Preserve leading zeroes in all barcode values.

Explain validation errors clearly.

## E. PROFESSIONAL LIVE SCANNER

The scanner is one of the application's most important components.

Build a highly reliable real-time QR and barcode scanner.

### Scanning capabilities

- Live camera scanning.
- QR code detection.
- 1D barcode detection.
- 2D barcode detection.
- Automatic format recognition.
- Multiple barcode detection within one frame, within engine limitations.
- Continuous scanning mode.
- Single-scan mode.
- Batch scanning.
- Duplicate detection.
- Scan history integration.
- Scanning from front and rear cameras where supported.

### Scanner controls

- Flashlight toggle.
- Camera switching.
- Zoom controls.
- Pinch-to-zoom.
- Tap-to-focus.
- Autofocus.
- Auto exposure where supported.
- Scan-area guide.
- Haptic feedback.
- Sound feedback.
- Pause and resume.
- Freeze-frame mode.
- Manual capture option.

### Advanced scanning intelligence

- Automatically detect difficult-to-read codes where supported.
- Provide useful scanning guidance.
- Suggest moving closer when a code is too small.
- Suggest enabling flash in low-light conditions.
- Use supported zoom suggestions.
- Handle rotated barcodes.
- Handle different orientations.
- Avoid duplicate scan results caused by consecutive camera frames.
- Provide an appropriate result when multiple codes are detected.
- Allow selecting an individual result from a multi-code scan.

### Scanning performance

Use appropriate CameraX image-analysis settings.

Avoid processing unnecessary frames.

Use a backpressure strategy appropriate for real-time scanning, such as KEEP_ONLY_LATEST.

Ensure every camera image proxy is closed correctly, even when processing fails.

Manage scanner lifecycle and resources properly.

Do not block the main thread.

Never sacrifice scanning accuracy just to display an impressive scanning animation.

## F. SCAN FROM IMAGE

Allow users to decode codes from existing images.

Support:

- Gallery image selection.
- Android Photo Picker.
- Image file import.
- Shared images from other applications.
- Screenshots.
- Photos containing QR codes.
- Photos containing barcodes.

Decode the image locally wherever possible.

Support image rotation and orientation metadata.

Handle high-resolution images efficiently.

Provide useful errors when:
- No code is found.
- The image is unsupported.
- The code is too damaged.
- The image is too blurry.
- The selected format cannot be decoded.

Allow users to crop an image and retry scanning.

Allow scanning multiple codes from one image within the decoder's limitations.

## G. INTELLIGENT SCAN RESULT SCREEN

After scanning, present a structured result.

Display:

- Decoded content.
- Code format.
- Raw encoded value.
- Parsed content type.
- Timestamp.
- Scan source.
- Available structured fields.

For example, for a Wi-Fi QR code, display:
- Network name.
- Security type.
- Password only when present.
- Copy credentials option.

For a contact QR:
- Contact name.
- Phone.
- Email.
- Organization.
- Address.

For a URL:
- Full URL.
- Domain.
- URL copy action.
- Browser opening action.

For a product barcode:
- Original barcode number.
- Format.
- Check-digit validity where applicable.

### Result actions

- Copy.
- Share.
- Save.
- Add to favorites.
- Generate a new QR from the result.
- Export.
- Open in appropriate application.
- Search online where appropriate.
- Scan another code.

### Security

Never automatically open a URL or execute an action immediately after scanning.

Require user interaction before:
- Opening a website.
- Dialing a number.
- Sending an SMS.
- Sending an email.
- Connecting to a Wi-Fi network.
- Adding a contact.
- Creating a calendar event.
- Opening an application link.

Treat scanned content as untrusted input.

Display potentially suspicious URL destinations clearly.

Do not execute arbitrary URI schemes or commands.

## H. PRODUCT BARCODE INFORMATION

Create a dedicated product barcode information section.

When users scan retail barcodes:

- Display the decoded number.
- Identify the barcode standard.
- Validate its format.
- Preserve the original barcode value.
- Offer copy and share actions.
- Optionally look up product information through an external data provider.

External product lookups must be optional.

Do not fabricate product names, prices, manufacturers, or product images.

When product information is unavailable, clearly display that the barcode was decoded but product information could not be retrieved.

Never present a raw barcode number as verified product identification.

## I. BATCH GENERATION

Create a powerful bulk QR and barcode generation tool.

Users should be able to:

- Enter multiple values.
- Paste multiple lines.
- Import CSV files.
- Import supported text files.
- Select the barcode format.
- Select a generation template.
- Apply common styling.
- Generate multiple codes.
- Preview individual codes.
- Edit individual entries.
- Remove invalid entries.
- Identify failed records.
- Export all generated codes.

### Batch export

Support:
- ZIP containing individual PNG files.
- ZIP containing SVG files where supported.
- PDF sheets.
- CSV containing original values and corresponding filenames.
- Printable layouts.

Use sensible filenames and preserve the original input data.

Show a generation summary:
- Total records.
- Successful records.
- Failed records.
- Invalid entries.

Never silently skip failed records.

## J. BATCH SCANNING

Allow users to scan multiple codes during a single scanning session.

Features:
- Continuous scanning.
- Automatic collection of unique results.
- Duplicate suppression.
- Scan counter.
- Pause and resume.
- Export results.
- Copy all results.
- Delete selected results.
- Save session.
- Session history.
- CSV export.

Do not repeatedly save identical results unless the user explicitly chooses to keep duplicates.

## K. HISTORY AND CODE MANAGEMENT

Create a comprehensive local code library.

Separate:
- Scanned QR codes.
- Scanned barcodes.
- Generated QR codes.
- Generated barcodes.
- Batch sessions.
- Favorites.

Features:
- Search.
- Sort.
- Filter by format.
- Filter by date.
- Filter by content type.
- Filter by source.
- Favorites.
- Tags.
- Custom collections.
- Rename.
- Edit generated code details.
- Duplicate.
- Delete.
- Multi-select.
- Bulk export.
- Share.
- Copy.
- Re-generate.
- View original image where available.

History must persist across application restarts.

Provide an option to delete all history.

Provide an option to export and import user-owned application data.

Never store sensitive content in analytics or crash-reporting payloads.

## L. SAVED CODE LIBRARY

Create a dedicated collection system.

Users should be able to organize generated codes into folders such as:

- Personal.
- Business.
- Work.
- Payments.
- Products.
- Wi-Fi.
- Events.
- Other custom folders.

Allow:
- Folder creation.
- Renaming.
- Reordering.
- Moving codes.
- Copying codes.
- Bulk deletion.
- Folder export.

Use a consistent data model that makes saved entries easy to retrieve.

## M. EXPORT AND SHARING

Support export in appropriate formats.

### Image formats
- PNG.
- SVG where properly supported.

### Document formats
- PDF.
- Printable PDF sheets.
- ZIP archives for batch exports.
- CSV exports.
- JSON backup and restore.

### Sharing
- Android Sharesheet.
- Other applications.
- Email attachments.
- Messaging applications.
- Save to device.
- Android document picker.

Use scoped storage and Android's supported file-sharing mechanisms.

Do not request broad storage permissions unnecessarily.

Ensure exported files are not corrupted and contain the correct encoded data.

## N. PRINTING

Add professional printing functionality.

Allow users to:

- Print a single QR code.
- Print a single barcode.
- Print multiple codes on one sheet.
- Customize page size where supported.
- Select paper orientation.
- Adjust margins.
- Add optional labels.
- Preview before printing.

Use the Android printing framework.

Ensure printed codes maintain sufficient physical dimensions, contrast, and quiet zones.

## O. ADVANCED UTILITY FEATURES

Include these useful additional tools:

1. Text-to-QR converter.
2. URL-to-QR converter.
3. Wi-Fi QR generator.
4. Contact QR generator.
5. QR code decoder.
6. Barcode decoder.
7. QR image optimizer.
8. Barcode image export utility.
9. Clipboard QR generator.
10. Clipboard barcode decoder where applicable.
11. QR code comparison tool.
12. Image-based code detector.
13. QR content editor for saved generated codes.
14. QR readability validation.
15. Barcode check-digit calculator.
16. Supported barcode format reference.
17. QR error correction reference.
18. Bulk code filename generator.

Every additional tool must perform an actual operation.

Do not add features merely to increase the feature count.

---

# 3. PREMIUM USER EXPERIENCE AND DESIGN

The app should look and feel like a premium, professional Android utility.

The design philosophy:

- Minimal.
- Precise.
- Sophisticated.
- Functional.
- Clean.
- Fast.
- Consistent.
- Native.
- Purpose-built.

Avoid:
- Generic AI-generated interfaces.
- Excessive gradients.
- Unnecessary glow.
- Excessive glassmorphism.
- Oversized decorative illustrations.
- Unnecessary animations.
- Cluttered dashboards.
- Excessive nested cards.
- Fake visualizations.
- Unusable tiny controls.

### Visual direction

Use a premium neutral color system.

Suggested direction:
- Deep charcoal / near-black surfaces for dark mode.
- Warm off-white surfaces for light mode.
- Carefully selected accent color.
- Strong typography hierarchy.
- Clear dividers.
- Restrained elevation.
- Consistent iconography.
- Excellent spacing.

Use a refined Android-native design language with carefully customized Material 3 components.

Support:
- Light theme.
- Dark theme.
- Follow-system theme.
- Dynamic colors where appropriate.
- Edge-to-edge layouts.
- System navigation and status bar adaptation.
- Android accessibility settings.
- Responsive layouts.

### Main navigation

Use a carefully considered navigation structure, such as:

1. Home.
2. Create.
3. Scan.
4. Library.
5. Settings.

The primary scan action should always be easy to reach.

Do not sacrifice navigation clarity for visual experimentation.

### Animations

Use subtle, purposeful transitions.

Examples:
- Scanner activation.
- Successful detection.
- Navigation transitions.
- QR preview updates.
- Export confirmation.
- Loading states.

Animations must never interfere with camera performance or user interaction.

### Accessibility

Implement:
- Screen reader labels.
- Semantic descriptions.
- Proper touch target sizes.
- Sufficient color contrast.
- Dynamic font scaling.
- Keyboard navigation where applicable.
- Meaningful validation messages.
- Non-color-only error indicators.

---

# 4. PRIVACY AND SECURITY ARCHITECTURE

The application should be local-first and privacy-respecting.

Requirements:

- No mandatory account.
- No mandatory registration.
- No mandatory cloud service.
- No advertising SDK.
- No unnecessary tracking.
- No unnecessary analytics.
- No automatic uploading of scan history.
- No transmission of Wi-Fi passwords.
- No transmission of payment QR data.
- No transmission of personal contact information.
- No unnecessary network permission.

Camera access must only be requested when scanning functionality is used.

Explain why the permission is required.

Handle permission denial gracefully.

Provide a privacy screen explaining how information is processed and stored.

Store application data locally.

Use secure storage where appropriate for sensitive saved content.

Avoid logging raw scanned values or sensitive payloads.

Provide a complete history deletion function.

Ensure exported files and temporary images are managed safely.

---

# 5. TECHNICAL ARCHITECTURE

Use a maintainable architecture, preferably:

- Presentation layer.
- Domain layer.
- Data layer.

Use a modular organization where it provides real value.

Suggested modules or feature packages:

- core.
- scanner.
- qr-generator.
- barcode-generator.
- image-decoder.
- history.
- library.
- batch-tools.
- export.
- settings.
- security.

### Scanner engine

Evaluate Google ML Kit Barcode Scanning for on-device QR and barcode recognition.

Choose the bundled model when offline availability immediately after installation is a priority, accounting for the additional application size.

Use CameraX for camera integration and image analysis.

Handle:
- Image rotation.
- Camera lifecycle.
- Image proxy cleanup.
- Backpressure.
- Camera permission.
- Flashlight capability.
- Zoom capability.
- Focus.
- Processing errors.
- Camera unavailable states.

### Generation engine

Select a proven, appropriately maintained encoding library.

Verify:
- License compatibility.
- Supported formats.
- Checksum handling.
- Unicode handling.
- Error correction support.
- SVG output correctness.
- Pixel rendering.
- Memory requirements.

Do not assume a scanning library also supports generating every barcode format.

Keep generation and scanning implementations logically separate.

### Database

Use Room to persist:

- Scan history.
- Generated codes.
- Metadata.
- Favorites.
- Collections.
- Tags.
- Batch sessions.
- User preferences where appropriate.

Use proper database migrations.

Never destroy existing user data during an application update.

### State management

Use:
- ViewModel.
- StateFlow.
- Coroutines.
- Immutable UI state.
- Proper loading, success, empty, and error states.

Avoid business logic inside composables.

### Dependency management

Use a version catalog.

Avoid duplicate and unnecessary libraries.

Verify dependency compatibility before integration.

Do not use abandoned or unsupported dependencies without a documented justification.

---

# 6. ERROR HANDLING AND RELIABILITY

This is a critical requirement.

The app must behave predictably under abnormal conditions.

Handle:

- Empty input.
- Invalid input.
- Extremely long content.
- Unsupported characters.
- Malformed URLs.
- Invalid Wi-Fi credentials.
- Unsupported barcode values.
- Invalid checksums.
- Missing images.
- Corrupted images.
- Camera unavailable.
- Camera permission denied.
- Low memory.
- Export failure.
- Storage failure.
- Database errors.
- Interrupted batch generation.
- Interrupted scanning.
- Application backgrounding.
- Screen rotation.
- Process recreation.
- Invalid imported files.
- Duplicate records.
- Unsupported barcode formats.

For every failure:

1. Detect the actual error.
2. Avoid application crashes.
3. Preserve user input when possible.
4. Display a clear message.
5. Offer a sensible recovery action.
6. Record technical diagnostic information without exposing sensitive content.

Never silently discard data.

Never pretend an operation succeeded when it failed.

---

# 7. TESTING REQUIREMENTS

Do not consider the application complete simply because it compiles.

Test the actual functionality.

### A. Unit testing

Test:

- QR payload creation.
- QR customization parameters.
- Barcode encoding.
- Check-digit calculations.
- Input validation.
- URL encoding.
- Wi-Fi payload creation.
- vCard creation.
- Calendar payload creation.
- UPI payload validation.
- Data parsing.
- Database operations.
- History management.
- Export generation.
- Import parsing.

### B. Round-trip testing

This is mandatory.

For every supported generation format:

1. Generate a code.
2. Render it to an image or vector.
3. Decode it using an independent decoder implementation.
4. Compare the decoded result against the original input.
5. Verify that the data is preserved exactly.

Test:
- Normal QR codes.
- Long-content QR codes.
- Unicode content.
- QR codes with different error-correction levels.
- Customized QR codes.
- Codes with center logos.
- EAN and UPC barcodes.
- Code 128.
- Code 39.
- PDF417.
- Data Matrix.
- Aztec.
- Other advertised formats.

If a format cannot pass reliable testing, do not advertise it as fully supported.

### C. Scanner testing

Test using:
- Generated test images.
- External QR and barcode samples.
- Physical devices.
- Different camera qualities.
- Different lighting conditions.
- Rotated images.
- Blurry images.
- Low-contrast images.
- Damaged codes.
- Small codes.
- Large codes.
- Multiple codes in one image.
- Screenshots.
- Gallery images.

### D. UI testing

Verify:

- Every navigation destination.
- Every button.
- Every input.
- Every dialog.
- Every menu.
- Every permission flow.
- Every export action.
- Every scan-result action.
- Empty states.
- Error states.
- Dark mode.
- Light mode.
- Accessibility behavior.

### E. Performance testing

Measure:
- Application cold-start time.
- Time to initialize scanner.
- Detection latency.
- Generation latency.
- Memory usage.
- Battery usage during continuous scanning.
- Large image handling.
- Batch generation performance.

Do not claim performance improvements without measurement.

### F. Regression testing

Whenever an existing feature is modified, re-test the related features and important workflows.

Maintain automated tests to reduce future regressions.

---

# 8. DEFINITION OF DONE

The project is complete only when all of these conditions are satisfied:

- The application builds successfully.
- The application launches successfully.
- The main navigation works.
- Every advertised feature has a real implementation.
- Every supported generator produces valid codes.
- Generated codes pass independent round-trip decoding tests.
- The live camera scanner works on a physical device.
- Gallery scanning works.
- The result screen presents accurate data.
- History persists after restarting the application.
- Exported files are valid.
- Batch operations report failures correctly.
- Permissions are handled properly.
- Offline core workflows work.
- No important screen contains placeholder elements.
- No fake buttons exist.
- No known critical or high-severity bugs remain.
- All mandatory automated tests pass.

Do not claim that the application is flawless or universally compatible with every camera, image, or damaged barcode.

Instead, provide honest, measurable evidence of what has been implemented and tested.

---

# 9. BUILD AND DELIVERY REQUIREMENTS

Deliver the actual complete Android Studio project.

Include:

1. Full Kotlin source code.
2. Jetpack Compose UI.
3. Complete Gradle configuration.
4. Dependency version catalog.
5. Android manifest.
6. Required application resources.
7. Room database and migrations.
8. Scanner implementation.
9. QR generation implementation.
10. Barcode generation implementation.
11. Image decoding implementation.
12. Export implementation.
13. Automated tests.
14. UI tests.
15. README.
16. Build instructions.
17. Architecture documentation.
18. Privacy documentation.
19. Supported-format matrix.
20. Known limitations.

Generate a debug APK for installation and testing.

Where release-signing credentials are provided, generate a signed release build. Never invent signing credentials or embed secrets in source code.

---

# 10. IMPLEMENTATION WORKFLOW

Follow this workflow.

### Phase 1 — Project inspection and planning

Inspect the existing development environment and project workspace.

Identify:
- Available Android SDK.
- Gradle version.
- Kotlin compatibility.
- Dependency compatibility.
- Existing source code, if any.

Create an implementation architecture and feature checklist.

Do not stop after writing a plan.

### Phase 2 — Core foundation

Implement:
- Project structure.
- Navigation.
- Design system.
- Data layer.
- Database.
- Settings.
- Theme support.

### Phase 3 — Code generation

Implement and test:
- QR generator.
- QR customization.
- Barcode generator.
- Input validation.
- Check-digit handling.
- Preview and export.

### Phase 4 — Scanning

Implement and test:
- CameraX.
- ML Kit or justified alternative.
- Live scanning.
- Gallery scanning.
- Scanner controls.
- Result parsing.
- Safe result actions.

### Phase 5 — Advanced utilities

Implement:
- Batch generation.
- Batch scanning.
- History.
- Collections.
- Favorites.
- Export.
- Import.
- Printing.
- Additional utility tools.

### Phase 6 — Reliability

Implement error handling and run the complete automated test suite.

Fix discovered bugs instead of hiding or working around them.

### Phase 7 — Visual refinement

Review every screen.

Eliminate:
- Poor spacing.
- Inconsistent typography.
- Unnecessary UI.
- Broken responsive layouts.
- Unclear actions.
- Visual inconsistencies.
- Inaccessible controls.

### Phase 8 — Final verification

Run:
- Clean Gradle build.
- Unit tests.
- Instrumentation tests where available.
- UI tests.
- Generation round-trip tests.
- Real-device scanner tests where hardware is available.

Install and inspect the final APK.

---

# 11. FINAL REPORT

At completion, provide a detailed report containing:

### Product summary
What was built and how it works.

### Feature implementation matrix
For every requested feature, classify it as:
- Fully implemented and tested.
- Implemented but not fully verified.
- Partially implemented.
- Not implemented.

### Barcode format support matrix
For each format, identify:
- Generation support.
- Scanning support.
- Validation support.
- Round-trip test results.

### Testing results
Include:
- Total tests.
- Passed tests.
- Failed tests.
- Skipped tests.
- Physical-device testing results.
- Known limitations.

### Build information
Include:
- Application ID.
- Version.
- Minimum SDK.
- Target SDK.
- APK location.
- APK size.
- Build status.

### Outstanding issues
List every known limitation or unresolved issue honestly.

Never mark a feature complete simply because its screen exists.

Never mark a test passed unless it actually ran and passed.

---

# FINAL PRODUCT VISION

Build an application that users can trust as their primary QR code and barcode utility.

It should be powerful enough for professional and business workflows, but simple enough for someone who only wants to scan a QR code.

It should combine:
- A professional QR generator.
- A professional barcode generator.
- A reliable universal scanner.
- An advanced customization studio.
- A batch processing utility.
- A local code library.
- A powerful export and printing toolkit.
- A secure, offline-first user experience.

The result must feel like a thoughtfully engineered premium Android product, not a collection of disconnected tools.

**PRIORITY ORDER:**

1. Correctness.
2. Functional completeness.
3. Scanning and decoding reliability.
4. Data integrity.
5. Privacy and security.
6. Performance.
7. User experience.
8. Visual excellence.

Do not sacrifice the first six priorities for the final two.

Start by inspecting the project environment, then implement the complete application. Do not stop at a prototype, a mockup, a landing screen, or a basic QR generator.
