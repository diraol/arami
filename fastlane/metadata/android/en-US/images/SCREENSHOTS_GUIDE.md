# F-Droid Screenshots Guide

## Required Screenshots

F-Droid requires screenshots to showcase the app. Place screenshots in:

- **phoneScreenshots/**: Phone-sized devices (required)
- **sevenInchScreenshots/**: 7" tablets (optional)

## Specifications

- **Format**: PNG or JPEG
- **Naming**: Sequential (1.png, 2.png, 3.png, etc.)
- **Dimensions**:
  - Phone: 1080x1920 to 1440x2560 recommended
  - Tablet: 1200x1920 to 1600x2560 recommended
- **Count**: 2-8 screenshots (4-6 recommended)

## Recommended Screenshots

### 1. Home Screen (1.png)
**Show**: Clean home screen with clock, date, wallpaper, quick access bar, notification previews
**Highlight**: Minimalist design, system wallpaper integration
**Caption**: "Clean minimal home with notifications and quick access"

### 2. App List - Text Mode (2.png)
**Show**: Text-only app list with search bar and alphabet wave sidebar
**Highlight**: Alphabet scroller on right edge, search functionality
**Caption**: "Text-based app list with intelligent wave scrolling"

### 3. App List - Icon Mode with Monochrome (3.png)
**Show**: Icon+text mode with monochrome/grayscale enabled
**Highlight**: Reduced visual stimulation, monochrome icons
**Caption**: "Optional monochrome mode for focused usage"

### 4. Gesture Settings (4.png)
**Show**: Settings screen with gesture customization section expanded
**Highlight**: All 6 gestures with dropdown menus showing action options
**Caption**: "Fully customizable gesture controls"

### 5. Digital Wellbeing (5.png)
**Show**: Usage statistics screen or app blocking interface
**Highlight**: Time tracking, blocking schedules, mindful delays
**Caption**: "Track usage and block distracting apps"

### 6. Private Space (6.png)
**Show**: Private Space interface with lock/unlock toggle and private apps
**Highlight**: Android 15+ Private Space integration
**Caption**: "Secure Private Space for work-life separation"

### 7. Customization (7.png) - Optional
**Show**: Settings showing themes, icon packs, widgets, or folders
**Highlight**: Customization options available
**Caption**: "Extensive customization with widgets and themes"

### 8. Search & Hide Apps (8.png) - Optional
**Show**: Search in action or hide apps interface
**Highlight**: Fuzzy search, hidden apps management
**Caption**: "Smart search and app hiding"

## How to Generate Screenshots

### Method 1: Physical Device
```bash
# 1. Install debug APK
adb install app/build/outputs/apk/libre/debug/*.apk

# 2. Set as default launcher
# (System Settings → Apps → Default Apps → Home app)

# 3. Take screenshots
# Press Power + Volume Down

# 4. Pull screenshots
adb pull /sdcard/Pictures/Screenshots/ .
adb pull /sdcard/DCIM/Screenshots/ .

# 5. Rename and move to phoneScreenshots/
mv Screenshot_*.png phoneScreenshots/1.png
```

### Method 2: Emulator
```bash
# 1. Start emulator (API 35+)
emulator -avd Pixel_8_API_35

# 2. Install APK
adb install app/build/outputs/apk/libre/debug/*.apk

# 3. Screenshot via emulator UI or:
adb exec-out screencap -p > phoneScreenshots/1.png

# 4. Repeat for each screen
```

### Method 3: Automated (Compose UI Tests)
```kotlin
@Test
fun captureHomeScreen() {
    composeTestRule.onRoot().captureToImage().asAndroidBitmap()
        .save("screenshots/phoneScreenshots/1.png")
}
```

## Tips for Quality Screenshots

1. **Clean Setup**:
   - Use neutral wallpaper (not too busy)
   - Set time to 10:00 or 14:00
   - Clear notifications (except for notification preview demo)
   - Use generic app names if privacy concerned

2. **Demonstrate Features**:
   - Show alphabet scroller actively scrolling (mid-scroll state)
   - Display monochrome mode ON in at least one screenshot
   - Show notification previews with 2-3 sample notifications
   - Include gesture configuration with different actions visible

3. **Visual Consistency**:
   - Use same device/resolution for all screenshots
   - Same time across screenshots (if visible)
   - Consistent theme (recommend light mode for clarity)
   - High contrast for F-Droid thumbnail visibility

4. **Privacy**:
   - No personal apps or data
   - No real notifications with personal info
   - Generic contact names if showing contact search
   - Consider using placeholder/test apps

5. **F-Droid Specifics**:
   - First screenshot is used as primary thumbnail - make it compelling
   - Screenshots display in order (1.png, 2.png, etc.)
   - Test viewing on small screens - ensure text is legible
   - Avoid showing Google-specific features (use libre flavor)

## Validation

Check screenshots before submission:

```bash
# Verify files exist and are proper size
ls -lh fastlane/metadata/android/en-US/images/phoneScreenshots/
file fastlane/metadata/android/en-US/images/phoneScreenshots/*.png

# Check dimensions
identify fastlane/metadata/android/en-US/images/phoneScreenshots/*.png

# Test F-Droid metadata structure
fdroid readmeta
```

## Current Status

- ✅ Directory structure created
- ✅ Metadata files (title, descriptions, changelog) completed
- ⚠️  **Screenshots needed** - phoneScreenshots/ is empty
- ⚠️  Tablet screenshots (sevenInchScreenshots/) optional but recommended

## Next Steps

1. Generate 4-6 phone screenshots following the guide above
2. Optionally generate 4-6 tablet screenshots
3. Validate metadata: `fdroid readmeta`
4. Test APK installation and verify launcher functionality
5. Review screenshots on various devices/screen sizes
6. Submit to F-Droid repository

## F-Droid Submission

Once screenshots are ready, you can submit to F-Droid by:

1. Forking https://gitlab.com/fdroid/fdroiddata
2. Creating a new app metadata YAML file
3. Submitting merge request with this metadata

See F-Droid contribution guide: https://f-droid.org/docs/Submitting_to_F-Droid/
