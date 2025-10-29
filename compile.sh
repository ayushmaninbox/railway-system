#!/bin/bash

# Railway Reservation System - Compilation Script
# This script compiles all Java files in the project

echo "Compiling Railway Reservation System..."

# Create bin directory if it doesn't exist
mkdir -p bin

# Compile all Java files
# Non-GUI (always)
echo "Compiling non-GUI sources..."
NON_GUI_SOURCES=$(find src -type f -name "*.java" ! -path "src/gui/*")
javac -cp ".:sqlite-jdbc.jar:mariadb-java-client.jar" -d bin $NON_GUI_SOURCES 2>&1 | head -50

# GUI (optional, requires JavaFX)
if [ -n "$JAVAFX_HOME" ]; then
    echo "Compiling GUI sources with JavaFX..."
    GUI_SOURCES=$(find src/gui -type f -name "*.java")
    javac -cp ".:sqlite-jdbc.jar:mariadb-java-client.jar:$JAVAFX_HOME/lib/*" \
          --module-path "$JAVAFX_HOME/lib" \
          --add-modules javafx.controls \
          -d bin $GUI_SOURCES 2>&1 | head -50
else
    echo "Skipping GUI compilation (set JAVAFX_HOME to compile GUI)."
fi

if [ $? -eq 0 ]; then
    echo "✓ Compilation successful!"
    echo ""
    echo "To run the GUI application:"
    echo "  java -cp bin:sqlite-jdbc.jar:javafx-sdk/lib/* --module-path javafx-sdk/lib --add-modules javafx.controls gui.RailwayReservationGUI"
    echo ""
    echo "To run the console demo:"
    echo "  java -cp bin:sqlite-jdbc.jar demo.MainDemo"
else
    echo "✗ Compilation failed. Please check for errors above."
    exit 1
fi

