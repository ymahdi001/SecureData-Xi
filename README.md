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

## Xi quick install from archive

You can install Xi from an archive in one command:

```bash
chmod +x entity-xi/scripts/install_xi_from_archive.sh
sudo entity-xi/scripts/install_xi_from_archive.sh --archive /path/to/xi-package.tar.gz
```

The script now supports 3 runtime modes:

- `--runtime auto` (default):
  - uses `docker-compose.xi.yml` if present in the archive
  - otherwise uses `backend-*.jar` if present
- `--runtime compose`: force Docker Compose mode
- `--runtime jar`: force Java JAR mode (no Docker Compose)

Useful options and examples:

```bash
# Reinstall quickly in the same folder
sudo entity-xi/scripts/install_xi_from_archive.sh \
	--archive /path/to/xi-package.tar.gz \
	--install-dir /opt/pd2s-xi \
	--project-name pd2s_xi \
	--reinstall

# Force non-compose install (jar mode)
sudo entity-xi/scripts/install_xi_from_archive.sh \
	--archive /path/to/entity-xi-0.2.0.tar.gz \
	--runtime jar

# Install files only (do not start services)
sudo entity-xi/scripts/install_xi_from_archive.sh \
	--archive /path/to/entity-xi-0.2.0.tar.gz \
	--runtime jar \
	--skip-start
```

Notes:

- In `compose` mode, the script sets `COMPOSE_PROJECT_NAME` to keep stable Docker volume names across reinstalls.
- In `jar` mode, only the Xi backend is started (requires `java` + a reachable MongoDB instance).

## Xi backup and quick restore (MongoDB + config)

Use these scripts to copy Xi data and configuration for fast disaster recovery:

- `entity-xi/scripts/backup_xi_state.sh`
- `entity-xi/scripts/restore_xi_state.sh`

Examples:

```bash
# Create a backup archive (auto-detect compose/local mode)
sudo entity-xi/scripts/backup_xi_state.sh \
	--install-dir /opt/pd2s-xi \
	--output /opt/pd2s-xi/backups/xi-backup-$(date +%Y%m%d-%H%M%S).tar.gz

# Restore everything (MongoDB + config)
sudo entity-xi/scripts/restore_xi_state.sh \
	--backup /opt/pd2s-xi/backups/xi-backup-YYYYMMDD-HHMMSS.tar.gz \
	--install-dir /opt/pd2s-xi

# Restore only database
sudo entity-xi/scripts/restore_xi_state.sh \
	--backup /opt/pd2s-xi/backups/xi-backup-YYYYMMDD-HHMMSS.tar.gz \
	--install-dir /opt/pd2s-xi \
	--skip-config

# Restore only config files
sudo entity-xi/scripts/restore_xi_state.sh \
	--backup /opt/pd2s-xi/backups/xi-backup-YYYYMMDD-HHMMSS.tar.gz \
	--install-dir /opt/pd2s-xi \
	--skip-db
```

Notes:

- In compose mode, backup/restore uses the `mongo` service via Docker Compose.
- In local/jar mode, backup/restore uses `mongodump` and `mongorestore` installed on the host.

## Verify Xi after reinstall

Use this script to validate that Xi is working after reinstall/restore:

- `entity-xi/scripts/verify_xi_after_reinstall.sh`

Examples:

```bash
# Auto-detect mode and backend URL
sudo entity-xi/scripts/verify_xi_after_reinstall.sh \
	--install-dir /opt/pd2s-xi

# Force compose mode
sudo entity-xi/scripts/verify_xi_after_reinstall.sh \
	--install-dir /opt/pd2s-xi \
	--runtime compose

# Force local/jar mode with explicit Mongo URI
sudo entity-xi/scripts/verify_xi_after_reinstall.sh \
	--install-dir /opt/pd2s-xi \
	--runtime local \
	--mongo-uri mongodb://localhost:27017/pd2s
```

The verification checks:

- Backend availability via `POST /api/fetch`
- MongoDB connectivity (`ping`) in compose or local mode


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