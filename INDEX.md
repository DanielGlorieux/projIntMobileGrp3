# 📑 INDEX - Navigation rapide du projet

## 🚀 Démarrage rapide

**Nouveau sur le projet ?** Commencez ici :
1. [QUICK_START.md](QUICK_START.md) - Guide de démarrage en 5 minutes
2. [README.md](README.md) - Documentation complète

---

## 📚 Documentation

### Guides principaux
| Document | Description | À lire si... |
|----------|-------------|--------------|
| **[README.md](README.md)** | Documentation complète du projet | Vous voulez tout comprendre |
| **[QUICK_START.md](QUICK_START.md)** | Guide de démarrage rapide | Vous êtes pressé |
| **[PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)** | Résumé du projet et changements | Vous reprenez le projet |

### Guides techniques
| Document | Description | À lire si... |
|----------|-------------|--------------|
| **[ARCHITECTURE.md](ARCHITECTURE.md)** | Architecture détaillée du système | Vous voulez comprendre la structure |
| **[KAGGLE_DATASETS_GUIDE.md](KAGGLE_DATASETS_GUIDE.md)** | Utilisation de datasets Kaggle | Vous voulez améliorer le modèle |
| **[COMMANDS.md](COMMANDS.md)** | Commandes utiles (référence) | Vous cherchez une commande spécifique |

---

## 🐍 Python / Machine Learning

### Fichiers d'entraînement
| Fichier | Type | Description | Utilisation |
|---------|------|-------------|-------------|
| **[train_ocr_model.py](train_ocr_model.py)** | Script | Entraînement standalone | `python train_ocr_model.py` |
| **[OCR_Text_Recognition_Training.ipynb](OCR_Text_Recognition_Training.ipynb)** | Notebook | Entraînement interactif | Jupyter Notebook |
| **[requirements.txt](requirements.txt)** | Config | Dépendances Python | `pip install -r requirements.txt` |

### Fichiers générés (après entraînement)
- `ocr_model.h5` - Modèle Keras sauvegardé
- `ocr_model.tflite` - Modèle TensorFlow Lite (pour Android)
- `labels.txt` - Liste des caractères reconnus
- `training_history.png` - Graphiques d'entraînement

---

## 📱 Android / Java

### Activities
| Fichier | Fonction | Description |
|---------|----------|-------------|
| **[LoginActivity.java](app/src/main/java/com/akilisoft/myapplication/LoginActivity.java)** | Authentification | Page de connexion et inscription |
| **[MainActivity.java](app/src/main/java/com/akilisoft/myapplication/MainActivity.java)** | Accueil | Page d'accueil après connexion |
| **[ScanActivity.java](app/src/main/java/com/akilisoft/myapplication/ScanActivity.java)** | Scan OCR | Page de scan et extraction de texte |
| **[ResultActivity.java](app/src/main/java/com/akilisoft/myapplication/ResultActivity.java)** | ⚠️ Ancien | Peut être supprimé |

### Classes utilitaires
| Fichier | Fonction | Description |
|---------|----------|-------------|
| **[TextRecognizer.java](app/src/main/java/com/akilisoft/myapplication/TextRecognizer.java)** | Moteur OCR | Reconnaissance de texte avec TensorFlow Lite |
| **[ImageUtils.java](app/src/main/java/com/akilisoft/myapplication/ImageUtils.java)** | Utilitaires | Conversion d'images |
| **[ImageClassifier.java](app/src/main/java/com/akilisoft/myapplication/ImageClassifier.java)** | ⚠️ Ancien | Peut être supprimé |

### Layouts XML
| Fichier | Pour | Description |
|---------|------|-------------|
| **[activity_login.xml](app/src/main/res/layout/activity_login.xml)** | LoginActivity | Interface de connexion |
| **[activity_main.xml](app/src/main/res/layout/activity_main.xml)** | MainActivity | Interface d'accueil |
| **[activity_scan.xml](app/src/main/res/layout/activity_scan.xml)** | ScanActivity | Interface de scan |

### Configuration
| Fichier | Description |
|---------|-------------|
| **[AndroidManifest.xml](app/src/main/AndroidManifest.xml)** | Configuration app (activities, permissions) |
| **[build.gradle.kts](app/build.gradle.kts)** | Configuration Gradle (dépendances) |

---

## 🎯 Workflows typiques

### Workflow 1 : Premier démarrage
```
1. Lire QUICK_START.md
2. Installer dépendances : pip install -r requirements.txt
3. Entraîner modèle : python train_ocr_model.py
4. Copier fichiers : cp ocr_model.tflite app/src/main/assets/
5. Compiler : gradlew assembleDebug
6. Tester l'application
```

### Workflow 2 : Améliorer le modèle
```
1. Lire KAGGLE_DATASETS_GUIDE.md
2. Télécharger dataset Kaggle
3. Modifier OCR_Text_Recognition_Training.ipynb
4. Ré-entraîner le modèle
5. Remplacer ocr_model.tflite dans assets
6. Recompiler et tester
```

### Workflow 3 : Modifier l'interface
```
1. Ouvrir activity_*.xml dans Android Studio
2. Modifier le design
3. Ajuster le code Java correspondant
4. Rebuild : gradlew clean assembleDebug
5. Tester sur émulateur
```

### Workflow 4 : Débugger
```
1. Consulter COMMANDS.md pour commandes debug
2. adb logcat pour voir les logs
3. Ajouter Log.d() dans le code Java
4. Recompiler et relancer
5. Analyser les logs
```

---

## 🔍 Trouver rapidement

### "Comment entraîner le modèle ?"
→ [QUICK_START.md](QUICK_START.md) - Section "Étape 2"
→ [train_ocr_model.py](train_ocr_model.py) - Exécuter directement

### "Comment utiliser Kaggle ?"
→ [KAGGLE_DATASETS_GUIDE.md](KAGGLE_DATASETS_GUIDE.md)

### "Comment fonctionne l'OCR ?"
→ [ARCHITECTURE.md](ARCHITECTURE.md) - Section "Pipeline de traitement"
→ [TextRecognizer.java](app/src/main/java/com/akilisoft/myapplication/TextRecognizer.java) - Code

### "Quelle commande pour compiler ?"
→ [COMMANDS.md](COMMANDS.md) - Section "Build Android"

### "Comment résoudre une erreur ?"
→ [README.md](README.md) - Section "Résolution de problèmes"
→ [COMMANDS.md](COMMANDS.md) - Section "Debug et Tests"

### "Quels fichiers ont été modifiés ?"
→ [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - Section "Ce qui a été créé"

---

## 📊 Statistiques du projet

### Lignes de code
| Type | Fichiers | Lignes | Taille |
|------|----------|--------|--------|
| **Java** | 7 | ~800 | ~28 KB |
| **Python** | 1 | ~320 | ~9 KB |
| **XML** | 3 | ~200 | ~15 KB |
| **Markdown** | 6 | ~1500 | ~67 KB |
| **Notebook** | 1 | - | ~18 KB |

### Fichiers par catégorie
- 📄 Documentation : 6 fichiers (67 KB)
- ☕ Java : 7 fichiers (28 KB)
- 🐍 Python : 2 fichiers (27 KB)
- 🎨 XML : 3 fichiers (15 KB)
- ⚙️ Config : 2 fichiers (1 KB)

---

## 🎓 Parcours d'apprentissage

### Niveau 1 : Débutant
1. Lire [QUICK_START.md](QUICK_START.md)
2. Exécuter `train_ocr_model.py`
3. Tester l'application
4. Modifier les couleurs dans XML

### Niveau 2 : Intermédiaire
1. Lire [README.md](README.md) complet
2. Expérimenter avec [OCR_Text_Recognition_Training.ipynb](OCR_Text_Recognition_Training.ipynb)
3. Essayer différents datasets via [KAGGLE_DATASETS_GUIDE.md](KAGGLE_DATASETS_GUIDE.md)
4. Modifier les layouts

### Niveau 3 : Avancé
1. Étudier [ARCHITECTURE.md](ARCHITECTURE.md)
2. Améliorer [TextRecognizer.java](app/src/main/java/com/akilisoft/myapplication/TextRecognizer.java)
3. Optimiser le modèle (quantization, pruning)
4. Implémenter nouvelles fonctionnalités

### Niveau 4 : Expert
1. Implémenter Google ML Kit
2. Ajouter reconnaissance de mots complets
3. Backend avec Firebase
4. Tests automatisés
5. CI/CD

---

## 🆘 Aide rapide

### Problème d'installation Python
```bash
pip install --upgrade pip
pip install -r requirements.txt
```

### Erreur "Modèle non trouvé" sur Android
```bash
mkdir -p app/src/main/assets
cp ocr_model.tflite app/src/main/assets/
cp labels.txt app/src/main/assets/
```

### Gradle build échoue
```bash
gradlew clean
gradlew build --stacktrace
```

### Application crash
```bash
adb logcat | grep -E "(OCR|TextRecognizer|Exception)"
```

---

## 🔗 Liens externes utiles

### Documentation officielle
- [TensorFlow](https://www.tensorflow.org/)
- [TensorFlow Lite](https://www.tensorflow.org/lite)
- [Android Developers](https://developer.android.com/)
- [Keras](https://keras.io/)

### Datasets
- [Kaggle Datasets](https://www.kaggle.com/datasets)
- [MNIST](http://yann.lecun.com/exdb/mnist/)
- [EMNIST](https://www.nist.gov/itl/products-and-services/emnist-dataset)

### Outils
- [Android Studio](https://developer.android.com/studio)
- [Jupyter](https://jupyter.org/)
- [GitHub](https://github.com/)

---

## 📝 Notes importantes

### ⚠️ Avant de commencer
- [ ] Installer Python 3.8+
- [ ] Installer Android Studio
- [ ] Configurer Android SDK
- [ ] Installer dépendances Python

### ✅ Après entraînement
- [ ] Vérifier que ocr_model.tflite existe
- [ ] Vérifier que labels.txt existe
- [ ] Copier les fichiers dans assets/
- [ ] Rebuild le projet Android

### 🔒 Sécurité (pour production)
- [ ] Hasher les mots de passe
- [ ] Utiliser backend (Firebase)
- [ ] Chiffrer SharedPreferences
- [ ] Ajouter ProGuard

---

## 🎯 Checklist de réussite

### Phase 1 : Configuration ✓
- [x] Documentation créée
- [x] Code Python créé
- [x] Code Android créé
- [ ] Dépendances installées
- [ ] Projet compilable

### Phase 2 : Entraînement
- [ ] Modèle entraîné
- [ ] Accuracy > 95%
- [ ] Fichiers .tflite et labels.txt générés
- [ ] Fichiers copiés dans assets/

### Phase 3 : Test Android
- [ ] Application compile
- [ ] Login fonctionne
- [ ] Scan fonctionne
- [ ] OCR extrait du texte
- [ ] Édition fonctionne
- [ ] Sauvegarde fonctionne

### Phase 4 : Amélioration
- [ ] Testé avec vrais documents
- [ ] Performance satisfaisante
- [ ] UI améliorée
- [ ] Documentation mise à jour

---

## 📞 Support

### Documentation interne
Tous vos questions ont probablement une réponse dans ce projet.
Utilisez la recherche (`Ctrl+F`) dans les fichiers markdown.

### Ordre de lecture recommandé
1. Ce fichier (INDEX.md) - Vue d'ensemble
2. [QUICK_START.md](QUICK_START.md) - Démarrage
3. [README.md](README.md) - Guide complet
4. [ARCHITECTURE.md](ARCHITECTURE.md) - Technique
5. [COMMANDS.md](COMMANDS.md) - Référence

---

**Tout est prêt ! Bon développement ! 🚀**

*Dernière mise à jour : 2025*
