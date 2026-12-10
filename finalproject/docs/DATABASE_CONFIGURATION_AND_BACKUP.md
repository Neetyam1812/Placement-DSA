# Placement DSA — Database Configuration, Data Protection & Backup Guide

## 1. Active Database Architecture

- **Primary Local Development Database:** Persistent H2 File Database
- **Exact Database File Path:** `./data/placement_dsa_db.mv.db` (relative to project root `finalproject/`)
- **JDBC URL:** `jdbc:h2:file:./data/placement_dsa_db;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE;MODE=MySQL`
- **Hibernate Dialect:** `spring.jpa.database=h2` (Hibernate `6.6.8.Final` resolves `org.hibernate.dialect.H2Dialect` for H2 `2.3.232`)
- **Schema Management (`application.properties`):** `spring.jpa.hibernate.ddl-auto=update` (never `create` or `create-drop` in runtime profiles)
- **Eclipse & Maven Wrapper Parity:** Both Maven Wrapper (`.\mvnw.cmd spring-boot:run`) and Eclipse Run (`DsaApplication.launch` with `WORKING_DIRECTORY=${workspace_loc:dsa}`) resolve `./data/placement_dsa_db.mv.db` identically from the project root directory.
- **Automated Test Isolation:** `src/test/resources/application.properties` binds automated tests strictly to in-memory `jdbc:h2:mem:testdb` so running `.\mvnw.cmd clean test` or `.\mvnw.cmd clean package` never touches `./data/placement_dsa_db.mv.db`.

## 2. Preserved Production MySQL Profile

A standalone MySQL 8 configuration is preserved independently without automatic MySQL-to-H2 fallback or suppressed database exceptions:

- `src/main/resources/application-mysql.properties` (`-Dspring.profiles.active=mysql`)
- `src/main/resources/application-prod.properties` (`-Dspring.profiles.active=prod`)

Activate when running against MySQL 8:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

or with environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`). If MySQL is unreachable under `mysql` or `prod`, Spring Boot fails fast with the real connection exception rather than switching databases silently.

## 3. Safe Backup & Restore Instructions (Windows & Eclipse)

Always stop the application cleanly before copying, moving, or inspecting database files.

### Step 1 — Stop the Application Completely
1. **In Eclipse:** Open the **Console** view and click the red **Terminate** (Stop) button until the Java process finishes and no `*.lock.db` / `*.trace.db` locks remain active.
2. **Or in PowerShell:** Confirm port `8081` is not listening:
   ```powershell
   Get-NetTCPConnection -LocalPort 8081 -ErrorAction SilentlyContinue
   ```

### Step 2 — Create a Timestamped Backup of the Complete `data/` Folder
```powershell
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
Copy-Item -Path '.\data' -Destination ".\backups\data-backup-$stamp" -Recurse -Force
Get-FileHash ".\backups\data-backup-$stamp\placement_dsa_db.mv.db" -Algorithm SHA256
```

### Step 3 — Verify Backup Integrity Before Maintenance
Confirm `placement_dsa_db.mv.db` in the backup directory has a non-zero file size matching the source `.\data\placement_dsa_db.mv.db` SHA-256 hash.

### Step 4 — Restore from Backup (If Needed)
1. Stop the application cleanly (Step 1).
2. Rename the broken folder aside rather than deleting immediately:
   ```powershell
   Rename-Item '.\data' ".\data-old-$((Get-Date).ToString('yyyyMMdd-HHmmss'))"
   ```
3. Restore the verified backup folder back to `.\data`:
   ```powershell
   Copy-Item -Path '.\backups\data-backup-<timestamp>' -Destination '.\data' -Recurse -Force
   ```
4. Restart the application via `.\mvnw.cmd spring-boot:run` or Eclipse **Run -> DsaApplication**.
