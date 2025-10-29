#!/usr/bin/env bash

set -euo pipefail

echo "Installing Java, JavaFX, and setting up JDBC drivers (Arch Linux)..."

sudo pacman -S --needed jdk-openjdk java-openjfx wget

cd "$(dirname "$0")"/..

# Download JDBC drivers
if [ ! -f sqlite-jdbc.jar ]; then
  wget https://github.com/xerial/sqlite-jdbc/releases/download/3.45.2.0/sqlite-jdbc-3.45.2.0.jar -O sqlite-jdbc.jar
fi

if [ ! -f mariadb-java-client.jar ]; then
  wget https://repo1.maven.org/maven2/org/mariadb/jdbc/mariadb-java-client/3.4.1/mariadb-java-client-3.4.1.jar -O mariadb-java-client.jar
fi

echo "Done. Optionally set JAVAFX_HOME if needed:"
echo "  export JAVAFX_HOME=/usr/lib/jvm/default-runtime/lib"


