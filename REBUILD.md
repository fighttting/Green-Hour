# ⚠️ Important: Clean Rebuild Required

After replacing these files, you MUST do a clean build.
The old compiled `.class` files will otherwise still be used.

## In VS Code (Terminal tab):

```bash
cd /path/to/greenhour-m3-fix2
./mvnw clean package -DskipTests
```

Or if you don't have the Maven wrapper yet, use:
```bash
mvn clean package -DskipTests
```

Then restart the app from VS Code as normal.

## Why this matters

Java compiles `.java` → `.class` files stored in `target/classes/`.
VS Code's Spring Boot runner uses those compiled classes.
If you just copy new `.java` files without cleaning, the old
compiled version is still executed — the fix has no effect.

`mvn clean` deletes `target/` entirely, forcing a fresh compile.
