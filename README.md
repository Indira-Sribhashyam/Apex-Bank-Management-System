# Apex Bank Management System (Core Java)

A complete, resume-worthy **Core Java Bank Management System** built with clean modular architecture, solid OOP principles, secure password hashing, custom exception hierarchy, thread safety, and custom CSV file database persistence.

This project is specifically designed to showcase practical backend software engineering skills in Java interviews, particularly focusing on core concepts like concurrency, file IO, design patterns, and defensive programming.

---

## 🌟 Key Engineering Features

1. **Layered 3-Tier Architecture**: Separation of concerns between the Presentation (CLI View), Service (Business Logic), and Repository (Data Access) layers.
2. **Repository Pattern (SOLID)**: De-coupled database access using interfaces. You can swap the persistence layer from CSV files to MySQL + JDBC by changing a single line of injection in `Main.java` without modifying the core services.
3. **Thread-Safe & Deadlock-Free Operations**:
   - Accounts are locked individually using Java's `synchronized` block during deposits and withdrawals to prevent race conditions on balance updates.
   - **Deadlock Prevention**: The fund transfer process locks accounts in a sorted alphabetical order of their account numbers to eliminate circular wait (deadlocks) when multiple concurrent transfers occur.
4. **Hashed Credential Security**: Demonstrates security compliance by hashing user passwords with **SHA-256** before persisting them to the CSV database. Passwords are never saved in plain text.
5. **Custom Exception Hierarchy**: Designed a domain-specific runtime exception structure (inheriting from a base `BankException`) to cleanly handle business logic failures like `InsufficientFundsException` or `AccountNotFoundException`.
6. **Robust Input Validation**: Strict validation for usernames, password complexity (requiring digits and special symbols), and numeric boundaries using Java Regular Expressions (Regex).

---

## 📁 Project Directory Structure

```
d:/Bank Management System/
├── src/
│   └── com/
│       └── bank/
│           ├── Main.java                # Application entry point & session controller
│           ├── model/                   # Domain entities (Encapsulated beans and enums)
│           │   ├── Role.java            # Enum (USER, ADMIN)
│           │   ├── AccountType.java     # Enum (SAVINGS, CURRENT)
│           │   ├── TransactionType.java # Enum (DEPOSIT, WITHDRAW, TRANSFER)
│           │   ├── User.java
│           │   ├── Account.java
│           │   └── Transaction.java
│           ├── repository/              # Data access layer contracts
│           │   ├── UserRepository.java
│           │   ├── AccountRepository.java
│           │   ├── TransactionRepository.java
│           │   └── csv/                 # CSV file implementation of repositories
│           │       ├── CsvUserRepository.java
│           │       ├── CsvAccountRepository.java
│           │       └── CsvTransactionRepository.java
│           ├── service/                 # Core business services
│           │   ├── UserService.java
│           │   ├── AccountService.java
│           │   └── TransactionService.java
│           ├── exception/               # Custom runtime exceptions
│           │   ├── BankException.java
│           │   ├── AuthenticationException.java
│           │   ├── InsufficientFundsException.java
│           │   ├── AccountNotFoundException.java
│           │   └── InvalidTransactionException.java
│           └── util/                    # Utility logic and testing suite
│               ├── InputValidator.java
│               ├── HashUtil.java
│               ├── Logger.java          # Custom timestamped and ANSI color-coded console logs
│               └── TestDriver.java      # Automated integration and boundary test suite
├── data/                                # Local CSV database folder (generated at runtime)
│   ├── users.csv
│   ├── accounts.csv
│   └── transactions.csv
├── compile_run.ps1                      # Powershell build and execution runner script
└── README.md                            # Documentation
```

---

## 🚀 How to Compile & Run

### Method 1: Using the PowerShell Script (Windows)
At the root of the project folder, open PowerShell and execute:
```powershell
.\compile_run.ps1
```
This script will compile the code into a `/bin` directory and automatically launch the CLI.

### Method 2: Manual Compilation via Command Line
Run the following standard Java compiler and runner commands from the root directory:
```bash
# Compile
javac -d bin -sourcepath src src/com/bank/Main.java

# Run
java -cp bin com.bank.Main
```

---

## 🧪 Automated Testing
To run the automated test suite verifying edge cases programmatically:
```bash
# Compile test driver
javac -d bin -sourcepath src src/com/bank/util/TestDriver.java

# Run test driver with assertions enabled (-ea)
java -ea -cp bin com.bank.util.TestDriver
```

---

## 🔑 Seeding / Demo Credentials
To ease testing, the system automatically detects if the database is clean and seeds the following default accounts upon its first run:

* **Administrator Portal**:
  * **Username**: `admin`
  * **Password**: `Admin@123`
* **Customer Portal**:
  * **Username**: `user1`
  * **Password**: `User@123`
  * **Active Account**: `ACC10001` (Pre-loaded with a balance of ₹5,000.00 SAVINGS)

---

## 💻 Console Portal Menus

### Customer Actions
1. **Create Account**: Open a SAVINGS or CURRENT account.
2. **Deposit Funds**: Credit money to an active account number.
3. **Withdraw Funds**: Debits funds with automatic balance validation.
4. **Transfer Funds**: Send money to another account instantaneously.
5. **Check Balance**: View structured overview of all accounts and opening dates.
6. **Transaction Statement**: Print structured tabular ledger of credits, debits, and transfers.

### Administrative Console
1. **View System Users**: Displays user database records, roles, and signup times.
2. **View All Accounts**: View bank-wide accounting balances and owners.
3. **View Central Transaction Logs**: Global ledger for internal operations auditing.
4. **Register New Administrator**: Grant access privilege roles.
