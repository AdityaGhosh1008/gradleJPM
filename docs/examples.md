# Usage Examples

This document provides practical examples of how to use the Java Package Manager (JPM) for various scenarios.

## Getting Started

### 1. Initialize a New Project

```bash
# Navigate to your project directory
cd my-java-project

# Initialize the project
./jpm.py init
```

This creates:
- `build.gradle.kts` - Gradle Kotlin DSL project configuration
- `pkg-meta.json` - Project metadata
- `lockfile.json` - Dependency lock file
- `src/main/java/` - Java source directory
- `local-repo/` - Local package repository
- `.gitignore` - Git ignore rules

### 2. Verify Project Structure

```bash
# List project files
ls -la

# Check project metadata
cat pkg-meta.json

# View build.gradle.kts file
cat build.gradle.kts
```

## Package Management

### 1. Search for Packages

#### Search Maven Central
```bash
# Search for Jackson libraries
./jpm.py search-central jackson

# Search for logging frameworks
./jpm.py search-central log4j

# Search for testing frameworks
./jpm.py search-central junit
```

#### Search Local Packages
```bash
# Search in local repository
./jpm.py search mylib
```

### 2. Install Packages

#### Install from Maven Central
```bash
# Install Jackson Databind
./jpm.py install com.fasterxml.jackson.core:jackson-databind:2.15.2

# Install Apache Commons Lang
./jpm.py install org.apache.commons:commons-lang3:3.12.0

# Install JUnit
./jpm.py install junit:junit:4.13.2
```

#### Install Local Packages
```bash
# Install from local repository
./jpm.py install my-custom-library
```

### 3. List Installed Packages

```bash
# View all installed packages
./jpm.py list

# Check lockfile for exact versions
cat lockfile.json
```

### 4. Update Dependencies

```bash
# Update all dependencies
./jpm.py update

# This will refresh the build.gradle.kts file and lockfile
```

### 5. Uninstall Packages

```bash
# Remove a package
./jpm.py uninstall jackson-databind

# Remove multiple packages
./jpm.py uninstall commons-lang3
./jpm.py uninstall junit
```

## Building and Running

### 1. Compile Java Code

```bash
# Compile with classpath including local dependencies
javac -cp "local-repo/jackson-databind/jackson-databind.jar:local-repo/commons-lang3/commons-lang3.jar" src/main/java/com/example/*.java

# Or use Gradle
./gradlew compileJava
```

### 2. Run Application

```bash
# Run with classpath
java -cp "src/main/java:local-repo/jackson-databind/jackson-databind.jar:local-repo/commons-lang3/commons-lang3.jar" com.example.Main

# Or use Gradle
./gradlew run
```

## Environment Variables Setup

### Add JPM to PATH

#### Linux/macOS
```bash
# Make executable
chmod +x /path/to/jpm.py

# Add to PATH (add to ~/.bashrc or ~/.zshrc)
export PATH="$PATH:/path/to"

# Or create symlink
sudo ln -s /path/to/jpm.py /usr/local/bin/jpm
```

#### Windows
```cmd
# Add to PATH environment variable
set PATH=%PATH%;C:\path	o\jpm.py

# Or create batch file
echo @python C:\path	o\jpm.py %* > C:\path	o\jpm.bat
```

### Verify Installation

```bash
# Check if JPM is accessible
which jpm
# or
jpm --version
```

## Advanced Examples

### 1. Complex Dependency Management

```bash
# Install a package with many transitive dependencies
./jpm.py install org.springframework:spring-core:5.3.23

# Check what was installed
./jpm.py list

# View the updated build.gradle.kts
cat build.gradle.kts
```

### 2. Handling Dependency Conflicts

```bash
# Try to install conflicting versions
./jpm.py install com.fasterxml.jackson.core:jackson-databind:2.15.2
./jpm.py install com.fasterxml.jackson.core:jackson-databind:2.14.0

# JPM will detect and prevent the conflict
```

## Real-World Scenarios

### 1. Building a REST API Server

```bash
# Initialize project
./jpm.py init

# Install web framework
./jpm.py install org.springframework.boot:spring-boot-starter-web:2.7.0

# Install JSON processing
./jpm.py install com.fasterxml.jackson.core:jackson-databind:2.15.2

# Install database driver
./jpm.py install mysql:mysql-connector-java:8.0.33

# Build and run
./jpm.py run build
./jpm.py run run
```

### 2. Building a Command-Line Tool

```bash
# Initialize project
./jpm.py init

# Install CLI framework
./jpm.py install commons-cli:commons-cli:1.5.0

# Install configuration library
./jpm.py install com.typesafe:config:1.4.2

# Install logging
./jpm.py install ch.qos.logback:logback-classic:1.4.0

# Build and run
javac -cp "local-repo/*/*.jar" src/main/java/**/*.java
java -cp "src/main/java:local-repo/*/*.jar" com.example.CliTool --help
```

## Troubleshooting

### Common Issues

#### 1. Network Connectivity
```bash
# Check Maven Central connectivity
curl -I https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.15.2/jackson-databind-2.15.2.jar

# If connection fails, check firewall/proxy settings
```

#### 2. Dependency Conflicts
```bash
# Check for conflicts
./jpm.py list

# Resolve by updating versions
./jpm.py uninstall conflicting-package
./jpm.py install correct-package:version
```

#### 3. Compilation Errors
```bash
# Check classpath
ls -la local-repo/

# Verify JAR integrity
java -jar local-repo/jackson-databind/jackson-databind.jar --help 2>/dev/null || echo "JAR may be corrupted"

# Reinstall if necessary
./jpm.py uninstall jackson-databind
./jpm.py install com.fasterxml.jackson.core:jackson-databind:2.15.2
```

## Best Practices

### 1. Version Management
- Always specify exact versions to avoid unexpected updates
- Use semantic versioning (major.minor.patch)
- Regularly update to latest stable versions

### 2. Project Organization
- Keep source code in `src/main/java/`
- Use standard Gradle directory structure
- Separate concerns (main, test, resources)

### 3. Dependency Management
- Minimize transitive dependencies
- Regularly audit for security vulnerabilities
- Use dependency analysis tools

### 4. Documentation
- Keep README.md updated
- Document custom scripts in pkg-meta.json
- Include setup and usage instructions

## Integration Examples

### 1. Gradle Integration
```kotlin
// In build.gradle.kts
plugins {
    java
    application
}

application {
    mainClass.set("com.example.Main")
}
```

### 2. IDE Integration
```bash
# Generate classpath file for IDEs
find local-repo -name "*.jar" | tr n : > .classpath
```

## Migration from Other Tools

### From Maven
```bash
# Convert Maven project to JPM
./jpm.py init
# Manually install dependencies from pom.xml
./jpm.py install com.fasterxml.jackson.core:jackson-databind:2.15.2
```

### To Gradle (Kotlin DSL)
```bash
# Convert existing JPM project to Gradle Kotlin DSL
./jpm.py init
# Dependencies are automatically managed in build.gradle.kts
```

### From Gradle
```bash
# Convert Gradle project to JPM
./jpm.py init
# Install dependencies from build.gradle
./jpm.py install org.apache.commons:commons-lang3:3.12.0
```

## Conclusion

These examples demonstrate the versatility and power of JPM for Java dependency management. The system provides a simple yet powerful interface for managing complex dependency relationships while maintaining compatibility with standard Java tooling.
