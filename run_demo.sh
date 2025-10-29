#!/bin/bash

# Railway Reservation System - Console Demo Runner
# This script runs the console demonstration

echo "Running Railway Reservation System - Console Demo..."

# Compile non-GUI classes only (demo doesn't need JavaFX)
echo "Compiling non-GUI sources..."
mkdir -p bin
NON_GUI_SOURCES=$(find src -type f -name "*.java" ! -path "src/gui/*")
javac -cp ".:sqlite-jdbc.jar:mariadb-java-client.jar" -d bin $NON_GUI_SOURCES

# Run demo application (doesn't require JavaFX)
java -cp "bin:sqlite-jdbc.jar:mariadb-java-client.jar" demo.MainDemo

