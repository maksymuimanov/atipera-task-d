#!/bin/bash

# Sprawdzenie czy Java jest zainstalowana
if ! command -v java &> /dev/null
then
    echo "Java could not be found. Please install Java 26."
    exit 1
fi

# Nadanie uprawnień wykonywania dla gradlew (jeśli na systemie Unix)
chmod +x gradlew 2>/dev/null || true

echo "Building the application..."
./gradlew clean build -x test

# Znalezienie pliku JAR (pomijając pliki -plain.jar)
JAR_FILE=$(ls build/libs/*.jar 2>/dev/null | grep -v "plain" | head -n 1)

if [ -z "$JAR_FILE" ]; then
    echo "Error: JAR file not found in build/libs/"
    exit 1
fi

echo "Running the application: $JAR_FILE"
# Wymagane --enable-preview dla Java 26 features (Structured Concurrency)
java --enable-preview -jar "$JAR_FILE"
