# Java Package Manager (JPM)

A comprehensive Java package manager that integrates with Maven Central, handles transitive dependencies, and provides dependency clash detection using Gradle with Kotlin DSL.

## 🚀 Features

- **Maven Central Integration**: Search and install packages directly from Maven Central
- **Transitive Dependency Resolution**: Automatically resolves and downloads transitive dependencies
- **Dependency Clash Detection**: Prevents version conflicts during installation
- **Gradle Build Management**: Automatically updates `build.gradle.kts` with installed dependencies
- **Lockfile Management**: Maintains dependency versions in `lockfile.json`
- **Local Package Support**: Manage local packages alongside Maven Central packages

## 📦 Installation

### Prerequisites
- Python 3.6+
- Java 8+
- Internet connection for Maven Central access

### Setup
1. Clone or download the JPM source code
2. Make the script executable: `chmod +x jpm.py`
3. Add to PATH or navigate to your project directory
4. Run: `./jpm.py init`

## 🛠️ Usage

### Initialize a new project
```bash
./jpm.py init
```

### Search for packages
```bash
# Search local packages
./jpm.py search <query>

# Search Maven Central
./jpm.py search-central <query>
```

### Install packages
```bash
# Install from Maven Central (recommended format)
./jpm.py install com.fasterxml.jackson.core:jackson-databind:2.15.2

# Install from local repository
./jpm.py install <local-package-name>
```

### List installed packages
```bash
./jpm.py list
```

### Update dependencies
```bash
./jpm.py update
```

### Uninstall packages
```bash
./jpm.py uninstall <package-name>
```

### Run scripts
```bash
./jpm.py run <script-name>
```

## 📁 Project Structure

```
javaBuildSystem/
├── src/main/java/          # Java implementation
├── docs/                   # Comprehensive documentation
│   ├── architecture.md     # System architecture guide
│   ├── implementation.md   # Technical implementation details
│   ├── examples.md         # Usage examples and scenarios
│   └── api.md              # Complete API reference
├── sample-project/         # Sample project with dependencies
├── jpm.py                  # Main Python script
├── build.gradle.kts        # Gradle Kotlin DSL build configuration
└── README.md               # This file
```

## 📚 Documentation

For detailed information about the project architecture, implementation details, and usage examples, see the [docs](./docs/) folder:

- **[Architecture Guide](./docs/architecture.md)**: System architecture and design patterns
- **[Implementation Details](./docs/implementation.md)**: Technical implementation and code structure
- **[Usage Examples](./docs/examples.md)**: Practical examples and real-world scenarios
- **[API Reference](./docs/api.md)**: Complete command-line and programmatic API reference

## 🔧 Configuration

### Project Metadata (pkg-meta.json)
```json
{
  "name": "my-project",
  "version": "1.0.0",
  "description": "A sample Java project",
  "dependencies": {},
  "scripts": {
    "build": "javac src/main/java/com/example/*.java",
    "run": "java -cp src/main/java com.example.Main"
  }
}
```

### Dependency Format
- **Maven Central**: `groupId:artifactId:version`
- **Local packages**: `package-name` (from local-repo)

## 🚀 Quick Start

1. **Initialize a project**:
   ```bash
   cd /path/to/your/project
   python3 /path/to/javaBuildSystem/jpm.py init
   ```

2. **Install dependencies**:
   ```bash
   ./jpm.py install com.fasterxml.jackson.core:jackson-databind:2.15.2
   ./jpm.py install org.apache.commons:commons-lang3:3.12.0
   ```

3. **Build and run**:
   ```bash
   javac -cp "local-repo/*/*.jar" src/main/java/**/*.java
   java -cp "src/main/java:local-repo/*/*.jar" com.example.Main
   ```

## 🏗️ Build System

This project uses Gradle with Kotlin DSL for Java builds:

```bash
# Compile Java code
./gradlew build

# Run tests
./gradlew test

# Create JAR
./gradlew jar

# Run application
./gradlew run

# Or use gradle directly if installed
gradle build
gradle test
gradle jar
gradle run
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

If you encounter any issues or have questions:

1. Check the [documentation](./docs/)
2. Search existing issues
3. Create a new issue with detailed information

## 🔄 Changelog

### v1.1.0
- Migrated from Maven to Gradle with Kotlin DSL
- Updated build system to use `build.gradle.kts`
- Enhanced dependency management with Gradle integration
- Improved build file generation and management

### v1.0.0
- Initial release
- Maven Central integration
- Transitive dependency resolution
- Dependency clash detection
- POM and lockfile management
- Comprehensive documentation

---

**Happy coding!** 🎉
