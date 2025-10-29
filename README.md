# Railway Reservation System

A comprehensive Java application demonstrating multithreading, synchronization, exception handling, file I/O, serialization, Collections, JavaFX GUI, and JDBC database connectivity.

## 🚀 Quick Start

### Prerequisites

- **Java JDK 11 or higher** (JDK 17+ recommended)
- **JavaFX SDK** (for GUI) - Will be auto-detected or downloaded
- **SQLite/MariaDB** - SQLite is included (no setup needed) or optional MariaDB

### Step 1: Clone and Setup

```bash
# Clone the repository
git clone https://github.com/ayushmaninbox/railway-system.git
cd "railway-system"

# Make scripts executable (if needed)
chmod +x *.sh
```

### Step 2: Download Dependencies

The required JAR files are already included, but if missing:

```bash
# SQLite JDBC Driver
wget https://github.com/xerial/sqlite-jdbc/releases/download/3.45.2.0/sqlite-jdbc-3.45.2.0.jar -O sqlite-jdbc.jar

# MariaDB JDBC Driver (optional)
wget https://repo1.maven.org/maven2/org/mariadb/jdbc/mariadb-java-client/3.4.1/mariadb-java-client-3.4.1.jar -O mariadb-java-client.jar
```

### Step 3: Download JavaFX SDK (if not auto-detected)

```bash
# Download JavaFX SDK (Linux x64)
wget https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_linux-x64_bin-sdk.zip
unzip openjfx-21.0.2_linux-x64_bin-sdk.zip
export JAVAFX_HOME=$(pwd)/javafx-sdk-21.0.2
```

The script will auto-detect JavaFX if it's in the project directory.

### Step 4: Run the Application

**Option 1: Run GUI Application (Recommended)**

```bash
./run_gui.sh
```

**Option 2: Run Console Demo**

```bash
./run_demo.sh
```

## 📋 Using MariaDB (Optional)

If you prefer MariaDB instead of SQLite:

```bash
# 1. Install MariaDB (if not installed)
sudo pacman -S mariadb  # Arch Linux
sudo systemctl start mariadb

# 2. Create database
mariadb -u root -p -e "CREATE DATABASE railway_reservation;"

# 3. Setup connection
./setup_mariadb.sh

# 4. Run GUI (automatically uses MariaDB)
./run_gui.sh
```

## 💻 Usage Guide

### GUI Application

1. **View Trains Tab**: Browse all available trains and their details
2. **Manage Trains Tab**: Add or update train information
3. **Book Tickets Tab**:
   - Add/Update passenger details (ID, Name, Age, Email, Phone, Balance)
   - Enter Train ID and number of tickets
   - Click "Book Ticket" to make a reservation
4. **Booking History Tab**: View all past bookings with details

### Key Features

- ✅ **Real-time Database Sync**: All changes are saved to database immediately
- ✅ **Thread-Safe Booking**: Multiple users can book simultaneously
- ✅ **Data Persistence**: All data persists in database across sessions
- ✅ **Exception Handling**: Proper error messages for invalid operations
- ✅ **Refresh Buttons**: Reload data directly from database

## 🗂️ Project Structure

```
src/
├── model/              # Entity classes (Train, Passenger, Booking)
├── exception/          # Custom exception classes
├── service/            # Business logic (TicketBookingService)
├── util/               # Utility classes (FileManager, CurrencyUtil)
├── database/           # JDBC operations (DatabaseManager)
├── gui/                # JavaFX GUI application
└── demo/               # Console demonstrations
```

## 🔧 Configuration

### Database Options

**SQLite (Default)**: No configuration needed. Database file `railway_reservation.db` is created automatically.

**MariaDB**: Set environment variables:

```bash
export DB_URL="jdbc:mariadb://localhost:3306/railway_reservation"
export DB_USER="root"
export DB_PASS="your_password"
```

Or use the setup script: `./setup_mariadb.sh`

### Verify Database Connection

Check which database is being used when you run the GUI - it will display:

```
Using database: jdbc:mariadb://localhost:3306/railway_reservation
```

or

```
Using database: sqlite (default)
```

## 📊 Database Management

### View Data in SQLite

```bash
sqlite3 railway_reservation.db

# Inside SQLite shell:
.tables                    # List all tables
SELECT * FROM trains;      # View trains
SELECT * FROM bookings;    # View bookings
```

### View Data in MariaDB

```bash
mariadb -u root -p railway_reservation

# Inside MariaDB shell:
SHOW TABLES;
SELECT * FROM trains;
SELECT * FROM bookings;
```

## 🎯 Key Concepts Demonstrated

### Exception Handling

- Custom exceptions: `InvalidBookingException`, `InsufficientBalanceException`, `InsufficientSeatsException`
- Try-catch-finally blocks for resource cleanup
- Exception propagation and handling

### Concurrency & Multithreading

- Thread-safe booking using `ReentrantLock`
- `ConcurrentHashMap` for thread-safe collections
- Deadlock demonstration and resolution
- Synchronized operations

### Collections & Lambda

- Generics: `List<Train>`, `Map<Integer, Long>`, `Set<Integer>`
- Lambda expressions and Stream API
- Method references

### File I/O & Serialization

- Object serialization (`bookings.ser`)
- File reading/writing
- Serializable interface implementation

### JDBC & Database

- Connection management (Singleton pattern)
- PreparedStatement (SQL injection prevention)
- CRUD operations
- Auto-increment primary keys

### JavaFX GUI

- Scene building and layout
- Event handling
- TableView with data binding
- ObservableList for reactive UI

## 🐛 Troubleshooting

### JavaFX Not Found

```bash
# Download JavaFX SDK
wget https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_linux-x64_bin-sdk.zip
unzip openjfx-21.0.2_linux-x64_bin-sdk.zip
export JAVAFX_HOME=$(pwd)/javafx-sdk-21.0.2
```

### MariaDB Connection Issues

- Ensure MariaDB is running: `sudo systemctl status mariadb`
- Check credentials in `.env` file
- Verify database exists: `mariadb -u root -p -e "SHOW DATABASES;"`

### Compilation Errors

- Make sure all JAR files are in project root
- Check Java version: `java -version` (should be 11+)
- Ensure JavaFX SDK is properly extracted

### Data Not Updating

- Click "Refresh" buttons in GUI to reload from database
- Check database connection status in GUI startup message
- Verify environment variables are set correctly

## 📝 Notes

- Tables are automatically created on first run
- Database file (`railway_reservation.db`) is created automatically with SQLite
- Booking IDs are auto-generated by database (no conflicts)
- All operations are thread-safe and synchronized
- GUI refreshes data from database on startup and after operations

## 📄 License

This project is for educational purposes demonstrating Java concepts.

## 🤝 Contributing

Feel free to submit issues and enhancement requests!
