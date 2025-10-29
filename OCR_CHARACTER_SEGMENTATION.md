# OCR Character Segmentation - Implementation Guide

## Overview
This document explains how the character segmentation works in the OCR Text Recognition app. The EMNIST Balanced model recognizes individual characters (digits 0-9, uppercase A-Z, and some lowercase letters), so we need to split input images into individual characters before recognition.

## Character Segmentation Algorithm

### Step 1: Image Preprocessing
1. **Grayscale Conversion**: Convert RGB image to grayscale using the formula:
   ```
   gray = 0.299 * red + 0.587 * green + 0.114 * blue
   ```

2. **Binarization (Otsu's Method)**: Convert grayscale to black and white using adaptive thresholding
   - Calculates histogram of pixel intensities
   - Finds optimal threshold that maximizes inter-class variance
   - More robust than simple average thresholding

### Step 2: Vertical Projection
1. **Project pixels vertically**: For each column, count the number of black pixels
2. **Create projection profile**: This shows where characters are present
   - High values = character column
   - Low/zero values = gaps between characters

### Step 3: Character Detection
1. **Dynamic threshold calculation**: 
   ```
   threshold = height / 20
   ```
   This adapts to image size

2. **Minimum character width**:
   ```
   minCharWidth = max(3, width / 50)
   ```
   Prevents detecting noise as characters

3. **Maximum gap width**:
   ```
   maxGapWidth = max(2, width / 30)
   ```
   Allows small gaps within characters (e.g., in "i" or "!")

### Step 4: Character Extraction
1. **Scan left to right** tracking character boundaries
2. **Handle small gaps**: If gap is smaller than maxGapWidth, consider it part of the same character
3. **Extract character region** when a valid gap is found
4. **Crop and clean**: Remove excess whitespace around each character

### Step 5: Tight Cropping
The `cropAndClean()` method:
1. Finds the bounding box of actual character content
2. Adds 2-pixel padding for better recognition
3. Returns tightly cropped character bitmap

### Step 6: Recognition
1. **Resize to 28x28**: EMNIST model input size
2. **Normalize pixel values**: (pixel - 0) / 255.0
3. **Run inference**: Get character prediction
4. **Combine results**: Concatenate all character predictions

## Improvements Over Basic Segmentation

### Original Implementation Problems:
- Used simple average thresholding (not adaptive)
- Boolean projection (on/off) - lost intensity information
- Fixed minimum width (5 pixels) - not adaptive to image size
- No handling of gaps within characters
- No tight cropping around characters

### Current Implementation Benefits:
✓ **Otsu's thresholding** - optimal adaptive binarization
✓ **Intensity-based projection** - better character detection
✓ **Adaptive parameters** - works with different image sizes
✓ **Gap handling** - doesn't split broken characters
✓ **Tight cropping** - removes excess whitespace for better recognition
✓ **Robust to noise** - filters out small artifacts

## Usage in the App

The segmentation is automatically applied when you:
1. Open `ScanActivity`
2. Select an image from gallery or capture with camera
3. Press "Extract Text" button
4. The `TextRecognizer.recognizeText()` method:
   - Calls `segmentCharacters()` to split the image
   - Calls `recognizeCharacter()` on each segment
   - Returns the concatenated result

## Testing Tips

For best results with character segmentation:

1. **Image Quality**:
   - Use clear, well-lit images
   - Avoid shadows and reflections
   - Higher contrast is better

2. **Text Characteristics**:
   - Horizontal text works best
   - Reasonable spacing between characters
   - Printed text is easier than handwritten

3. **Background**:
   - Plain, light backgrounds work best
   - Dark text on light background is ideal
   - Avoid cluttered backgrounds

## Model Compatibility

The character segmentation is designed for the EMNIST Balanced dataset which includes:
- Digits: 0-9 (10 classes)
- Uppercase: A-Z (26 classes)
- Lowercase: a, b, d, e, f, g, h, n, q, r, t (11 classes)
- **Total: 47 classes**

## Code Location

- **Main Implementation**: `app/src/main/java/com/akilisoft/myapplication/TextRecognizer.java`
- **Methods**:
  - `recognizeText()` - Main entry point
  - `segmentCharacters()` - Character segmentation algorithm
  - `cropAndClean()` - Tight cropping
  - `binarize()` - Otsu's thresholding
  - `toGrayscale()` - RGB to grayscale conversion
  - `recognizeCharacter()` - Single character recognition

## Future Improvements

Possible enhancements:
1. **Line detection** - Handle multi-line text
2. **Word spacing** - Add spaces between words
3. **Rotation correction** - Handle tilted text
4. **Perspective correction** - Handle skewed images
5. **Connected component analysis** - Better character isolation
6. **Deep learning segmentation** - Use neural networks for segmentation

## Troubleshooting

**Problem**: Characters are being split incorrectly
- **Solution**: Adjust `maxGapWidth` parameter for wider character gaps

**Problem**: Small dots detected as characters
- **Solution**: Increase `minCharWidth` parameter

**Problem**: Characters are merged together
- **Solution**: Decrease `maxGapWidth` parameter

**Problem**: Poor recognition accuracy
- **Solution**: Improve image quality, ensure proper lighting, use higher resolution images
