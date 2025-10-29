#!/bin/bash

# Railway Reservation System - MariaDB Setup Script
# This script sets up environment variables for MariaDB connection

echo "Setting up MariaDB connection for Railway Reservation System..."
echo ""

# Default values (customize as needed)
DEFAULT_DB_URL="jdbc:mariadb://localhost:3306/railway_reservation"
DEFAULT_DB_USER="root"
DEFAULT_DB_PASS=""

# Check if .env file exists, if not create it
ENV_FILE=".env"

if [ -f "$ENV_FILE" ]; then
    echo "Loading existing .env file..."
    source "$ENV_FILE"
else
    echo "Creating new .env file..."
    
    # Prompt for database credentials
    read -p "MariaDB URL (default: $DEFAULT_DB_URL): " DB_URL
    DB_URL=${DB_URL:-$DEFAULT_DB_URL}
    
    read -p "MariaDB Username (default: root): " DB_USER
    DB_USER=${DB_USER:-$DEFAULT_DB_USER}
    
    read -sp "MariaDB Password: " DB_PASS
    echo ""
    
    # Save to .env file
    cat > "$ENV_FILE" <<EOF
# Railway Reservation System - MariaDB Connection
export DB_URL="$DB_URL"
export DB_USER="$DB_USER"
export DB_PASS="$DB_PASS"
EOF
    
    echo ""
    echo ".env file created successfully!"
fi

# Export variables for current session
export DB_URL="$DB_URL"
export DB_USER="$DB_USER"
export DB_PASS="$DB_PASS"

echo ""
echo "✓ MariaDB connection configured!"
echo ""
echo "Environment variables set for this session:"
echo "  DB_URL=$DB_URL"
echo "  DB_USER=$DB_USER"
echo "  DB_PASS=*** (hidden)"
echo ""
echo "To use these settings in future sessions, run:"
echo "  source .env"
echo ""
echo "Or add to your ~/.bashrc or ~/.zshrc:"
echo "  source $(pwd)/.env"
echo ""
echo "Now you can run the GUI:"
echo "  ./run_gui.sh"
echo ""

