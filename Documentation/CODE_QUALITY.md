# 📝 Configuration Husky v8+ et Commitlint

Pour garantir des commits uniformes et conformes aux conventions, voici la configuration correcte pour Husky v8+.

---

## 1️⃣ Installer Husky

installe Husky dans le projet :

```bash
npm install --save-dev husky
```

## 2️⃣ Activer Husky dans le projet
```bash
npx husky install
```
Cette commande crée le dossier .husky/ avec _ et husky.sh correctement.
Vérifie avec :

```bash
ls -la .husky
```

## 3️⃣ Créer le hook commit-msg manuellement
# Crée le fichier du hook
```bash
touch .husky/commit-msg
```

Ensuite, ouvre .husky/commit-msg dans ton éditeur et ajoute ceci :

```bash
#!/bin/sh
. "$(dirname "$0")/_/husky.sh"

npx --no-install commitlint --edit "$1"

```


## 4️⃣ Rendre le hook exécutable
```bash
chmod +x .husky/commit-msg
```


## 🪝 Hook pre-commit Husky

Pour exécuter automatiquement des tests, linters ou commandes avant chaque commit, on utilise un **hook pre-commit**.

---

### 1️⃣ Créer le hook `pre-commit`

Dans le dossier racine du projet, lancez :

```bash
touch .husky/pre-commit
```

### 2️⃣ Ajouter le contenu du hook
Ouvrez .husky/pre-commit dans votre éditeur et ajoutez :
```bash
#!/bin/sh
. "$(dirname "$0")/_/husky.sh"

# Exemple : lancer tests
echo "Lancement des tests... + linter"


# Exemple : lancer le linter frontend (si dossier frontend)
# (cd frontend && npm run lint)

# Exemple : lancer le linter backend (si dossier backend)
# (cd backend && mvn test && mvn checkstyle:check)

echo "Pré-commit terminé ✅"
```
Chaque commande ici sera exécutée avant chaque commit.
Si une commande retourne une erreur, le commit sera bloqué.

##  3️⃣ Rendre le hook exécutable
```bash
chmod +x .husky/pre-commit
```

## ✅ Tester un commit
```bash
git add .
git commit -m "feat(api): test commitlint"
```

Si le message respecte les règles → le commit passe ✅

Sinon → le commit est bloqué avec un message d’erreur ❌



## 🔍 Qualité du code & Analyse statique

Ce projet utilise des plugins Maven pour le formatage du code et l’analyse statique.
Ces outils sont configurés directement dans le fichier `pom.xml` (pas via Spring Initializr).

### 🖌️ Formatage du code

Pour formater automatiquement le code :
- Vérifier le format
```bash
mvn spotless:check
```
- Corriger automatiquement
```bash
mvn spotless:apply
```

##  📊 Analyse statique du code

Pour lancer les outils d’analyse statique :
```bash
mvn checkstyle:check
mvn spotbugs:check

```

Pour lancer l’outil de couverture de tests:
```bash
mvn clean test 
```

pour voir le résultat, consultez:
```bash
target/site/index.html 
```