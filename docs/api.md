# API Reference

This document provides a comprehensive reference for the Java Package Manager (JPM) command-line interface and programmatic APIs using Gradle with Kotlin DSL.

## Command Line Interface

### jpm init

Initialize a new Java project with JPM configuration.

**Usage:**
```bash
./jpm.py init
```

**Description:**
Creates the basic project structure including:
- `build.gradle.kts` - Gradle Kotlin DSL project configuration
- `pkg-meta.json` - Project metadata
- `lockfile.json` - Dependency lock file
- `src/main/java/` - Java source directory
- `local-repo/` - Local package repository
- `.gitignore` - Git ignore rules

**Options:**
- None

**Examples:**
```bash
./jpm.py init
```

### jpm install

Install packages from Maven Central or local repository.

**Usage:**
```bash
./jpm.py install <package-spec>
```

**Arguments:**
- `package-spec`: Package specification in format `groupId:artifactId:version` for Maven Central or `package-name` for local packages

**Description:**
- Downloads packages from Maven Central
- Resolves transitive dependencies
- Updates build.gradle.kts and lockfile.json
- Caches JARs in local-repo

**Options:**
- None

**Examples:**
```bash
# Install from Maven Central
./jpm.py install com.fasterxml.jackson.core:jackson-databind:2.15.2
./jpm.py install org.apache.commons:commons-lang3:3.12.0

# Install from local repository
./jpm.py install my-custom-library
```

### jpm uninstall

Remove installed packages.

**Usage:**
```bash
./jpm.py uninstall <package-name>
```

**Arguments:**
- `package-name`: Name of the package to remove

**Description:**
- Removes package from dependency graph
- Updates build.gradle.kts and lockfile.json
- Does not delete JAR files from local-repo

**Options:**
- None

**Examples:**
```bash
./jpm.py uninstall jackson-databind
./jpm.py uninstall commons-lang3
```

### jpm update

Update all dependencies and refresh configuration files.

**Usage:**
```bash
./jpm.py update
```

**Description:**
- Refreshes build.gradle.kts with current dependencies
- Updates lockfile.json
- Validates dependency consistency

**Options:**
- None

**Examples:**
```bash
./jpm.py update
```

### jpm list

List all installed packages.

**Usage:**
```bash
./jpm.py list
```

**Description:**
- Displays all packages in the dependency graph
- Shows versions and group IDs
- Reads from lockfile.json

**Options:**
- None

**Examples:**
```bash
./jpm.py list
```

### jpm search

Search for packages in the local repository.

**Usage:**
```bash
./jpm.py search <query>
```

**Arguments:**
- `query`: Search term to match against package names and descriptions

**Description:**
- Searches local package repository
- Matches against package names and descriptions
- Displays package information

**Options:**
- None

**Examples:**
```bash
./jpm.py search jackson
./jpm.py search commons
```

### jpm search-central

Search for packages in Maven Central.

**Usage:**
```bash
./jpm.py search-central <query>
```

**Arguments:**
- `query`: Search term to query Maven Central API

**Description:**
- Queries Maven Central search API
- Returns packages matching the query
- Shows group ID, artifact ID, version, and description

**Options:**
- None

**Examples:**
```bash
./jpm.py search-central jackson
./jpm.py search-central spring
./jpm.py search-central junit
```

### jpm run

Execute custom scripts defined in pkg-meta.json.

**Usage:**
```bash
./jpm.py run <script-name>
```

**Arguments:**
- `script-name`: Name of the script to execute

**Description:**
- Executes scripts defined in pkg-meta.json
- Supports build, run, test, and custom scripts
- Uses system shell to execute commands

**Options:**
- None

**Examples:**
```bash
./jpm.py run build
./jpm.py run test
./jpm.py run clean
```

## Programmatic API

### Python API

#### DependencyGraph Class

Manages dependency relationships and conflict detection.

**Methods:**

- `add_package(name, version, group_id="com.example")`
  - Add a package to the dependency graph
  - Detects version conflicts
  - Raises ValueError on conflicts

- `remove_package(name)`
  - Remove a package from the dependency graph

- `resolveTransitiveDependencies(meta)`
  - Recursively resolve transitive dependencies
  - Updates internal state with resolved packages

- `saveLockfile(path)`
  - Persist dependency state to lockfile.json

- `loadLockfile(path)`
  - Load dependency state from lockfile.json

**Example:**
```python
from jpm import DependencyGraph

graph = DependencyGraph()
graph.add_package("jackson-databind", "2.15.2", "com.fasterxml.jackson.core")
graph.saveLockfile("lockfile.json")
```

#### PackageMetadata Class

Represents package information and metadata.

**Attributes:**
- `name`: Package name
- `version`: Package version
- `description`: Package description
- `dependencies`: Dictionary of dependencies
- `scripts`: Dictionary of custom scripts

**Methods:**
- `getName()`: Get package name
- `getVersion()`: Get package version
- `getDependencies()`: Get dependency dictionary
- `getScripts()`: Get scripts dictionary

**Example:**
```python
meta = PackageMetadata()
meta.setName("my-package")
meta.setVersion("1.0.0")
meta.setDependencies({"dep1": "1.0.0"})
```

### Java API

#### Main Class

Java command-line interface entry point.

**Methods:**
- `main(String[] args)`: Process command-line arguments
- Command routing to appropriate handlers

**Usage:**
```bash
java -cp ".:commons-cli-1.5.0.jar:jackson-databind-2.15.2.jar" com.supernova.orchestrator.Main -install com.fasterxml.jackson.core:jackson-databind:2.15.2
```

#### Command Classes

Individual command implementations:

- `InitCommand.execute()`: Initialize new project
- `InstallCommand.execute(packageName)`: Install package
- `UninstallCommand.execute(packageName)`: Uninstall package
- `UpdateCommand.execute()`: Update dependencies
- `ListCommand.execute()`: List installed packages
- `SearchCommand.execute(query)`: Search packages
- `RunCommand.execute(script)`: Execute custom scripts

#### BuildGradleManager Class

Manages Gradle Kotlin DSL build file manipulation.

**Methods:**
- `addDependency(groupId, artifactId, version)`: Add dependency to build.gradle.kts
- `removeDependency(artifactId)`: Remove dependency from build.gradle.kts
- `save()`: Write changes to build.gradle.kts

**Example:**
```java
BuildGradleManager gradleManager = new BuildGradleManager();
gradleManager.addDependency("com.fasterxml.jackson.core", "jackson-databind", "2.15.2");
gradleManager.save();
```

## Configuration Files

### pkg-meta.json

Project metadata and configuration.

**Schema:**
```json
{
  "name": "string",
  "version": "string",
  "description": "string",
  "dependencies": {
    "package-name": "version"
  },
  "scripts": {
    "script-name": "command"
  }
}
```

**Examples:**
```json
{
  "name": "my-project",
  "version": "1.0.0",
  "description": "A sample Java project",
  "dependencies": {
    "jackson-databind": "2.15.2"
  },
  "scripts": {
    "build": "javac src/main/java/**/*.java",
    "run": "java -cp src/main/java com.example.Main",
    "test": "java -cp src/test/java org.junit.runner.JUnitCore com.example.TestSuite"
  }
}
```

### build.gradle.kts

Gradle Kotlin DSL project configuration (auto-generated).

**Structure:**
```kotlin
plugins {
    java
    application
}

group = "com.example"
version = "1.0.0"

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.fasterxml.jackson.core:jackson-databind:2.15.2")
}

application {
    mainClass.set("com.example.Main")
}
```

### lockfile.json

Dependency version lock file.

**Schema:**
```json
{
  "dependencies": {
    "package-name": {
      "version": "1.0.0",
      "group_id": "com.example"
    }
  }
}
```

## Error Codes

### Command Line Exit Codes
- `0`: Success
- `1`: General error
- `2`: Dependency conflict
- `3`: Network error
- `4`: Parse error
- `5`: Validation error

### Exception Types

#### Python Exceptions
- `ValueError`: Invalid input or dependency conflict
- `FileNotFoundError`: Missing files or directories
- `ConnectionError`: Network connectivity issues
- `ParseError`: XML/JSON parsing failures

#### Java Exceptions
- `DependencyConflictException`: Version conflicts
- `IOException`: File I/O errors
- `ParseException`: Command-line parsing errors

## Environment Variables

### JPM Configuration
- `JPM_REPO_URL`: Custom Maven repository URL (default: Maven Central)
- `JPM_CACHE_DIR`: Local cache directory (default: local-repo)
- `JPM_TIMEOUT`: Network timeout in seconds (default: 30)
- `JPM_PARALLEL`: Enable parallel downloads (default: false)

### Java Configuration
- `JAVA_HOME`: Java installation directory
- `GRADLE_HOME`: Gradle installation directory (optional)

## Network API

### Maven Central Search API
- **Endpoint**: `https://search.maven.org/solrsearch/select`
- **Method**: GET
- **Parameters**:
  - `q`: Search query
  - `rows`: Number of results (default: 20)
  - `wt`: Response format (json)

**Example Request:**
```bash
curl "https://search.maven.org/solrsearch/select?q=jackson&rows=5&wt=json"
```

**Example Response:**
```json
{
  "response": {
    "docs": [
      {
        "g": "com.fasterxml.jackson.core",
        "a": "jackson-databind",
        "v": "2.15.2",
        "d": "General data-binding functionality for Jackson"
      }
    ]
  }
}
```

### Maven Central Download API
- **Base URL**: `https://repo1.maven.org/maven2/`
- **Path Format**: `{groupId}/{artifactId}/{version}/{artifactId}-{version}.jar`
- **Method**: GET

**Example:**
```bash
curl "https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.15.2/jackson-databind-2.15.2.jar"
```

## Testing API

### Unit Testing
```bash
# Run Python unit tests
python3 -m pytest tests/

# Run Java unit tests
./gradlew test
```

### Integration Testing
```bash
# Test package installation
./jpm.py install com.fasterxml.jackson.core:jackson-databind:2.15.2
./jpm.py list

# Test compilation
./gradlew compileJava

# Test execution
./gradlew run
```

## Performance Metrics

### Benchmarking
```bash
# Measure installation time
time ./jpm.py install com.fasterxml.jackson.core:jackson-databind:2.15.2

# Measure search time
time ./jpm.py search-central jackson

# Measure update time
time ./jpm.py update
```

### Memory Usage
- **Base memory**: ~10MB for JPM process
- **Per dependency**: ~1MB additional for resolution
- **Cache size**: Depends on number of JARs (typically 50-500MB)

## Security API

### JAR Verification
```bash
# Verify JAR signatures
jarsigner -verify local-repo/jackson-databind/jackson-databind.jar

# Check file hashes
sha256sum local-repo/jackson-databind/jackson-databind.jar
```

### Network Security
- All downloads use HTTPS
- Certificate validation enabled
- No arbitrary code execution
- Sandboxed local repository

## Extension API

### Custom Commands
```python
def custom_command(args):
    # Implement custom functionality
    pass

# Register in main()
elif args.command == "custom":
    custom_command(args.arg)
```

### Custom Repositories
```python
def search_custom_repo(query):
    # Query custom repository
    return results

def install_from_custom_repo(package_name):
    # Install from custom repository
    pass
```

### Plugin Interface
```python
class JpmPlugin:
    def get_commands(self):
        return ["custom-command"]

    def execute(self, command, args):
        # Execute plugin command
        pass
```

## Migration API

### From Maven
```bash
# Parse pom.xml and convert to JPM
python3 scripts/migrate_from_maven.py pom.xml
```

### From Gradle (Groovy)
```bash
# Parse build.gradle and convert to JPM
python3 scripts/migrate_from_gradle.py build.gradle
```

### To Gradle (Kotlin DSL)
```bash
# Convert existing JPM project to Gradle Kotlin DSL
python3 scripts/migrate_to_gradle_kts.py
```

## Debugging API

### Verbose Output
```bash
# Enable debug logging
export JPM_DEBUG=1
./jpm.py install com.fasterxml.jackson.core:jackson-databind:2.15.2
```

### Dependency Tree
```bash
# Show dependency resolution tree
./jpm.py install --tree com.fasterxml.jackson.core:jackson-databind:2.15.2
```

### Validation
```bash
# Validate project configuration
./jpm.py validate

# Check for security vulnerabilities
./jpm.py audit
```

## Versioning

### Semantic Versioning
JPM follows semantic versioning (major.minor.patch):
- **Major**: Breaking changes
- **Minor**: New features, backward compatible
- **Patch**: Bug fixes, no new features

### Version Query
```bash
./jpm.py --version
```

## Support and Issues

### Getting Help
```bash
# Show help
./jpm.py --help

# Show command help
./jpm.py install --help
```

### Reporting Issues
1. Check existing issues
2. Provide minimal reproduction case
3. Include system information
4. Attach relevant log files

### Contributing
1. Fork the repository
2. Create feature branch
3. Add tests
4. Submit pull request

## License

JPM is released under the MIT License. See LICENSE file for details.

## Changelog

See [CHANGELOG.md](./CHANGELOG.md) for version history and changes.
