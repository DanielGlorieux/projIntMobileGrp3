#!/usr/bin/env python3
"""
Script d'entraînement pour modèle OCR TensorFlow Lite
Pour utilisation sur Android - Reconnaissance de texte
"""

import tensorflow as tf
from tensorflow import keras
from tensorflow.keras import layers
import numpy as np
import matplotlib.pyplot as plt
import os
import string
from pathlib import Path

print("=" * 60)
print("ENTRAÎNEMENT MODÈLE OCR POUR ANDROID")
print("=" * 60)
print(f"TensorFlow version: {tf.__version__}")
print("\n📊 Dataset: EMNIST Balanced (47 classes)")
print("   - Chiffres: 0-9")
print("   - Lettres: A-Z + certaines minuscules")
print()

# Configuration
NUM_EPOCHS = 20
BATCH_SIZE = 128
INPUT_SIZE = 28

def create_ocr_model(input_shape=(28, 28, 1), num_classes=10):
    """
    Crée un modèle CNN optimisé pour la reconnaissance de caractères
    Léger et efficace pour mobile
    """
    model = keras.Sequential([
        layers.Conv2D(32, kernel_size=(3, 3), activation='relu', input_shape=input_shape),
        layers.MaxPooling2D(pool_size=(2, 2)),
        layers.BatchNormalization(),
        
        layers.Conv2D(64, kernel_size=(3, 3), activation='relu'),
        layers.MaxPooling2D(pool_size=(2, 2)),
        layers.BatchNormalization(),
        
        layers.Conv2D(128, kernel_size=(3, 3), activation='relu'),
        layers.BatchNormalization(),
        
        layers.Flatten(),
        layers.Dropout(0.5),
        layers.Dense(256, activation='relu'),
        layers.Dropout(0.3),
        layers.Dense(num_classes, activation='softmax')
    ])
    
    return model

def load_data():
    """Charge les données EMNIST Balanced (47 classes)"""
    print("Chargement des données EMNIST Balanced...")
    
    try:
        from emnist import extract_training_samples, extract_test_samples
        
        # Charger EMNIST Balanced (47 classes équilibrées)
        x_train, y_train = extract_training_samples('balanced')
        x_test, y_test = extract_test_samples('balanced')
        
        # Créer les labels pour EMNIST Balanced (47 classes)
        # Ordre : 0-9, A-Z, a, b, d, e, f, g, h, n, q, r, t
        characters = list(string.digits) + list(string.ascii_uppercase) + ['a', 'b', 'd', 'e', 'f', 'g', 'h', 'n', 'q', 'r', 't']
        num_classes = len(characters)
        
        print(f"✓ Données EMNIST Balanced chargées")
        print(f"  - Classes: {num_classes} (chiffres + lettres)")
        print(f"  - Exemples: {' '.join(characters[:15])} ... {' '.join(characters[-10:])}")
        print(f"  - Train: {x_train.shape[0]:,} images")
        print(f"  - Test: {x_test.shape[0]:,} images\n")
        
    except ImportError:
        print("⚠️  Package 'emnist' non trouvé. Installation...")
        print("   Exécutez: pip install emnist")
        print("\n   Alternative: Utilisation de MNIST (chiffres uniquement)...\n")
        
        # Fallback sur MNIST si EMNIST n'est pas disponible
        (x_train, y_train), (x_test, y_test) = keras.datasets.mnist.load_data()
        characters = list(string.digits)
        num_classes = len(characters)
        
        print(f"✓ Données MNIST chargées (fallback)")
        print(f"  - Classes: {num_classes} (chiffres uniquement)")
        print(f"  - Classes: {', '.join(characters)}")
        print(f"  - Train: {x_train.shape[0]:,} images")
        print(f"  - Test: {x_test.shape[0]:,} images\n")
    
    return (x_train, y_train), (x_test, y_test), characters

def preprocess_data(x_train, y_train, x_test, y_test, num_classes):
    """Prétraitement des données"""
    print("Prétraitement des données...")
    
    # Normalisation
    x_train = x_train.astype('float32') / 255.0
    x_test = x_test.astype('float32') / 255.0
    
    # Ajouter dimension canal
    x_train = np.expand_dims(x_train, -1)
    x_test = np.expand_dims(x_test, -1)
    
    # One-hot encoding
    y_train = keras.utils.to_categorical(y_train, num_classes)
    y_test = keras.utils.to_categorical(y_test, num_classes)
    
    print(f"✓ Prétraitement terminé")
    print(f"  - Shape x_train: {x_train.shape}")
    print(f"  - Shape y_train: {y_train.shape}\n")
    
    return x_train, y_train, x_test, y_test

def train_model(model, x_train, y_train, x_test, y_test):
    """Entraîne le modèle"""
    print("Compilation du modèle...")
    model.compile(
        optimizer='adam',
        loss='categorical_crossentropy',
        metrics=['accuracy']
    )
    
    print("✓ Modèle compilé\n")
    print("Début de l'entraînement...")
    print("-" * 60)
    
    # Callbacks
    early_stopping = keras.callbacks.EarlyStopping(
        monitor='val_loss',
        patience=5,
        restore_best_weights=True,
        verbose=1
    )
    
    reduce_lr = keras.callbacks.ReduceLROnPlateau(
        monitor='val_loss',
        factor=0.5,
        patience=3,
        min_lr=0.00001,
        verbose=1
    )
    
    # Entraînement
    history = model.fit(
        x_train, y_train,
        batch_size=BATCH_SIZE,
        epochs=NUM_EPOCHS,
        validation_split=0.1,
        callbacks=[early_stopping, reduce_lr],
        verbose=1
    )
    
    print("-" * 60)
    print("✓ Entraînement terminé\n")
    
    return history

def evaluate_model(model, x_test, y_test):
    """Évalue le modèle"""
    print("Évaluation du modèle...")
    test_loss, test_accuracy = model.evaluate(x_test, y_test, verbose=0)
    
    print(f"✓ Évaluation terminée")
    print(f"  - Accuracy: {test_accuracy * 100:.2f}%")
    print(f"  - Loss: {test_loss:.4f}\n")
    
    return test_accuracy, test_loss

def save_model(model, characters):
    """Sauvegarde le modèle au format .h5 et .tflite"""
    print("Sauvegarde du modèle...")
    
    # Sauvegarder en .h5
    model.save('ocr_model.h5')
    print("✓ Modèle sauvegardé: ocr_model.h5")
    
    # Convertir en TensorFlow Lite
    converter = tf.lite.TFLiteConverter.from_keras_model(model)
    converter.optimizations = [tf.lite.Optimize.DEFAULT]
    tflite_model = converter.convert()
    
    # Sauvegarder le modèle TFLite
    with open('ocr_model.tflite', 'wb') as f:
        f.write(tflite_model)
    
    model_size = os.path.getsize('ocr_model.tflite') / (1024 * 1024)
    print(f"✓ Modèle TFLite sauvegardé: ocr_model.tflite ({model_size:.2f} MB)")
    
    # Sauvegarder les labels
    with open('labels.txt', 'w') as f:
        for char in characters:
            f.write(f"{char}\n")
    
    print(f"✓ Labels sauvegardés: labels.txt\n")
    
    return model_size

def test_tflite_model(x_test, y_test, characters):
    """Test du modèle TFLite"""
    print("Test du modèle TFLite...")
    
    # Charger le modèle
    interpreter = tf.lite.Interpreter(model_path='ocr_model.tflite')
    interpreter.allocate_tensors()
    
    input_details = interpreter.get_input_details()
    output_details = interpreter.get_output_details()
    
    print(f"  - Input shape: {input_details[0]['shape']}")
    print(f"  - Output shape: {output_details[0]['shape']}")
    
    # Test sur une image
    test_image = x_test[0:1]
    interpreter.set_tensor(input_details[0]['index'], test_image.astype(np.float32))
    interpreter.invoke()
    output = interpreter.get_tensor(output_details[0]['index'])
    
    predicted_label = characters[np.argmax(output[0])]
    true_label = characters[np.argmax(y_test[0])]
    confidence = np.max(output[0]) * 100
    
    print(f"  - Prédiction: {predicted_label} (confiance: {confidence:.2f}%)")
    print(f"  - Vérité: {true_label}")
    print(f"  - Résultat: {'✓ Correct' if predicted_label == true_label else '✗ Incorrect'}\n")

def plot_training_history(history):
    """Affiche les courbes d'apprentissage"""
    print("Génération des graphiques...")
    
    plt.figure(figsize=(12, 4))
    
    # Accuracy
    plt.subplot(1, 2, 1)
    plt.plot(history.history['accuracy'], label='Train Accuracy')
    plt.plot(history.history['val_accuracy'], label='Val Accuracy')
    plt.title('Accuracy au cours de l\'entraînement')
    plt.xlabel('Epoch')
    plt.ylabel('Accuracy')
    plt.legend()
    plt.grid(True)
    
    # Loss
    plt.subplot(1, 2, 2)
    plt.plot(history.history['loss'], label='Train Loss')
    plt.plot(history.history['val_loss'], label='Val Loss')
    plt.title('Loss au cours de l\'entraînement')
    plt.xlabel('Epoch')
    plt.ylabel('Loss')
    plt.legend()
    plt.grid(True)
    
    plt.tight_layout()
    plt.savefig('training_history.png', dpi=150)
    print("✓ Graphiques sauvegardés: training_history.png\n")

def main():
    """Fonction principale"""
    try:
        # 1. Charger les données
        (x_train, y_train), (x_test, y_test), characters = load_data()
        num_classes = len(characters)
        
        # 2. Prétraiter
        x_train, y_train, x_test, y_test = preprocess_data(
            x_train, y_train, x_test, y_test, num_classes
        )
        
        # 3. Créer le modèle
        print("Création du modèle...")
        model = create_ocr_model(input_shape=(28, 28, 1), num_classes=num_classes)
        print("✓ Modèle créé")
        print(f"  - Paramètres: {model.count_params():,}\n")
        
        # 4. Entraîner
        history = train_model(model, x_train, y_train, x_test, y_test)
        
        # 5. Évaluer
        test_accuracy, test_loss = evaluate_model(model, x_test, y_test)
        
        # 6. Sauvegarder
        model_size = save_model(model, characters)
        
        # 7. Tester TFLite
        test_tflite_model(x_test, y_test, characters)
        
        # 8. Graphiques
        plot_training_history(history)
        
        # Résumé final
        print("=" * 60)
        print("ENTRAÎNEMENT TERMINÉ AVEC SUCCÈS!")
        print("=" * 60)
        print("\nFichiers générés:")
        print(f"  ✓ ocr_model.h5")
        print(f"  ✓ ocr_model.tflite ({model_size:.2f} MB)")
        print(f"  ✓ labels.txt")
        print(f"  ✓ training_history.png")
        print("\nPerformances:")
        print(f"  - Accuracy: {test_accuracy * 100:.2f}%")
        print(f"  - Loss: {test_loss:.4f}")
        print("\nPROCHAINES ÉTAPES:")
        print("  1. Copiez ocr_model.tflite dans app/src/main/assets/")
        print("  2. Copiez labels.txt dans app/src/main/assets/")
        print("  3. Compilez votre application Android")
        print("\n" + "=" * 60)
        
    except Exception as e:
        print(f"\n❌ ERREUR: {e}")
        import traceback
        traceback.print_exc()

if __name__ == "__main__":
    main()
