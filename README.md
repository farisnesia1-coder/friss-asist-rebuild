# FRISS ASIST — Rebuild

Clean Android project for restoring the original FRISS ASIST app from the supplied APK.

## Recovery source
- Original APK: `fris_asist.apk` (88 MiB; retained outside this repository)
- Branding assets supplied separately by the owner:
  - transparent robot logo for launcher/app identity
  - blue-background robot logo for the floating button

## Recovery rules
1. Preserve the original app behavior and naming wherever it can be verified from the APK.
2. Do not invent panel features or replace original behavior with a generic assistant.
3. Keep the old repository untouched; this is the clean rebuild repository.
4. Do not commit API keys, signing keys, or private credentials.
5. Mark reconstructed code clearly when exact source recovery is not possible.

## Planned recovery scope
- Main permission/setup screen
- Floating assistant service and draggable floating control
- Quick Control panel (button size, logo opacity, screen brightness, Google Lens, hide panel, stop panel)
- Lens capture / area selection / OCR result flow, based on evidence recovered from the APK
- Original app icon, floating-button branding, and resources

## Build
The GitHub Actions workflow builds a debug APK on pushes and manual runs. The first build is a clean project baseline; recovered services are added in subsequent commits after APK inspection.
