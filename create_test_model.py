import tensorflow as tf
import numpy as np

print("=== Création d'un modèle TFLite de test ===")
print(f"TensorFlow version: {tf.__version__}")

# Créer un modèle simple compatible
model = tf.keras.Sequential([
    tf.keras.layers.Input(shape=(28, 28, 1), name='input'),
    tf.keras.layers.Flatten(),
    tf.keras.layers.Dense(128, activation='relu'),
    tf.keras.layers.Dropout(0.2),
    tf.keras.layers.Dense(47, activation='softmax', name='output')
])

# Compiler le modèle
model.compile(
    optimizer='adam',
    loss='sparse_categorical_crossentropy',
    metrics=['accuracy']
)

print("\nRésumé du modèle:")
model.summary()

# Créer des données factices pour initialiser les poids
dummy_data = np.random.rand(10, 28, 28, 1).astype(np.float32)
dummy_labels = np.random.randint(0, 47, 10)
model.fit(dummy_data, dummy_labels, epochs=1, verbose=0)

print("\n=== Conversion en TFLite ===")

# Convertir avec options de compatibilité stricte
converter = tf.lite.TFLiteConverter.from_keras_model(model)

# Options pour compatibilité maximale
converter.target_spec.supported_ops = [
    tf.lite.OpsSet.TFLITE_BUILTINS  # Seulement les ops de base
]
converter.optimizations = [tf.lite.Optimize.DEFAULT]

# Convertir
tflite_model = converter.convert()

# Sauvegarder
output_file = 'test_ocr_model.tflite'
with open(output_file, 'wb') as f:
    f.write(tflite_model)

print(f"\n✅ Modèle créé: {output_file}")
print(f"   Taille: {len(tflite_model) / 1024:.2f} KB")

# Tester le modèle
print("\n=== Test du modèle TFLite ===")
interpreter = tf.lite.Interpreter(model_content=tflite_model)
interpreter.allocate_tensors()

input_details = interpreter.get_input_details()
output_details = interpreter.get_output_details()

print(f"Input shape: {input_details[0]['shape']}")
print(f"Input dtype: {input_details[0]['dtype']}")
print(f"Output shape: {output_details[0]['shape']}")
print(f"Output dtype: {output_details[0]['dtype']}")

# Test avec des données aléatoires
test_input = np.random.rand(1, 28, 28, 1).astype(np.float32)
interpreter.set_tensor(input_details[0]['index'], test_input)
interpreter.invoke()
output = interpreter.get_tensor(output_details[0]['index'])

print(f"\nTest réussi! Output shape: {output.shape}")
print(f"Prédiction test (top 3 classes): {np.argsort(output[0])[-3:][::-1]}")

print("\n" + "="*50)
print("✅ Modèle de test créé avec succès!")
print("="*50)
print(f"\nCopiez '{output_file}' vers:")
print("app/src/main/assets/ocr_model.tflite")
print("\nPuis rebuild et testez l'app.")
