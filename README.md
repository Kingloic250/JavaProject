# Smart Personal Budget Tracker

A Java desktop application for managing personal finances with multi-user support via socket communication.

## Features

- **User Authentication**: Login with username and password
- **Two User Roles**:
  - **Admin**: Manage users, categories, view all transactions
  - **Regular User**: CRUD own transactions, set budgets
- **Budget Management**: Set monthly budgets per category
- **Transaction Tracking**: Record income and expenses
- **Socket Server**: Embedded multi-user support
- **MySQL Database**: Persistent data storage

## Technology Stack

- **Language**: Java
- **UI Framework**: Java Swing
- **Database**: MySQL (via XAMPP)
- **Architecture**: MVC (Model-View-Controller)
- **Communication**: Java Socket (TCP/IP)

## Project Structure

```
src/
├── model/           # Data classes (User, Category, Transaction, Budget)
├── view/           # Swing UI (LoginFrame, AdminDashboard, UserDashboard)
├── controller/    # Business logic
├── database/       # DBConnection + DAOs
├── socket/         # SocketServer, SocketClient
└── Main.java      # Application entry point
```

## Database

### Tables (4 tables)

1. **users** - User accounts (id, username, password, role)
2. **categories** - Transaction categories
3. **transactions** - Income/expense records
4. **budgets** - Monthly budget limits

### Default Users

| Username | Password | Role |
|----------|----------|------|
| admin    | admin123 | ADMIN |
| user     | user123 | USER |

## Setup Instructions

### 1. Prerequisites

- Java JDK 17+
- XAMPP (MySQL)
- MySQL Connector/J library

### 2. Database Setup

1. Start XAMPP MySQL server
2. Import the database:
   ```bash
   mysql -u root < database_setup.sql
   ```

### 3. Run the Application

**From Command Line:**
```bash
cd /path/to/JavaProject
java -cp "out:mysql-connector-j-9.6.0.jar" Main
```

**From IntelliJ IDEA:**
1. Open project in IntelliJ
2. Make sure XAMPP MySQL is running
3. Run the Main class

## How to Use

### Login

1. Launch the application
2. Enter username and password
3. Click "Login"

### For Regular Users

1. **Add Transaction**:
   - Go to Transactions tab
   - Click "Add Transaction"
   - Select category, type (INCOME/EXPENSE), amount, description, date
   - Click OK

2. **Manage Budgets**:
   - Go to Budgets tab
   - Click "Add Budget"
   - Select category, enter amount, select month

3. **View Summary**:
   - Go to Summary tab
   - See income, expenses, and balance

### For Admins

1. **Manage Users**:
   - Go to Users tab
   - Add, edit, or delete users

2. **Manage Categories**:
   - Go to Categories tab
   - Add, edit, or delete transaction categories

3. **View All Transactions**:
   - Go to Transactions tab
   - View all users' transactions

## Socket Communication

The application uses an embedded socket server to handle multiple users:

- **Port**: 5000
- **Protocol**: Text-based commands separated by `|`
- **Commands**:
  - `LOGIN|username|password`
  - `GET_TRANSACTIONS`
  - `ADD_TRANSACTION|categoryId|type|amount|description|date`
  - etc.

## Troubleshooting

### "Cannot connect to database"
- Make sure XAMPP MySQL is running
- Run `database_setup.sql`

### "Failed to add transaction"
- Check the date format is `YYYY-MM-DD`
- Make sure all fields are filled

### Login fails
- Default admin: `admin` / `admin123`
- Default user: `user` / `user123`

## Build from Source

```bash
# Compile
javac -d out -cp "mysql-connector-j-9.6.0.jar" \
  src/model/*.java \
  src/database/*.java \
  src/database/DAO/*.java \
  src/controller/*.java \
  src/socket/*.java \
  src/view/*.java \
  src/Main.java
```

## License

Educational project for personal budget management.