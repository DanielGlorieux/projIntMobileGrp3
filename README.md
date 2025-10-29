# Application OCR - Reconnaissance de Texte sur Android

## 📱 Description

Application Android de reconnaissance de texte (OCR) avec authentification utilisateur. L'application permet de scanner des documents via la caméra ou la galerie, d'extraire le texte automatiquement, et de le modifier avant sauvegarde.

## 🎯 Fonctionnalités

### 1. **Page de Connexion**
- Authentification par email et mot de passe
- Création de compte
- Validation des champs (email valide, mot de passe minimum 6 caractères)
- Sauvegarde des credentials avec SharedPreferences

### 2. **Page d'Accueil**
- Message de bienvenue personnalisé
- Affichage du dernier texte extrait
- Bouton pour accéder au scanner
- Bouton de déconnexion

### 3. **Page de Scan**
- Capture d'image via caméra
- Sélection d'image depuis la galerie
- Prévisualisation de l'image
- Extraction automatique du texte via modèle TensorFlow Lite
- Zone d'édition du texte extrait
- Sauvegarde du texte

## 🔧 Installation et Configuration

### Étape 1: Entraîner le Modèle OCR

1. **Ouvrir le notebook Jupyter:**
   ```bash
   jupyter notebook OCR_Text_Recognition_Training.ipynb
   ```

2. **Exécuter toutes les cellules** pour:
   - Télécharger les données d'entraînement
   - Entraîner le modèle CNN
   - Convertir en TensorFlow Lite
   - Générer les fichiers `ocr_model.tflite` et `labels.txt`

3. **Alternative - Utiliser un dataset Kaggle:**
   
   Pour des lettres A-Z:
   ```bash
   # Configurer Kaggle API
   pip install kaggle
   
   # Télécharger le dataset
   kaggle datasets download -d sachinpatel21/az-handwritten-alphabets-in-csv-format
   unzip az-handwritten-alphabets-in-csv-format.zip
   ```
   
   Puis décommenter la section 4b du notebook pour utiliser ce dataset.

### Étape 2: Intégrer le Modèle dans Android

1. **Créer le dossier assets** (s'il n'existe pas):
   ```
   app/src/main/assets/
   ```

2. **Copier les fichiers du modèle:**
   ```
   - ocr_model.tflite  → app/src/main/assets/
   - labels.txt        → app/src/main/assets/
   ```

### Étape 3: Compiler et Lancer l'Application

1. **Ouvrir le projet dans Android Studio**

2. **Synchroniser Gradle** (Build → Rebuild Project)

3. **Lancer sur un émulateur ou appareil physique**

## 📂 Structure du Projet

```
MyApplication2/
├── OCR_Text_Recognition_Training.ipynb  # Notebook d'entraînement
├── README.md                             # Ce fichier
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/akilisoft/myapplication/
│   │   │   │   ├── LoginActivity.java       # Page de connexion
│   │   │   │   ├── MainActivity.java        # Page d'accueil
│   │   │   │   ├── ScanActivity.java        # Page de scan
│   │   │   │   ├── TextRecognizer.java      # Moteur OCR
│   │   │   │   ├── ImageClassifier.java     # (ancien, peut être supprimé)
│   │   │   │   ├── ImageUtils.java          # Utilitaires
│   │   │   │   └── ResultActivity.java      # (ancien, peut être supprimé)
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   │   ├── activity_login.xml   # Layout connexion
│   │   │   │   │   ├── activity_main.xml    # Layout accueil
│   │   │   │   │   └── activity_scan.xml    # Layout scan
│   │   │   │   └── values/
│   │   │   ├── assets/                       # À créer
│   │   │   │   ├── ocr_model.tflite         # Modèle OCR (à ajouter)
│   │   │   │   └── labels.txt               # Labels (à ajouter)
│   │   │   └── AndroidManifest.xml
│   │   └── build.gradle.kts
```

## 🚀 Utilisation de l'Application

### Première utilisation

1. **Lancer l'application** → Page de connexion s'affiche
2. **Créer un compte:**
   - Entrer un email valide
   - Entrer un mot de passe (min 6 caractères)
   - Cliquer sur "Créer un compte"

### Connexion

1. Entrer vos identifiants
2. Cliquer sur "Connexion"

### Scanner un Document

1. Sur la page d'accueil, cliquer sur **"Scanner un document"**
2. Choisir une source:
   - **Galerie**: Sélectionner une image existante
   - **Caméra**: Prendre une photo
3. L'image s'affiche dans la prévisualisation
4. Cliquer sur **"Extraire le texte"**
5. Le texte apparaît dans la zone d'édition
6. **Modifier le texte** si nécessaire
7. Cliquer sur **"Sauvegarder"**
8. Le texte est sauvegardé et visible sur la page d'accueil

## 🔬 Architecture du Modèle OCR

### Modèle CNN (Convolutional Neural Network)

```
Input: Images 28x28 en niveaux de gris
├── Conv2D (32 filtres, 3x3) + ReLU + MaxPooling
├── Conv2D (64 filtres, 3x3) + ReLU + MaxPooling
├── Conv2D (128 filtres, 3x3) + ReLU
├── Flatten
├── Dense (256) + Dropout (0.5)
├── Dense (128) + Dropout (0.3)
└── Dense (num_classes) + Softmax
Output: Probabilités pour chaque caractère
```

### Caractéristiques

- **Input**: 28x28 pixels, grayscale
- **Classes**: 10 chiffres (0-9) par défaut, ou 26 lettres (A-Z) si dataset Kaggle
- **Optimisation**: Adam optimizer
- **Loss**: Categorical crossentropy
- **Taille du modèle**: ~2-5 MB (optimisé pour mobile)

### Performance

- Accuracy attendue: **95-99%** sur chiffres manuscrits (MNIST)
- Accuracy attendue: **85-95%** sur lettres manuscrites (A-Z dataset)

## 🛠️ Technologies Utilisées

### Python / Machine Learning
- **TensorFlow 2.14.0**: Framework de deep learning
- **Keras**: API haut niveau pour réseaux de neurones
- **NumPy**: Calcul numérique
- **OpenCV**: Traitement d'images
- **Pandas**: Manipulation de données
- **Matplotlib**: Visualisation

### Android
- **Java**: Langage de programmation
- **TensorFlow Lite**: Inférence ML sur mobile
- **Android SDK**: Framework Android
- **Material Design**: Interface utilisateur

## 📊 Amélioration du Modèle

### Pour améliorer la reconnaissance:

1. **Utiliser un meilleur dataset:**
   - IAM Handwriting Database (documents complets)
   - EMNIST (lettres + chiffres)
   - Datasets multilingues

2. **Augmentation des données:**
   ```python
   from tensorflow.keras.preprocessing.image import ImageDataGenerator
   
   datagen = ImageDataGenerator(
       rotation_range=15,
       width_shift_range=0.1,
       height_shift_range=0.1,
       zoom_range=0.1
   )
   ```

3. **Utiliser Google ML Kit** (alternative recommandée):
   - OCR pré-entraîné de Google
   - Support de multiples langues
   - Meilleure performance sur documents complets
   
   Dans `build.gradle.kts`:
   ```kotlin
   implementation("com.google.mlkit:text-recognition:16.0.0")
   ```

## 🔐 Sécurité

⚠️ **Note importante**: Dans cette version, les mots de passe sont stockés en clair dans SharedPreferences à des fins de démonstration. Pour une application en production:

1. **Hasher les mots de passe:**
   ```java
   import java.security.MessageDigest;
   
   String hashedPassword = hashPassword(password);
   ```

2. **Utiliser un backend:**
   - Firebase Authentication
   - API REST avec base de données sécurisée

3. **Chiffrer SharedPreferences:**
   ```kotlin
   implementation("androidx.security:security-crypto:1.1.0-alpha06")
   ```

## 📝 Permissions Requises

L'application demande les permissions suivantes:

- `CAMERA`: Pour capturer des images
- `READ_EXTERNAL_STORAGE`: Pour lire depuis la galerie
- `WRITE_EXTERNAL_STORAGE`: Pour sauvegarder les images

## 🐛 Résolution de Problèmes

### Erreur: "Modèle OCR non disponible"
- Vérifier que `ocr_model.tflite` et `labels.txt` sont dans `app/src/main/assets/`
- Reconstruire le projet (Build → Rebuild Project)

### Texte mal reconnu
- Améliorer la qualité de l'image
- S'assurer que le texte est lisible et contrasté
- Considérer l'utilisation de Google ML Kit pour de meilleurs résultats

### Crash au lancement
- Vérifier les permissions dans AndroidManifest.xml
- Vérifier que toutes les dépendances sont installées

## 🎓 Ressources Additionnelles

### Datasets
- [MNIST](http://yann.lecun.com/exdb/mnist/): Chiffres manuscrits
- [EMNIST](https://www.nist.gov/itl/products-and-services/emnist-dataset): Lettres + chiffres
- [A-Z Handwritten Alphabets](https://www.kaggle.com/datasets/sachinpatel21/az-handwritten-alphabets-in-csv-format): Lettres A-Z
- [IAM Database](https://fki.tic.heia-fr.ch/databases/iam-handwriting-database): Documents complets

### Tutoriels
- [TensorFlow Lite Guide](https://www.tensorflow.org/lite/guide)
- [Android ML Kit](https://developers.google.com/ml-kit/vision/text-recognition)
- [OCR with TensorFlow](https://www.tensorflow.org/tutorials/images/cnn)

## 📄 Licence

Ce projet est fourni à des fins éducatives.

## 👨‍💻 Auteur

Développé pour le TP2 - Classification sur mobile avec TensorFlow Lite

## 📞 Support

Pour toute question ou problème, veuillez créer une issue dans le repository.

---

**Bon développement! 🚀**
