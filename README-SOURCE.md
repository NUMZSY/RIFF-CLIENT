# Riff Client Source

Riff is a Minecraft 1.21.11 Fabric client project targeting Java 21.

## Build

```bash
JAVA_HOME=/path/to/jdk-21 ./gradlew clean build --no-daemon
```

The remapped client JAR is written to `build/libs/riff-client-deobf-built.jar`.

## Included

- Riff Java source and resources
- Fabric Loom Gradle project files
- Native support project
- Current dark Riff ClickGUI cleanup
- Network mixin compatibility fix for Minecraft 1.21.11

Build outputs and local IDE files are intentionally excluded from source control.
