package com.luxeretail.shared.infrastructure.migration;

import java.net.URI;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.*;
import java.util.*;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AssignableTypeFilter;
import software.amazon.awssdk.auth.credentials.*;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

public final class MigrationCommand {
    private static final String HISTORY = "product_schema_migrations";
    private static final String PACKAGE = "com.luxeretail.shared.infrastructure.migration";
    private static final String LEGACY_CHECKSUM = "9ed3f21de33e8f85b817e5ce8040c15b4647c1e3c98399f97b0b5e1b7d88b7ba";

    private MigrationCommand() {}

    public static void run(String[] args) throws Exception {
        if (args.length < 2 || !Set.of("up", "status", "new").contains(args[1])) {
            throw new IllegalArgumentException("Usage: --migrate up|status|new [Name]");
        }
        var migrations = discover();
        if (args[1].equals("new")) {
            if (args.length != 3 || !args[2].matches("[A-Z][A-Za-z0-9]*")) {
                throw new IllegalArgumentException("Use --migrate new AddCategoryIndex");
            }
            Path directory = Path.of("src/main/java/com/luxeretail/shared/infrastructure/migration");
            if (!Files.isDirectory(directory)) {
                throw new IllegalStateException("Run new from the product-service repository");
            }
            int highest = migrations.isEmpty() ? 0 : Integer.parseInt(migrations.lastKey());
            try (var sources = Files.list(directory)) {
                highest = Math.max(highest, sources.map(path -> path.getFileName().toString())
                        .filter(name -> name.matches("V[0-9]{3}[A-Z][A-Za-z0-9_]*\\.java"))
                        .mapToInt(name -> Integer.parseInt(name.substring(1, 4))).max().orElse(0));
            }
            int next = highest + 1;
            if (next > 999) {
                throw new IllegalStateException("Migration version limit reached");
            }
            String timestamp = java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
                    .format(java.time.LocalDateTime.now());
            String name = "V%03d%s_%s".formatted(next, args[2], timestamp);
            Path path = Path.of("src/main/java/com/luxeretail/shared/infrastructure/migration", name + ".java");
            String template = "package " + PACKAGE + ";\n\n"
                    + "import software.amazon.awssdk.services.dynamodb.DynamoDbClient;\n\n"
                    + "public final class " + name + " implements DynamoMigration {\n"
                    + "    @Override\n    public void apply(DynamoDbClient client, String categoryTable) {\n"
                    + "        throw new UnsupportedOperationException(\"Implement this migration\");\n    }\n}\n";
            Files.writeString(path, template, StandardOpenOption.CREATE_NEW);
            System.out.println("Created " + path.toAbsolutePath().normalize());
            return;
        }
        if (args.length != 2) {
            throw new IllegalArgumentException("up and status take no extra arguments");
        }
        var builder = DynamoDbClient.builder().region(Region.of(env("AWS_REGION", "us-east-1")))
                .overrideConfiguration(config -> config.apiCallTimeout(Duration.ofSeconds(15)));
        String endpoint = env("DYNAMODB_LOCAL_ENDPOINT", "http://localhost:8000");
        if (!endpoint.isBlank()) {
            builder.endpointOverride(URI.create(endpoint))
                    .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("local", "local")));
        }
        try (var client = builder.build()) {
            boolean historyExists;
            try {
                client.describeTable(request -> request.tableName(HISTORY));
                historyExists = true;
            } catch (software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException missing) {
                historyExists = false;
            }
            if (args[1].equals("up")) {
                V001CreateCategories.ensureTable(client, HISTORY, "migration_id");
                historyExists = true;
            }
            for (var entry : migrations.entrySet()) {
                String version = entry.getKey();
                Class<?> type = entry.getValue();
                String checksum;
                try (var bytes = type.getResourceAsStream(type.getSimpleName() + ".class")) {
                    checksum = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes.readAllBytes()));
                }
                var key = Map.of("migration_id", text(version));
                var previous = historyExists ? client.getItem(request -> request.tableName(HISTORY)
                        .key(key).consistentRead(true)).item() : Map.<String, AttributeValue>of();
                String state = previous.getOrDefault("migration_state", text("PENDING")).s();
                boolean legacy = version.equals("001") && state.equals("APPLIED")
                        && text("001-create-categories.sh").equals(previous.get("migration_file"))
                        && text(LEGACY_CHECKSUM).equals(previous.get("checksum"));
                if (!previous.isEmpty() && !legacy && !state.equals("FAILED")
                        && !text(checksum).equals(previous.get("checksum"))) {
                    state = "CHANGED";
                }
                System.out.println(state + " " + type.getSimpleName());
                if (args[1].equals("status") || state.equals("APPLIED")) {
                    continue;
                }
                if (!Set.of("PENDING", "FAILED").contains(state)) {
                    throw new IllegalStateException("Resolve migration " + version + " state " + state);
                }
                String attempt = UUID.randomUUID().toString();
                var claim = new HashMap<>(key);
                claim.put("migration_file", text(type.getSimpleName() + ".java"));
                claim.put("checksum", text(checksum));
                claim.put("migration_state", text("RUNNING"));
                claim.put("attempt_id", text(attempt));
                claim.put("started_at", text(Instant.now().toString()));
                client.putItem(request -> request.tableName(HISTORY).item(claim)
                        .conditionExpression("attribute_not_exists(migration_id) OR migration_state = :failed")
                        .expressionAttributeValues(Map.of(":failed", text("FAILED"))));
                try {
                    ((DynamoMigration) type.getDeclaredConstructor().newInstance()).apply(client, env("CATEGORY_TABLE_NAME", "categories"));
                } catch (Exception failure) {
                    finish(client, key, attempt, "FAILED");
                    throw failure;
                }
                finish(client, key, attempt, "APPLIED");
                System.out.println("APPLIED " + type.getSimpleName());
            }
        }
    }

    private static SortedMap<String, Class<?>> discover() throws ClassNotFoundException {
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AssignableTypeFilter(DynamoMigration.class));
        var migrations = new TreeMap<String, Class<?>>();
        for (var candidate : scanner.findCandidateComponents(PACKAGE)) {
            Class<?> type = Class.forName(candidate.getBeanClassName());
            String name = type.getSimpleName();
            if (!name.matches("V[0-9]{3}[A-Z][A-Za-z0-9_]*")) {
                throw new IllegalStateException("Invalid migration class name: " + name);
            }
            if (migrations.putIfAbsent(name.substring(1, 4), type) != null) {
                throw new IllegalStateException("Duplicate migration version: " + name);
            }
        }
        return migrations;
    }

    private static void finish(DynamoDbClient client, Map<String, AttributeValue> key, String attempt, String state) {
        client.updateItem(request -> request.tableName(HISTORY).key(key)
                .conditionExpression("attempt_id = :attempt AND migration_state = :running")
                .updateExpression("SET migration_state = :state, finished_at = :finished")
                .expressionAttributeValues(Map.of(":attempt", text(attempt), ":running", text("RUNNING"),
                        ":state", text(state), ":finished", text(Instant.now().toString()))));
    }

    private static String env(String name, String fallback) {
        return System.getenv().getOrDefault(name, fallback);
    }

    private static AttributeValue text(String value) {
        return AttributeValue.fromS(value);
    }
}
