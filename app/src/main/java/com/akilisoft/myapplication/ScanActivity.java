package com.akilisoft.myapplication;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;

public class ScanActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_PICK = 1;
    private static final int REQUEST_IMAGE_CAPTURE = 2;
    private static final int REQUEST_PERMISSION_CODE = 100;

    private ImageView imageView;
    private EditText etExtractedText;
    private Button btnGallery, btnCamera, btnExtract, btnSave, btnBack;
    private Bitmap selectedImage;
    private Uri photoUri;
    private TextRecognizer textRecognizer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);

        imageView = findViewById(R.id.imageView);
        etExtractedText = findViewById(R.id.etExtractedText);
        btnGallery = findViewById(R.id.btnGallery);
        btnCamera = findViewById(R.id.btnCamera);
        btnExtract = findViewById(R.id.btnExtract);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);

        try {
            textRecognizer = new TextRecognizer(getAssets());
            Toast.makeText(this, "Modèle OCR chargé avec succès", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Erreur lors du chargement du modèle OCR: " + e.getMessage(), Toast.LENGTH_LONG).show();
            btnExtract.setEnabled(false);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Erreur inattendue: " + e.getMessage(), Toast.LENGTH_LONG).show();
            btnExtract.setEnabled(false);
        }

        btnGallery.setOnClickListener(v -> checkAndOpenGallery());
        btnCamera.setOnClickListener(v -> checkAndOpenCamera());
        btnExtract.setOnClickListener(v -> extractText());
        btnSave.setOnClickListener(v -> saveText());
        btnBack.setOnClickListener(v -> finish());
    }

    private void checkAndOpenGallery() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    REQUEST_PERMISSION_CODE
            );
        } else {
            openGallery();
        }
    }

    private void checkAndOpenCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    REQUEST_PERMISSION_CODE
            );
        } else {
            openCamera();
        }
    }

    private void openGallery() {
        Intent pick = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pick.setType("image/*");
        startActivityForResult(pick, REQUEST_IMAGE_PICK);
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            try {
                File photoFile = File.createTempFile("photo_", ".jpg", getExternalFilesDir(null));
                photoUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
                intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
                startActivityForResult(intent, REQUEST_IMAGE_CAPTURE);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Erreur lors de la création du fichier image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_PERMISSION_CODE) {
            boolean granted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    granted = false;
                    break;
                }
            }

            if (granted) {
                Toast.makeText(this, "Autorisations accordées", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Les autorisations sont nécessaires pour continuer", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_IMAGE_PICK && data != null) {
                Uri uri = data.getData();
                try {
                    selectedImage = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
                    imageView.setImageBitmap(selectedImage);
                    etExtractedText.setText("");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else if (requestCode == REQUEST_IMAGE_CAPTURE && photoUri != null) {
                try {
                    selectedImage = MediaStore.Images.Media.getBitmap(this.getContentResolver(), photoUri);
                    imageView.setImageBitmap(selectedImage);
                    etExtractedText.setText("");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void extractText() {
        if (selectedImage == null) {
            Toast.makeText(this, "Veuillez d'abord sélectionner ou capturer une image", Toast.LENGTH_SHORT).show();
            return;
        }

        if (textRecognizer == null) {
            Toast.makeText(this, "Le module de reconnaissance de texte n'est pas disponible", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Extraction du texte en cours...", Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            String extractedText = textRecognizer.recognizeText(selectedImage);
            runOnUiThread(() -> {
                etExtractedText.setText(extractedText);
                if (extractedText.isEmpty()) {
                    Toast.makeText(this, "Aucun texte détecté", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Texte extrait avec succès!", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private void saveText() {
        String text = etExtractedText.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, "Aucun texte à sauvegarder", Toast.LENGTH_SHORT).show();
            return;
        }

        getSharedPreferences("OCRAppPrefs", MODE_PRIVATE)
                .edit()
                .putString("lastExtractedText", text)
                .apply();

        Toast.makeText(this, "Texte sauvegardé avec succès!", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (textRecognizer != null) {
            textRecognizer.close();
        }
    }
}
