# 🚀 Guide de Démarrage Rapide - Application OCR Android

## Installation en 5 minutes

### Étape 1: Préparer l'environnement Python

```bash
# Installer les dépendances
pip install -r requirements.txt
```

### Étape 2: Entraîner le modèle

**Option A - Script Python (recommandé pour débutants):**
```bash
python train_ocr_model.py
```

**Option B - Notebook Jupyter (pour expérimentation):**
```bash
jupyter notebook OCR_Text_Recognition_Training.ipynb
# Puis exécuter toutes les cellules
```

### Étape 3: Copier les fichiers dans Android

```bash
# Créer le dossier assets s'il n'existe pas
mkdir -p app/src/main/assets

# Copier les fichiers générés
cp ocr_model.tflite app/src/main/assets/
cp labels.txt app/src/main/assets/
```

### Étape 4: Compiler l'application

1. Ouvrir le projet dans **Android Studio**
2. **Build → Rebuild Project**
3. Lancer sur un émulateur ou appareil physique

---

## Utilisation de l'application

### 1️⃣ Première connexion
- Email: `test@example.com`
- Mot de passe: `password123`
- Cliquer sur **"Créer un compte"**

### 2️⃣ Scanner un document
- Cliquer sur **"Scanner un document"**
- Choisir **Caméra** ou **Galerie**
- Cliquer sur **"Extraire le texte"**

### 3️⃣ Éditer et sauvegarder
- Modifier le texte si nécessaire
- Cliquer sur **"Sauvegarder"**

---

## 📁 Fichiers générés après entraînement

| Fichier | Description | Destination |
|---------|-------------|-------------|
| `ocr_model.tflite` | Modèle TensorFlow Lite | `app/src/main/assets/` |
| `labels.txt` | Liste des caractères reconnus | `app/src/main/assets/` |
| `ocr_model.h5` | Modèle Keras (backup) | - |
| `training_history.png` | Graphiques d'entraînement | - |

---

## ✅ Checklist

- [ ] Python 3.8+ installé
- [ ] Dépendances installées (`pip install -r requirements.txt`)
- [ ] Modèle entraîné (exécuter `train_ocr_model.py`)
- [ ] Fichiers copiés dans `app/src/main/assets/`
- [ ] Android Studio ouvert
- [ ] Projet compilé sans erreurs
- [ ] Application testée

---

## 🎯 Résultats attendus

- **Accuracy**: 95-99% sur chiffres manuscrits
- **Taille du modèle**: ~2-5 MB
- **Temps d'inférence**: < 100ms sur appareil moderne

---

## 🆘 Problèmes courants

### "Module tensorflow not found"
```bash
pip install tensorflow==2.14.0
```

### "Modèle OCR non disponible" dans l'app
Vérifier que les fichiers sont dans `app/src/main/assets/`

### Mauvaise reconnaissance
- Utiliser des images de meilleure qualité
- Entraîner sur un dataset plus large
- Considérer Google ML Kit

---

## 📚 Ressources

- [Documentation complète](README.md)
- [TensorFlow Lite](https://www.tensorflow.org/lite)
- [Datasets Kaggle](https://www.kaggle.com/datasets)

---

**Besoin d'aide?** Consultez le README.md complet
