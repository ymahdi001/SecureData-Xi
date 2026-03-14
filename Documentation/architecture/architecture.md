```mermaid
graph TD
%% Utilisateurs
U1[Utilisateur déposant]
U2[Utilisateur chercheur]

    %% Interfaces Web
    UI_Xi[Interface Web Xi]
    UI_R[Interface Web R]

    %% Hub et nœuds
    R[Hub R]
    X1[Xi - Nœud 1]
    X2[Xi - Nœud 2]
    X3[Xi - Nœud 3]

    %% Librairies communes
    Auth[Lib JWT / Authentification]
    IndexHash[Lib Hash des index]

    %% --- Dépôt de données ---
    U1 -->|HTTPS + AuthLib| UI_Xi
    UI_Xi -->|HTTPS + AuthLib| X1
    UI_Xi -->|HTTPS + AuthLib| X2
    UI_Xi -->|HTTPS + AuthLib| X3

    X1 -->|Décryptage + Hash via IndexHash| IndexHash
    X2 -->|Décryptage + Hash via IndexHash| IndexHash
    X3 -->|Décryptage + Hash via IndexHash| IndexHash

    %% --- Recherche ---
    U2 -->|HTTPS + AuthLib| UI_R
    UI_R -->|Requête index haché| R
    R -->|Broadcast index haché| X1
    R -->|Broadcast index haché| X2
    R -->|Broadcast index haché| X3

    %% --- Librairies utilisées ---
    R -->|Utilise IndexHash| IndexHash
    X1 -->|Utilise IndexHash| IndexHash
    X2 -->|Utilise IndexHash| IndexHash
    X3 -->|Utilise IndexHash| IndexHash

    U1 -->|Utilise AuthLib| Auth
    U2 -->|Utilise AuthLib| Auth
    R -->|Utilise AuthLib| Auth
    X1 -->|Utilise AuthLib| Auth
    X2 -->|Utilise AuthLib| Auth
    X3 -->|Utilise AuthLib| Auth
```