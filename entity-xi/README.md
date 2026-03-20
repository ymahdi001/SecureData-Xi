# Entity XI

Cette application permet de déposer des fichiers sur un serveur qui seront chiffrés et stockés de manière sécurisée, ainsi que de les supprimer à l'aide de tags, et de les récupérer à l'aide d'index. Il est impossible pour l'entité de lire et de déchiffrer les données, elle permet seulement de récupérer des données à l'aide d'index. Le déchiffrement des données est effectué par un autre service Hub-R.

## Fonctionnalités

- Dépôt de fichiers : Les utilisateurs peuvent déposer des fichiers sur le serveur. Les fichiers sont chiffrés avant d'être stockés.
- Suppression de fichiers : Les utilisateurs peuvent supprimer des fichiers à l'aide de tags associés aux fichiers.
- Récupération de fichiers : Seule Hub-R peut récupérer les fichiers à l'aide d'index basés sur les champs configurés dans `hash-index.config.properties`. L'entité ne peut pas lire ou déchiffrer les données, elle ne fait que stocker et fournir les fichiers chiffrés.
- Sécurité : L'application utilise JWT pour sécuriser les endpoints et nécessite une authentification pour accéder aux fonctionnalités de dépôt, suppression.
- Configuration flexible : Les paramètres de l'application, y compris la connexion à MongoDB, la clé publique RSA, les paramètres de sécurité JWT, et les indexes de hachage peuvent être configurés via des fichiers de configuration.
- Interface utilisateur : L'application fournit une interface web pour faciliter le dépôt et la gestion des fichiers.
- Indexation : Les fichiers sont indexés en fonction des champs configurés, ce qui permet une récupération efficace par Hub-R.

## Installation

### Prérequis

- MongoDB - un script d'installation de MongoDB est disponible dans le dossier `scripts`.
- Java 21

### Étapes d'installation

1. Récupérer l'archive de l'application depuis la release GitLab.
2. Extraire l'archive.
3. Configurer les paramètres dans le fichier `application.properties`. Vous devrez:
   - Configurer la connexion à MongoDB.
   - Configurer la clé publique (normalement déjà configurée par Hub-R).
   - Le port de l'application (par défaut 8080).
   - Le compte administrateur (par défaut admin/admin).
   - L'authentification JWT (secret, durée de validité des tokens).
      - Le secret-key doit être une chaîne d'au moins 32 caractères pour assurer la sécurité des tokens JWT.
   - Des commentaires sont présents dans le fichier pour vous guider dans la configuration.
4. Configurer les indexes pour la recherche des données dans le fichier `hash-index.config.properties`.
5. Lancer l'application avec la commande suivante :

```bash
java -jar entity-xi.jar
```

## Utilisation

Vous pouvez lancer l'application via le navigateur en accédant à `http://localhost:8080` (ou le port que vous avez configuré). Vous devrez vous connecter avec les identifiants administrateur que vous avez configurés. Une fois connecté, vous pourrez déposer des fichiers, les supprimer à l'aide de tags.

## Exemples de configuration

### application.yml

```yaml
spring:
   config:
      import: "optional:file:./hash-index-config.properties"
   application:
      name: backend
   messages:
      basename: messages
   mongodb:
      # Remplacez par votre chaîne de connexion MongoDB
      uri: mongodb://localhost:27017/pd2s

rsa: # Remplacez par votre clé publique RSA réelle
   public-key: rsa_public_key_here

server: # Configuration du serveur
   # Le port sur lequel l'application sera lancée (par défaut 8080)
   port: $8080

admin: # Identifiants administrateur
   # Changez ces valeurs par défaut pour plus de sécurité
   username: admin
   password: admin_password_here

application:
   security:
      jwt: # Configuration JWT
         secret-key: your_jwt_secret_key_here
         expiration: time_in_milliseconds_here
```

Vous pouvez générer un secret-key avec la commande suivante:

```bash
openssl rand -base64 32
```

### hash-index-config.properties

```properties
# Hash Index Configuration Properties
# Liste des champs indexés
hash-index.fields=firstname,lastname,city,email
# Combinaisons de champs pour les indexes de hachage
hash-index.hash-indexes[0]=firstname,lastname
hash-index.hash-indexes[1]=city,email
```

## Backup et restauration de MongoDB

Un script de backup et de restauration de MongoDB est disponible dans le dossier `scripts`: `backup_mongodb.sh`. Ce script utilise `mongodump` pour créer une sauvegarde de la base de données et `mongorestore` pour restaurer à partir d'une sauvegarde. Le script détecte automatiquement les paramètres de connexion à MongoDB à partir des fichiers de configuration `application.yml`. Vous pouvez l'utiliser pour sauvegarder régulièrement votre base de données ou pour restaurer à partir d'une sauvegarde en cas de besoin.

### Backup

Pour effectuer un backup de la base de données MongoDB, utilisez la commande suivante :

```bash
./scripts/backup_mongodb.sh
```

### Restauration

Pour restaurer la base de données à partir d'une sauvegarde, utilisez la commande suivante :

```bash
./scripts/backup_mongodb.sh --restore
```

Cela restaurera la base de données à partir du dernier backup effectué. Assurez-vous que le service MongoDB est en cours d'exécution avant de lancer la restauration. Vous pouvez également spécifier un fichier de sauvegarde particulier à restaurer en utilisant `--restore <backup_file>`.

### Vérification du statut de l'application

Un script de vérification du statut de l'application est disponible dans le dossier `scripts`: `check_xi_status.sh`. Ce script vérifie si l'application est accessible à l'URL configurée et si la connexion à MongoDB est fonctionnelle. Vous pouvez l'utiliser pour diagnostiquer les problèmes de connectivité ou pour vérifier que l'application fonctionne correctement après une installation/réinstallation.

## Réinstallation de l'application

Vous pouvez archiver le dossier de l'application pour le sauvegarder, puis le supprimer et le réinstaller en suivant les étapes d'installation ci-dessus. Assurez-vous de sauvegarder votre base de données MongoDB avant de réinstaller l'application surtout sur une nouvelle machine, et de restaurer la base de données après la réinstallation pour retrouver vos données.

## Quelques conseils

Si vous rencontrez des problèmes lors de l'installation ou de l'exécution de l'application, voici quelques conseils pour vous aider à résoudre les problèmes courants :
- Assurez-vous que MongoDB est en cours d'exécution et que la connexion est correctement configurée dans `application.properties`.
- Vérifiez que les champs configurés dans `hash-index.config.properties` correspondent à ceux utilisés par les entités pour le hachage des données.
- Assurez-vous que les adresses des entités dans `xi-list.json` sont correctes et que les entités sont accessibles depuis Hub-R.
- Vérifiez que la clé privée RSA est correctement configurée et correspond à la clé publique utilisée par les entités pour chiffrer les données.
- Vérifiez que les ports utilisés par l'application et MongoDB ne sont pas bloqués par un pare-feu ou utilisés par une autre application.
- Vérifiez que les configurations sont correctement formatées et qu'il n'y a pas d'erreurs de syntaxe dans les fichiers de configuration.