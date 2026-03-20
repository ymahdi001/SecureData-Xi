# PD2S - Distributed and Secure Data Sharing

## Description
PD2S is a **distributed and secure data sharing system**.
It allows a **central hub (R)** to query and retrieve data from multiple **distributed nodes (Xi)** **without ever accessing the raw data**.

- Data is **encrypted** on Xi nodes before storage.
- Queries use **hashed indexes** to protect confidentiality.
- **GDPR-compliant**: secure deletion and traceability.

---
## Table of Contents

1. [Project Structure](#project-structure)
2. [Prerequisites](#prerequisites)
3. [Development Installation](#development-installation)
4. [Release Installation](#release-installation)
5. [Running the Project](#running-the-project)
6. [Tests and Coverage](#tests-and-coverage)
7. [Git / Commit Standards](#git--commit-standards)
8. [Contribution](#contribution)
9. [Technologies Used](#technologies-used)
9. [Authors / Supervision](#authors--supervision)
----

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
## Prerequisites

- **Java JDK 21+**
- **MongoDB**
- **Node.js / npm** (for frontend)
- **Maven** (or Gradle)
------

## Development Installation

1. Clone the project:

```bash
git clone https://gitlab.emi.u-bordeaux.fr/pfe-data-network/projet
cd <projet>
```

2. Enable Git hooks (Husky)

```bash
git config core.hooksPath .githooks
```
This activates the pre-commit hook that automatically formats the code with Spotless before each commit.

3. Backend Configuration

Copy or modify configuration files as needed:

- `hub-r/backend/application.yml`
- `hub-r/backend/hash-index-config.properties`
- `entity-xi/backend/application.yml`
- `entity-xi/backend/hash-index-config.properties`
- `entity-xi/backend/xi-list.json`

## Release Installation

You can download the latest release from the GitLab repository here: [PD2S Releases](https://gitlab.emi.u-bordeaux.fr/pfe-data-network/projet/-/releases).

There you will find 2 tar.gz files for the Hub-R and Entity-Xi components, each containing a README with installation and Configuration instructions. Make sure to follow those instructions carefully to set up the project correctly. They also include a .jar file and configuration files that you can use to run the project without needing to build it from source.

To extract the tar.gz files, you can use the following command in your terminal:

```bash
tar -xzf <filename>.tar.gz
```

## Running the Project

### Backend

#### Hub-R
```bash
cd hub-r/backend
mvn spring-boot:run
```

#### Entity-Xi
```bash
cd entity-xi/backend
mvn spring-boot:run
```

## Tests and Coverage

Run unit tests and generate JaCoCo coverage report:

```bash
mvn clean test
```

Run performance tests:

```bash
mvn clean test -DrunPerf=true -Dgroups=performance
```

Check code formatting and static analysis:
```bash
mvn spotless:check
mvn checkstyle:check
mvn spotbugs:check
```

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

## Contribution

1. Create a branch `feature/<feature-name>` from `dev` or `main`.
2. Implement your changes / fixes.
3. Ensure all tests pass and code is properly formatted.
4. Commit using the correct commit format.
5. Push your branch and create a Merge Request (or Pull Request).

## Technologies Used

- **Backend:** Java + Spring Boot
- **Frontend:** React
- **Security:** AES-GCM, RSA, SHA-256
- **Database:** MongoDB
- **Testing and Code Quality:**
  - Backend: JUnit, JaCoCo, Spotless, Checkstyle, SpotBugs
  - Frontend: Vitest, React Testing Library
- **Git / CI:** GitLab, Husky, Commitlint

## Authors / Supervision

- **PFE 2025-2026 Team**
- **Project supervised by:** M. David Auber