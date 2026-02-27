# PD2S - Distributed and Secure Data Sharing

## Description
PD2S is a **distributed and secure data sharing system**.
It allows a **central hub (R)** to query and retrieve data from multiple **distributed nodes (Xi)** **without ever accessing the raw data**.

- Data is **encrypted** on Xi nodes before storage.
- Queries use **hashed indexes** to protect confidentiality.
- **GDPR-compliant**: secure deletion and traceability.

---

## Project Structure
```
/project
├── entity-xi
│ ├── backend/ # REST API, encryption, storage, indexing
│ └── frontend/ # Simple interface for data submission
├── hub-r
│ ├── backend/ # Central hub, decrypting and displaying results
│ └── frontend/ # Search and visualization interface
```

---

## Installation (Backend)

1. Clone the project:
```bash
git clone <project-url>  TODO to complet
```

2. Enable Git hooks (once after cloning):
```bash
git config core.hooksPath .githooks
```

> This activates the `pre-commit` hook that automatically formats the code with Spotless before each commit.


## Git / Commit Standards

The project uses Husky + Commitlint for consistent commits.

Commit format:
```bash
<type>(<scope>): Subject
```

Example:
```bash
feat(project): Create backend folders for entity-xi and hub-r
```

##  Technologies Used

- Java Spring Boot (backend)

- AES / RSA / SHA256 for security

- (frontend) ----- TODO to complet

- Git + Husky + Commitlint for commit quality


## Author / Team

- PFE 2025-2026 Team

- Project supervised by: M.David Auber