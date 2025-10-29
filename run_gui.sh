#!/bin/bash

# Railway Reservation System - GUI Application Runner
# This script runs the JavaFX GUI application

# Load MariaDB environment variables if .env file exists
if [ -f ".env" ]; then
    echo "Loading MariaDB configuration from .env file..."
    source .env
fi

echo "Starting Railway Reservation GUI..."
if [ -n "$DB_URL" ]; then
    echo "Using database: $DB_URL"
else
    echo "Using database: sqlite (default)"
fi

# Auto-detect JavaFX if JAVAFX_HOME is not set
if [ -z "$JAVAFX_HOME" ]; then
    # Check common locations for JavaFX SDK
    POSSIBLE_PATHS=(
        "./javafx-sdk-*/lib"
        "./javafx-sdk/lib"
        "/usr/lib/jvm/default-runtime/lib"
        "$HOME/javafx-sdk/lib"
        "/opt/javafx-sdk/lib"
    )
    
    for path in "${POSSIBLE_PATHS[@]}"; do
        # Expand glob patterns
        expanded_path=$(eval echo "$path" 2>/dev/null)
        if [ -d "$expanded_path" ] && [ -f "$expanded_path/javafx.controls.jar" ] 2>/dev/null; then
            # Remove /lib suffix to get SDK home
            JAVAFX_HOME="${expanded_path%/lib}"
            echo "Auto-detected JavaFX at: $JAVAFX_HOME"
            export JAVAFX_HOME
            break
        fi
    done
fi

# Ensure bin exists and compile sources
mkdir -p bin

echo "Compiling core (non-GUI) sources..."
NON_GUI_SOURCES=$(find src -type f -name "*.java" ! -path "src/gui/*")
if [ -n "$NON_GUI_SOURCES" ]; then
    # Include SLF4J if it exists for compilation
    SLF4J_CP=""
    if [ -f "slf4j-api.jar" ]; then
        SLF4J_CP=":slf4j-api.jar"
    fi
    javac -cp ".:sqlite-jdbc.jar:mariadb-java-client.jar${SLF4J_CP}" -d bin $NON_GUI_SOURCES || {
        echo "Compilation failed for core sources."; exit 1; }
fi

# Always compile GUI sources when JavaFX is available (ensures latest changes)
if [ -n "$JAVAFX_HOME" ]; then
    echo "Compiling GUI sources..."
    GUI_SOURCES=$(find src/gui -type f -name "*.java")
    if [ -n "$GUI_SOURCES" ]; then
        # Include SLF4J if it exists for compilation
        SLF4J_CP=""
        if [ -f "slf4j-api.jar" ]; then
            SLF4J_CP=":slf4j-api.jar"
        fi
        javac -cp "bin:.:sqlite-jdbc.jar:mariadb-java-client.jar${SLF4J_CP}:$JAVAFX_HOME/lib/*" \
             --module-path "$JAVAFX_HOME/lib" \
             --add-modules javafx.controls \
             -d bin $GUI_SOURCES || { echo "GUI compilation failed."; exit 1; }
        # Copy resources (CSS) to classpath so JavaFX can load them
        mkdir -p bin/gui
        cp -f src/gui/*.css bin/gui/ 2>/dev/null || true
    fi
else
    echo ""
    echo "Error: JavaFX not found. Please install JavaFX SDK:"
    echo ""
    echo "Option 1: Download JavaFX SDK manually (recommended):"
    echo "  wget https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_linux-x64_bin-sdk.zip"
    echo "  unzip openjfx-21.0.2_linux-x64_bin-sdk.zip"
    echo "  export JAVAFX_HOME=\$(pwd)/javafx-sdk-21.0.2"
    echo ""
    echo "Option 2: Try installing from AUR (if available):"
    echo "  yay -S java-openjfx"
    echo "  # Then set: export JAVAFX_HOME=/usr/lib/jvm/default-runtime/lib"
    echo ""
    exit 1
fi

# Run GUI application
# Adjust the classpath and module path based on your JavaFX setup
if [ -n "$JAVAFX_HOME" ]; then
    # Include SLF4J if it exists (required by SQLite JDBC)
    SLF4J_CP=""
    if [ -f "slf4j-api.jar" ]; then
        SLF4J_CP=":slf4j-api.jar"
    fi
    java -cp "bin:sqlite-jdbc.jar:mariadb-java-client.jar${SLF4J_CP}:$JAVAFX_HOME/lib/*" \
         --module-path "$JAVAFX_HOME/lib" \
         --add-modules javafx.controls \
         gui.RailwayReservationGUI
else
    echo ""
    echo "Error: JavaFX not found. Please install JavaFX SDK:"
    echo ""
    echo "Option 1: Download JavaFX SDK manually (recommended):"
    echo "  wget https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_linux-x64_bin-sdk.zip"
    echo "  unzip openjfx-21.0.2_linux-x64_bin-sdk.zip"
    echo "  export JAVAFX_HOME=\$(pwd)/javafx-sdk-21.0.2"
    echo ""
    echo "Option 2: Try installing from AUR (if available):"
    echo "  yay -S java-openjfx"
    echo "  # Then set: export JAVAFX_HOME=/usr/lib/jvm/default-runtime/lib"
    echo ""
    exit 1
fi

