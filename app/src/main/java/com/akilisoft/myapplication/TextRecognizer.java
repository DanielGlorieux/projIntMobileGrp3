package com.akilisoft.myapplication;

import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.graphics.Bitmap;

import org.tensorflow.lite.Interpreter;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

public class TextRecognizer {

    private final Interpreter interpreter;
    private final List<String> labels;
    private static final int INPUT_SIZE = 28;
    private static final int PIXEL_SIZE = 1;
    private static final int IMAGE_MEAN = 0;
    private static final float IMAGE_STD = 255.0f;

    public TextRecognizer(AssetManager assetManager) throws IOException {
        try {
            android.util.Log.d("TextRecognizer", "Starting to load model...");
            
            // Load model with options
            org.tensorflow.lite.Interpreter.Options options = new org.tensorflow.lite.Interpreter.Options();
            options.setNumThreads(4);
            options.setUseNNAPI(false); // Disable NNAPI which can cause issues
            
            MappedByteBuffer modelBuffer = loadModelFile(assetManager, "ocr_model.tflite");
            android.util.Log.d("TextRecognizer", "Model file loaded, size: " + modelBuffer.capacity() + " bytes");
            
            interpreter = new Interpreter(modelBuffer, options);
            android.util.Log.d("TextRecognizer", "Interpreter created successfully");
            
            labels = loadLabels(assetManager, "labels.txt");
            android.util.Log.d("TextRecognizer", "Model loaded successfully. Labels count: " + labels.size());
        } catch (Exception e) {
            android.util.Log.e("TextRecognizer", "Error loading model: " + e.getClass().getName(), e);
            android.util.Log.e("TextRecognizer", "Error message: " + e.getMessage());
            if (e.getCause() != null) {
                android.util.Log.e("TextRecognizer", "Cause: " + e.getCause().getMessage());
            }
            throw new IOException("Failed to load OCR model: " + e.getMessage(), e);
        }
    }

    private MappedByteBuffer loadModelFile(AssetManager assetManager, String modelPath) throws IOException {
        AssetFileDescriptor fileDescriptor = assetManager.openFd(modelPath);
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    private List<String> loadLabels(AssetManager assetManager, String fileName) throws IOException {
        List<String> labels = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(assetManager.open(fileName)));
        String line;
        while ((line = reader.readLine()) != null) {
            labels.add(line);
        }
        reader.close();
        return labels;
    }

    public String recognizeText(Bitmap bitmap) {
        List<Bitmap> characters = segmentCharacters(bitmap);
        StringBuilder result = new StringBuilder();

        for (Bitmap charBitmap : characters) {
            String recognizedChar = recognizeCharacter(charBitmap);
            result.append(recognizedChar);
        }

        return result.toString();
    }

    private String recognizeCharacter(Bitmap bitmap) {
        Bitmap resized = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true);
        Bitmap grayscale = toGrayscale(resized);
        ByteBuffer inputBuffer = convertBitmapToByteBuffer(grayscale);

        float[][] output = new float[1][labels.size()];
        interpreter.run(inputBuffer, output);

        int maxIndex = 0;
        float maxProb = 0;
        for (int i = 0; i < labels.size(); i++) {
            if (output[0][i] > maxProb) {
                maxProb = output[0][i];
                maxIndex = i;
            }
        }

        return labels.get(maxIndex);
    }

    private List<Bitmap> segmentCharacters(Bitmap bitmap) {
        List<Bitmap> characters = new ArrayList<>();
        
        Bitmap grayscale = toGrayscale(bitmap);
        Bitmap binary = binarize(grayscale);
        
        int width = binary.getWidth();
        int height = binary.getHeight();
        
        int[] verticalProjection = new int[width];
        for (int x = 0; x < width; x++) {
            int blackPixelCount = 0;
            for (int y = 0; y < height; y++) {
                int pixel = binary.getPixel(x, y);
                int gray = (pixel >> 16) & 0xff;
                if (gray < 128) {
                    blackPixelCount++;
                }
            }
            verticalProjection[x] = blackPixelCount;
        }
        
        int threshold = height / 20;
        int minCharWidth = width / 50 > 3 ? width / 50 : 3;
        int maxGapWidth = width / 30 > 2 ? width / 30 : 2;
        
        int start = -1;
        int gapCount = 0;
        
        for (int x = 0; x < width; x++) {
            if (verticalProjection[x] > threshold) {
                if (start == -1) {
                    start = x;
                    gapCount = 0;
                } else if (gapCount > 0) {
                    gapCount = 0;
                }
            } else {
                if (start != -1) {
                    gapCount++;
                    if (gapCount > maxGapWidth) {
                        int charWidth = x - start - gapCount;
                        if (charWidth > minCharWidth) {
                            Bitmap charBitmap = cropAndClean(binary, start, 0, charWidth, height);
                            if (charBitmap != null) {
                                characters.add(charBitmap);
                            }
                        }
                        start = -1;
                        gapCount = 0;
                    }
                }
            }
        }
        
        if (start != -1) {
            int charWidth = width - start;
            if (charWidth > minCharWidth) {
                Bitmap charBitmap = cropAndClean(binary, start, 0, charWidth, height);
                if (charBitmap != null) {
                    characters.add(charBitmap);
                }
            }
        }
        
        if (characters.isEmpty()) {
            characters.add(bitmap);
        }
        
        return characters;
    }
    
    private Bitmap cropAndClean(Bitmap bitmap, int left, int top, int width, int height) {
        int right = left + width;
        int bottom = top + height;
        
        int minX = width, maxX = 0, minY = height, maxY = 0;
        boolean hasContent = false;
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = bitmap.getPixel(left + x, top + y);
                int gray = (pixel >> 16) & 0xff;
                if (gray < 128) {
                    hasContent = true;
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        
        if (!hasContent || maxX <= minX || maxY <= minY) {
            return null;
        }
        
        int padding = 2;
        minX = Math.max(0, minX - padding);
        minY = Math.max(0, minY - padding);
        maxX = Math.min(width - 1, maxX + padding);
        maxY = Math.min(height - 1, maxY + padding);
        
        return Bitmap.createBitmap(bitmap, left + minX, top + minY, 
                                   maxX - minX + 1, maxY - minY + 1);
    }

    private Bitmap toGrayscale(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        Bitmap grayscale = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int pixel = bitmap.getPixel(x, y);
                int red = (pixel >> 16) & 0xff;
                int green = (pixel >> 8) & 0xff;
                int blue = pixel & 0xff;
                int gray = (int) (0.299 * red + 0.587 * green + 0.114 * blue);
                int newPixel = (0xff << 24) | (gray << 16) | (gray << 8) | gray;
                grayscale.setPixel(x, y, newPixel);
            }
        }
        
        return grayscale;
    }

    private Bitmap binarize(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        
        int[] histogram = new int[256];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int pixel = bitmap.getPixel(x, y);
                int gray = (pixel >> 16) & 0xff;
                histogram[gray]++;
            }
        }
        
        int total = width * height;
        float sum = 0;
        for (int i = 0; i < 256; i++) {
            sum += i * histogram[i];
        }
        
        float sumB = 0;
        int wB = 0;
        int wF = 0;
        float maxVariance = 0;
        int threshold = 0;
        
        for (int t = 0; t < 256; t++) {
            wB += histogram[t];
            if (wB == 0) continue;
            
            wF = total - wB;
            if (wF == 0) break;
            
            sumB += (float) (t * histogram[t]);
            
            float mB = sumB / wB;
            float mF = (sum - sumB) / wF;
            
            float variance = (float) wB * (float) wF * (mB - mF) * (mB - mF);
            
            if (variance > maxVariance) {
                maxVariance = variance;
                threshold = t;
            }
        }
        
        Bitmap binary = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int pixel = bitmap.getPixel(x, y);
                int gray = (pixel >> 16) & 0xff;
                int newGray = gray < threshold ? 0 : 255;
                int newPixel = (0xff << 24) | (newGray << 16) | (newGray << 8) | newGray;
                binary.setPixel(x, y, newPixel);
            }
        }
        
        return binary;
    }

    private ByteBuffer convertBitmapToByteBuffer(Bitmap bitmap) {
        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(4 * INPUT_SIZE * INPUT_SIZE * PIXEL_SIZE);
        byteBuffer.order(ByteOrder.nativeOrder());
        int[] pixels = new int[INPUT_SIZE * INPUT_SIZE];
        bitmap.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE);
        
        for (int pixel : pixels) {
            int gray = (pixel >> 16) & 0xff;
            byteBuffer.putFloat((gray - IMAGE_MEAN) / IMAGE_STD);
        }
        
        return byteBuffer;
    }

    public void close() {
        if (interpreter != null) {
            interpreter.close();
        }
    }
}
