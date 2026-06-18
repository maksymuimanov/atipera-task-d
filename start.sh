#!/bin/bash

if ! command -v java &> /dev/null
then
    echo "Java could not be found. Please install Java 26."
    exit 1
fi

chmod +x gradlew 2>/dev/null || true

echo "Building the application..."
./gradlew clean build -x test

JAR_FILE=$(ls build/libs/*.jar 2>/dev/null | grep -v "plain" | head -n 1)

if [ -z "$JAR_FILE" ]; then
    echo "Error: JAR file not found in build/libs/"
    exit 1
fi

echo "Running the application: $JAR_FILE"
java --enable-preview -jar "$JAR_FILE"
