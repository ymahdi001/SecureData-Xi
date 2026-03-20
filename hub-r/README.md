# Hub-R

Cette application permet de rechercher et récupérer des données stockés par les entités. Elle est conçue pour fonctionner en conjonction avec les entités qui stockent les données de manière chiffrée, et elle utilise des indexes de hachage pour permettre une recherche efficace sans compromettre la sécurité des données. Hub-R est responsable du déchiffrement des données récupérées, tandis que les entités ne font que stocker et fournir les fichiers chiffrés.

## Fonctionnalités

- Recherche de données : Les utilisateurs peuvent rechercher des données stockées par les entités. La recherche est effectuée à l'aide d'indexes de hachage basés sur les champs configurés dans `hash-index.config.properties`.
- Récupération de données : Hub-R peut récupérer les fichiers chiffrés à l'aide des index de hachage, puis les déchiffrer pour fournir les données en clair à l'utilisateur.
- Sécurité : L'application utilise JWT pour sécuriser les endpoints et nécessite une authentification pour accéder aux fonctionnalités de recherche et de récupération.
- Configuration flexible : Les paramètres de l'application, y compris la connexion à MongoDB, la clé privée RSA pour le déchiffrement, les paramètres de sécurité JWT, et les indexes de hachage peuvent être configurés via des fichiers de configuration. Ainsi qu'un fichier `xi-list.json` pour la liste des addresses des entités pour pouvoir faire les requêtes de récupération.
- Interface utilisateur : L'application fournit une interface web pour faciliter la recherche et la récupération des données.
  
## Installation

### Prérequis

- MongoDB
- Java 21

### Étapes d'installation

1. Récupérer l'archive de l'application depuis la release GitLab.
2. Extraire l'archive.
3. Configurer les paramètres dans le fichier `application.properties`. Vous devrez:
   - Configurer la connexion à MongoDB.
   - Configurer la clé privée (normalement déjà configurée par Hub-R). Vous devez utiliser la clé privée RSA correspondante à la clé publique fournie aux entités pour chiffrer les données. Voir la section "Clé RSA" ci-dessous pour plus de détails.
   - Le port de l'application (par défaut 8082).
   - Le compte administrateur (par défaut admin/admin).
   - L'authentification JWT (secret, durée de validité des tokens).
        - Le secret-key doit être une chaîne d'au moins 32 caractères pour assurer la sécurité des tokens JWT.
   - Des commentaires sont présents dans le fichier pour vous guider dans la configuration.
4. Configurer les indexes pour la recherche des données dans le fichier `hash-index.config.properties`. Assurez-vous que les champs indexés correspondent à ceux utilisés par les entités pour le hachage des données. Si les champs ne correspondent pas, la recherche peut ne pas fonctionner correctement.
5. Configurer la liste des entités dans le fichier `xi-list.json`. Ce fichier doit contenir les adresses des entités pour pouvoir faire les requêtes de récupération. Assurez-vous que les adresses sont correctes et que les entités sont accessibles depuis Hub-R.
6. Lancer l'application avec la commande suivante :

```bash
java -jar hub-r.jar
```

## Utilisation

Vous pouvez lancer l'application via le navigateur en accédant à `http://localhost:8082` (ou le port que vous avez configuré). Vous devrez vous connecter avec les identifiants administrateur que vous avez configurés. Une fois connecté, vous pourrez déposer des fichiers, les supprimer à l'aide de tags.

## Exemples de configuration

### application.yml

```yaml
spring:
    config:
        import: "optional:file:./hash-index-config.properties"
    application:
        name: backend
    mongodb: # Replace with your MongoDB connection string
        uri: ${MONGO_URI:mongodb://localhost:27017/hubR_db}

server: # Server configuration
    # The 'port' property defines the port on which the application will run. You can change this to any available port on your system.
    port: 8082

admin: # Admin credentials for accessing the application
    # Replace with your desired admin username and password. It's recommended to change these from the default values for security reasons.
    username: admin
    password: admin_password_here

application:
    security:
        jwt: # JWT configuration for securing the application
            secret-key: your_jwt_secret_key_here
            expiration: time_in_milliseconds_here

rsa: # Replace with your actual RSA private key
    private-key: rsa_private_key_here
```

Vous pouvez générer un secret-key avec la commande suivante:

```bash
openssl rand -base64 32
```

### hash-index-config.properties

```properties
# Hash Index Configuration Properties
# Liste des champs indexés
hash-index.fields=firstname,lastname,email,city
# Combinaisons de champs pour les indexes de hachage
hash-index.hash-indexes[0]=firstname,lastname
hash-index.hash-indexes[1]=email,city
```

### xi-list.json

Vous n'avez pas besoin de redémarrer l'application après avoir modifié ce fichier, c'est pris en compte dynamiquement mais assurez-vous que les adresses des entités sont correctes.

```json
[
    { "url": "https://entity1.example.com", "label": "Entity 1" },
    { "url": "https://entity2.example.com", "label": "Entity 2" },
    { "url": "https://entity3.example.com", "label": "Entity 3" }
]
```

## Clé RSA

Pour le chiffrement et le déchiffrement des données, Hub-R utilise une paire de clés RSA. Les entités utilisent la clé publique pour chiffrer les données avant de les stocker, tandis que Hub-R utilise la clé privée pour déchiffrer les données lorsqu'elles sont récupérées.
Vous devez générer une paire de clés RSA et configurer la clé publique dans les entités et la clé privée dans Hub-R. Assurez-vous que la clé privée est protégée et ne la partagez pas.
Voici comment générer une paire de clés RSA en utilisant OpenSSL :

```bash
    openssl genrsa -out private_key.pem 2048
    openssl rsa -in private_key.pem -pubout -out public_key.pem
```

Ensuite, vous pouvez copier le contenu de `private_key.pem` dans la configuration de Hub-R et le contenu de `public_key.pem` dans la configuration des entités.
La clé privée doit être sur une seule ligne dans le fichier de configuration, sans les en-têtes et pieds de page (-----BEGIN RSA PRIVATE KEY----- et -----END RSA PRIVATE KEY-----).
Vous pouvez utiliser la commande suivante pour convertir la clé privée/publique en une seule ligne :

```bash
    grep -v -- "-----" private_key.pem | tr -d '\n\r' > private_key_oneline.pem
    grep -v -- "-----" public_key.pem | tr -d '\n\r' > public_key_oneline.pem
```

Vous pouvez ensuite copier le contenu de `private_key_oneline.pem` et `public_key_oneline.pem` dans les fichiers de configuration respectifs.

## Quelques conseils

Si vous rencontrez des problèmes lors de l'installation ou de l'exécution de l'application, voici quelques conseils pour vous aider à résoudre les problèmes courants :
- Assurez-vous que MongoDB est en cours d'exécution et que la connexion est correctement configurée dans `application.properties`.
- Vérifiez que les champs configurés dans `hash-index.config.properties` correspondent à ceux utilisés par les entités pour le hachage des données.
- Assurez-vous que les adresses des entités dans `xi-list.json` sont correctes et que les entités sont accessibles depuis Hub-R.
- Vérifiez que la clé privée RSA est correctement configurée et correspond à la clé publique utilisée par les entités pour chiffrer les données.
- Vérifiez que les ports utilisés par l'application et MongoDB ne sont pas bloqués par un pare-feu ou utilisés par une autre application.
- Vérifiez que les configurations sont correctement formatées et qu'il n'y a pas d'erreurs de syntaxe dans les fichiers de configuration.