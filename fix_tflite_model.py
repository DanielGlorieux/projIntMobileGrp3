"""
Script pour convertir un modèle TensorFlow 2.19 en TFLite compatible avec Android
Usage: python fix_tflite_model.py
"""

import tensorflow as tf
import numpy as np
import sys

print("="*70)
print("CONVERSION MODÈLE TFLITE - COMPATIBLE ANDROID")
print("="*70)
print(f"\nTensorFlow version: {tf.__version__}")

# Charger le modèle .h5
model_path = 'ocr_model.h5'
print(f"\nChargement du modèle: {model_path}")

try:
    model = tf.keras.models.load_model(model_path)
    print("✅ Modèle chargé avec succès!")
    print(f"\nArchitecture du modèle:")
    model.summary()
except Exception as e:
    print(f"❌ Erreur lors du chargement: {e}")
    sys.exit(1)

# Créer le convertisseur avec options de compatibilité maximale
print("\n" + "="*70)
print("CONVERSION EN TFLITE")
print("="*70)

converter = tf.lite.TFLiteConverter.from_keras_model(model)

# FORCER la compatibilité avec les anciennes versions de TFLite
# Ces options forcent l'utilisation d'opérations de base (version <= 10)
print("\n🔧 Configuration de compatibilité:")
print("   - Opérations: TFLITE_BUILTINS uniquement")
print("   - Optimisations: Aucune (pour éviter les nouvelles ops)")
print("   - Type: float32 (pas de quantization)")
print("   - Converter: Ancienne version")

# Pas d'optimisations du tout
converter.optimizations = []

# Seulement les opérations de base
converter.target_spec.supported_ops = [
    tf.lite.OpsSet.TFLITE_BUILTINS
]

# Forcer float32
converter.target_spec.supported_types = []

# Utiliser l'ancien convertisseur
converter.experimental_new_converter = False

# Désactiver toutes les optimisations expérimentales
converter.experimental_new_quantizer = False

print("\n🔄 Conversion en cours...")

# Convertir
try:
    tflite_model = converter.convert()
    print("✅ Conversion réussie!")
except Exception as e:
    print(f"❌ Erreur lors de la conversion: {e}")
    print("\n⚠️  Le modèle contient des opérations non compatibles.")
    print("Essayez de réentraîner avec TensorFlow 2.13 ou 2.14.")
    sys.exit(1)

# Sauvegarder
output_path = 'ocr_model_fixed.tflite'
with open(output_path, 'wb') as f:
    f.write(tflite_model)

model_size_kb = len(tflite_model) / 1024
model_size_mb = len(tflite_model) / (1024 * 1024)

print(f"\n✅ Modèle sauvegardé: {output_path}")
print(f"📦 Taille: {model_size_kb:.2f} KB ({model_size_mb:.2f} MB)")

# Tester le modèle
print("\n" + "="*70)
print("TEST DU MODÈLE")
print("="*70)

try:
    interpreter = tf.lite.Interpreter(model_content=tflite_model)
    interpreter.allocate_tensors()
    
    input_details = interpreter.get_input_details()
    output_details = interpreter.get_output_details()
    
    print(f"\n✅ Modèle chargé dans l'interpréteur")
    print(f"\n📥 INPUT:")
    print(f"   Shape: {input_details[0]['shape']}")
    print(f"   Type: {input_details[0]['dtype']}")
    
    print(f"\n📤 OUTPUT:")
    print(f"   Shape: {output_details[0]['shape']}")
    print(f"   Type: {output_details[0]['dtype']}")
    
    # Test avec données aléatoires
    test_input = np.random.rand(1, 28, 28, 1).astype(np.float32)
    interpreter.set_tensor(input_details[0]['index'], test_input)
    interpreter.invoke()
    output = interpreter.get_tensor(output_details[0]['index'])
    
    print(f"\n✅ Test de prédiction réussi!")
    print(f"   Output shape: {output.shape}")
    print(f"   Top prédiction: classe {np.argmax(output[0])}")
    
    print("\n" + "="*70)
    print("🎉 SUCCÈS - MODÈLE COMPATIBLE CRÉÉ!")
    print("="*70)
    print(f"\n📁 Fichier à copier:")
    print(f"   {output_path}")
    print(f"\n📍 Destination:")
    print(f"   app/src/main/assets/ocr_model.tflite")
    print("\n✅ Ce modèle devrait fonctionner avec TFLite 2.16.1")
    
except Exception as e:
    print(f"\n❌ Erreur lors du test: {e}")
    print("Le modèle a été créé mais pourrait ne pas être compatible.")

print("\n" + "="*70)
