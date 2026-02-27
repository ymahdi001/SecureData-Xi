```mermaid
flowchart TD
    %% Styles
    classDef aes fill:#ff99cc,stroke:#333,stroke-width:1px
    classDef rsa fill:#6699ff,stroke:#333,stroke-width:1px
    classDef base64 fill:#ffeb99,stroke:#333,stroke-width:1px
    classDef iv fill:#9f9,stroke:#333,stroke-width:1px
    classDef plaintext fill:#a0d8f1,stroke:#333,stroke-width:1px

    %% Données
    A[PlainText 📄]:::plaintext --> B[AES/GCM Encrypt 🔒]:::aes
    IV[IV 12 bytes 🟢]:::iv --> B
    AESKey[AES Key 32 bytes 🔑]:::aes --> B
    B --> C[CipherText + Tag 🟣]:::aes
    C --> D[Base64 Encode ✉️]:::base64
    D --> E[encryptedPayload_text ✉️]:::base64

    %% Clé
    AESKey --> F[RSA Encrypt 🔐]:::rsa
    F --> G[Encrypted AES Key 🧩]:::rsa
    G --> H[Base64 Encode ✉️]:::base64
    H --> I[encryptedKey_text ✉️]:::base64

    %% Transmission
    E --> T[Transmission / Storage ✉️]:::base64
    I --> T
    IV --> T

    %% Déchiffrement
    T --> J[RSA Decrypt private key 🧩]:::rsa
    J --> K[AES Key 32 bytes 🔑]:::aes
    T --> L[Base64 Decode encryptedPayload ✉️]:::base64
    L --> M[AES/GCM Decrypt 🔒]:::aes
    K --> M
    IV --> M
    M --> N[PlainText récupéré 📄]:::plaintext
```
### 🔹 Légende des icônes et couleurs
### 🔹 Légende des icônes et étapes

| Icône | Étape | Description |
|-------|-------|------------|
| 🔑 | AES SecretKey (32 bytes) | Clé symétrique AES-256 utilisée pour chiffrer les données |
| 📄 | PlainText / résultat | Message original ou déchiffré |
| 🟢 | IV (12 bytes) | Vecteur d’initialisation requis par AES-GCM |
| 🔒 | AES/GCM Encrypt / Decrypt | Chiffrement authentifié AEAD (confidentialité + intégrité) |
| 🟣 | CipherText + Tag | Données chiffrées accompagnées du tag d’authentification |
| ✉️ | Base64 Encode / Decode | Encodage texte pour transport ou stockage |
| 🧩 | RSA Encrypt / Decrypt | Chiffrement asymétrique de la clé AES |

```