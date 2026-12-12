product-service

## Java DynamoDB migrations

Migration classes live in `src/main/java/com/luxeretail/shared/infrastructure/migration`. Each implements `DynamoMigration`.
Run these commands from product-service in Git Bash, Linux, or macOS with Java 17 and Maven on PATH.
The database must already be running. The script builds the current Java code before each command.

```sh
sh scripts/migration-status.sh
sh scripts/add-migration.sh
# Enter a PascalCase name when prompted, such as AddCategoryIndex.
# Edit the generated Java class to define the database change.
sh scripts/apply-migrations.sh
sh scripts/migration-status.sh
```

The add-migration command generates a numbered Java template. Implement its apply method using the AWS SDK.
It does not infer changes from domain classes. Apply runs pending migrations and records their results.
Status reads the migration history without writing to the database.

The CLI defaults to DynamoDB Local at http://localhost:8000. Set DYNAMODB_LOCAL_ENDPOINT,
AWS_REGION and CATEGORY_TABLE_NAME to override the target. An empty endpoint uses AWS credential
resolution and the regional DynamoDB service. Check the target before applying.

The CLI discovers compiled V001Name-style classes, orders them by version, and rejects duplicate versions.
New templates deliberately fail until implemented. The service starts normally unless --migrate is provided.
History lives in product_schema_migrations with version, class name, compiled checksum, status, attempt ID,
and timestamps. Applied versions are skipped. Applied changes require a new migration.
Keep the Java compiler version consistent because checksums are based on the compiled migration class.
The original applied shell version 001 is recognized by its exact recorded checksum and retained.

Migrations must be safe to retry after a partial failure. FAILED entries can be retried.
A RUNNING entry after an interrupted process requires operator inspection before changing its state.

From infrastructure-service, the equivalent explicit Docker commands are:

```powershell
docker compose build product-migrations
docker compose run --rm --no-deps product-migrations status
docker compose run --rm --no-deps product-migrations up
```

Generated migration names include the current local date and time, for example V002AddCategoryIndex_20261212_104500.java. Version numbers determine execution order.


## Choose your terminal

The migration runner is Java. Use the launcher matching your terminal.

| Terminal | Add a migration | Apply pending | Check history |
| --- | --- | --- | --- |
| PowerShell | `./scripts/add-migration.ps1` | `./scripts/apply-migrations.ps1` | `./scripts/migration-status.ps1` |
| Windows Command Prompt | `scripts\add-migration.cmd` | `scripts\apply-migrations.cmd` | `scripts\migration-status.cmd` |
| Bash, zsh or POSIX shell | `sh scripts/add-migration.sh` | `sh scripts/apply-migrations.sh` | `sh scripts/migration-status.sh` |

All launchers require Java 17 and Maven on PATH. Add-migration prompts for a name, or accepts it as the first argument.
When already inside scripts, use `./add-migration.ps1` in PowerShell.


## Category creator tracking

CreateCategory requires a nonblank employeeId in the JSON request. It is currently supplied by the caller
and is unverified. Replace this input with the authenticated employee identity when authentication is implemented.
The category stores created_by_employee_id. Migration 002 marks historical creators as DynamoDB NULL,
meaning unknown, and preserves any existing creator. It is safe to retry and handles paginated tables.
Creation and update timestamps on existing categories remain intact.
