# 📚 Library Management System

A Java-based library management system with interactive console UI, demonstrating OOP principles and design patterns.

---

## ⚡ Quick Start

**Compile and Run:**

Step 1: Compile all Java files
javac -d bin src/**/*.java

Step 2: Run the application
java -cp bin Main

**First Run:** The system will initialize with sample data (15 books, 5 patrons), display the main menu, and wait for your input.

---

## 🎯 Features

- 📚 **Book Management** - Add, search, update, remove books
- 👥 **Patron Management** - Register users and track history
- 📖 **Lending Operations** - Checkout/return with fine calculation
- 🔍 **Smart Search** - Search by title, author, ISBN (Strategy Pattern)
- ��� **Reservations** - Queue system with notifications (Observer Pattern)
- 📊 **Reports** - Inventory statistics and analytics
- 🏢 **Multi-Branch** - Manage multiple library locations
- 💡 **Recommendations** - Personalized book suggestions

---

## 📊 Class Diagram

### System Architecture

**Four-Layer Design:**

Layer 1: Main.java (Console UI) - User interaction
Layer 2: Services (7 classes) - Business logic
Layer 3: Repositories (5 classes) - Data access
Layer 4: Models (5 entities) - Book, Patron, BorrowingRecord, etc.

**Design Patterns:**
- 🔍 Strategy Pattern - Flexible search algorithms
- 📢 Observer Pattern - Automated notifications
- 🔧 Singleton Pattern - Configuration management
- 💾 Repository Pattern - Data access abstraction

---

### Core Domain Models

**📖 Book Entity**
- isbn: String (unique identifier)
- title: String
- author: String
- publicationYear: int
- genre: String
- isAvailable: boolean
- currentBorrowerId: String

**👤 Patron Entity**
- patronId: String (unique ID)
- name: String
- email: String
- phone: String
- isActive: boolean
- currentBorrowedBooksCount: int

**📋 BorrowingRecord Entity**
- recordId: String (unique record ID)
- patronId: String (who borrowed)
- bookIsbn: String (which book)
- checkoutDate: LocalDate
- dueDate: LocalDate
- returnDate: LocalDate
- isOverdue: boolean

---

### 🎨 Design Patterns Overview

**🔍 Strategy Pattern (Search System)**

BookSearchContext
│
└── SearchStrategy (interface)
├─ SearchByTitle
├─ SearchByAuthor
└─ SearchByISBN

How it works: User selects search type → Context switches strategy → Different algorithm executes

---

**📢 Observer Pattern (Notifications)**

ReservationNotifier (Subject)
│
└── attaches
│
└─ PatronObserver (Observer)

How it works: Book returned → Notifier alerts observers → Patrons receive email notifications

---

### 🔗 Entity Relationships

Book (1) ──< BorrowingRecord (many)
Patron (1) ──< BorrowingRecord (many)
Book (1) ──< Reservation (many)
Patron (1) ──< Reservation (many)

**Data Flow:**

Service Layer → Repository Layer → Model Entities
Business Logic → Data Access → Domain Objects

---

## 🖥️ Console UI Guide

### Main Menu

When you run the program, you'll see:

1. 📚 Book Management
2. 👥 Patron Management
3. 📖 Lending Operations (Checkout/Return)
4. 🔍 Search Books
5. 📊 Inventory & Reports
6. 🔖 Reservations
7. 🏢 Branch Management
8. 💡 Book Recommendations
9. 📈 System Statistics
0. 🚪 Exit

---

### 🎯 How to Navigate

- Type a number (0-9) and press Enter
- Follow the prompts in each sub-menu
- Type 0 to go back to previous menu
- Press Enter to continue after viewing results

---

### 📚 Example 1: Adding a New Book

Step 1: Main Menu → Enter 1 (Book Management)
Step 2: Select 1 (Add New Book)
Step 3: Enter details when prompted

Example Input:
- ISBN: 978-0-134-68599-1
- Title: Effective Java
- Author: Joshua Bloch
- Year: 2018
- Genre: Programming

Result: ✅ Book added successfully!

---

### 📖 Example 2: Checking Out a Book

Step 1: Main Menu → Enter 3 (Lending Operations)
Step 2: Select 1 (Checkout Book)
Step 3: Enter Patron ID and Book ISBN

Example Input:
- Patron ID: PAT001
- Book ISBN: 978-0-134-68599-1

Result: ✅ Checkout successful!
- Patron: John Doe
- Book: Effective Java
- Due Date: 2026-03-07
- Record ID: REC-20260221-00010-F5G6

**What happens behind the scenes:**
- System checks book availability
- Verifies patron borrowing limit (max 5 books)
- Calculates due date (14 days from today)
- Creates borrowing record
- Updates book status to borrowed

---

### 📚 Example 3: Returning a Book

Step 1: Main Menu → Enter 3 (Lending Operations)
Step 2: Select 2 (Return Book)
Step 3: Enter Record ID or Patron ID

Example with overdue fine:
- Patron ID: PAT001
- Select book from list: 1984

Result: ✅ Book returned successfully!
- Book: 1984
- ⚠️ Book was 3 days overdue
- 💰 Fine: $3.00

---

### 🔍 Example 4: Searching for Books (Strategy Pattern Demo)

Step 1: Main Menu → Enter 4 (Search Books)
Step 2: Choose search type (1-Title, 2-Author, 3-ISBN)

**Search by Title:**
- Enter title: Java
- Result: Found 2 books
  • Effective Java by Joshua Bloch (2018) - ✅ Available
  • Head First Java by Kathy Sierra (2005) - ❌ Borrowed

**Search by Author:**
- Enter author: Orwell
- Result: Found 1 book
  • 1984 by George Orwell (1949) - ✅ Available

**Behind the scenes:** BookSearchContext switches between SearchByTitle, SearchByAuthor, and SearchByISBN strategies at runtime!

---

### 🔖 Example 5: Reserving a Book (Observer Pattern Demo)

Step 1: Main Menu → Enter 6 (Reservations)
Step 2: Select 1 (Reserve a Book)
Step 3: Enter Patron ID and Book ISBN

Example Input:
- Patron ID: PAT004
- Book ISBN: 978-0-132-35088-4

Result: ✅ Reservation created!
- Book: Clean Code
- Reservation ID: RES-20260221-00001-X1Y2
- Status: PENDING

**What happens next (Observer Pattern):**
1. Reservation added to queue
2. PatronObserver attached to ReservationNotifier
3. When book is returned, patron gets automatic email notification!

---

### 📊 Example 6: Viewing System Statistics

Step 1: Main Menu → Enter 9 (System Statistics)

Result Display:

📚 BOOKS:
Total Books:          15
Available Books:      12
Borrowed Books:       3

👥 PATRONS:
Total Patrons:        5
Active Patrons:       5

📖 LENDING:
Active Borrowings:    3
Overdue Books:        1

🔖 RESERVATIONS:
Active Reservations:  2

🏢 BRANCHES:
Total Branches:       3
Open Branches:        3

---

### 💡 Example 7: Getting Book Recommendations

Step 1: Main Menu → Enter 8 (Book Recommendations)
Step 2: Enter your Patron ID

Example Input:
- Patron ID: PAT001

Result: 💡 Personalized recommendations for you:
• The Pragmatic Programmer by Andrew Hunt - ✅ Available
• Refactoring by Martin Fowler - ✅ Available
• Code Complete by Steve McConnell - ✅ Available

**How it works:**
- Analyzes your borrowing history
- Identifies genre and author preferences
- Uses collaborative filtering algorithm
- Shows similar books you haven't read

---

## 💡 Tips & Tricks

### Pre-loaded Sample Data

The system comes with:
- ✅ 15 Books across 4 genres (Programming, Fiction, Science, Business)
- ✅ 5 Patrons (PAT001 to PAT005)
- ✅ 3 Library Branches (Main, Downtown, North)

**Sample Patron IDs you can use:**
- PAT001 - John Doe
- PAT002 - Jane Smith
- PAT003 - Alice Johnson
- PAT004 - Bob Williams
- PAT005 - Charlie Brown

**Sample Book ISBNs:**
- 978-0-134-68599-1 - Effective Java
- 978-0-132-35088-4 - Clean Code
- 978-0-452-28423-4 - 1984
- 978-0-553-10953-5 - A Brief History of Time

---

### 🎬 Quick Test Scenarios

**Scenario 1: Complete Checkout Flow**
Main Menu → 3 → 1
Patron ID: PAT001
ISBN: 978-0-134-68599-1
✅ Success!

**Scenario 2: See Strategy Pattern in Action**
Main Menu → 4 → 1 (Search by Title)
Enter: Java
(Watch SearchByTitle strategy execute)

Back → 4 → 2 (Search by Author)
Enter: Orwell
(Watch SearchByAuthor strategy - different algorithm!)

**Scenario 3: Observer Pattern Demo**
Step 1: Checkout a book (PAT001, any ISBN)
Step 2: Reserve same book (PAT004)
Step 3: Return the book
Step 4: Watch console for automatic email notification!

---

## 📁 Project Structure

```
library-management-system/
│
├── src/com/library/
│   │
│   ├── Main.java (Entry point)
│   │
│   ├── model/ (5 classes)
│   │   ├── Book.java
│   │   ├── Patron.java
│   │   ├── BorrowingRecord.java
│   │   ├── Reservation.java
│   │   └── LibraryBranch.java
│   │
│   ├── service/ (7 classes)
│   │   ├── BookService.java
│   │   ├── PatronService.java
│   │   ├── LendingService.java
│   │   ├── InventoryService.java
│   │   ├── ReservationService.java
│   │   ├── RecommendationService.java
│   │   └── BranchService.java
│   │
│   ├── repository/ (5 classes)
│   │   ├── BookRepository.java
│   │   ├── PatronRepository.java
│   │   ├── BorrowingRecordRepository.java
│   │   ├── ReservationRepository.java
│   │   └── BranchRepository.java
│   │
│   ├── search/ (5 classes - Strategy Pattern)
│   │   ├── SearchStrategy.java
│   │   ├── SearchByTitle.java
│   │   ├── SearchByAuthor.java
│   │   ├── SearchByISBN.java
│   │   └── BookSearchContext.java
│   │
│   ├── observer/ (4 classes - Observer Pattern)
│   │   ├── Observer.java
│   │   ├── Subject.java
│   │   ├── PatronObserver.java
│   │   └── ReservationNotifier.java
│   │
│   ├── validator/ (3 classes)
│   ├── exception/ (8 classes)
│   ├── util/ (3 classes)
│   ├── config/ (1 class)
│   ├── enums/ (4 classes)
│   └── constants/ (2 classes)
│
├── library.properties
├── library.log
└── README.md
```

**Total: 50+ classes in 11 packages**

---

## 🚀 Advanced Features Explained

### 🔧 Configuration Management (Singleton Pattern)

The system uses library.properties file for configuration:

max.books.per.patron=5
loan.period.days=14
fine.per.day=1.00
email.notifications=true

**How to modify:**
1. Open library.properties in any text editor
2. Change values (e.g., loan.period.days=21)
3. Restart the application

---

### 📝 Logging System

All operations are logged to library.log:

✅ INFO: Book checked out - ISBN: 978-0-134-68599-1
⚠️ WARN: Book overdue - PatronID: PAT001
❌ ERROR: Invalid ISBN format

**Log levels:** INFO, WARN, ERROR, DEBUG

---

### 🎓 Learning Outcomes

By exploring this project, you'll understand:

✅ OOP Principles - Encapsulation, Inheritance, Polymorphism
✅ Design Patterns - Strategy, Observer, Singleton, Repository
✅ Exception Handling - Custom exceptions with meaningful messages
✅ Data Validation - Input validation and business rule enforcement
✅ Date/Time Operations - Using Java's LocalDate API
✅ Console UI Design - Menu-driven interactive applications
✅ Code Organization - Multi-layer architecture (Model-Service-Repository)

---

### 📞 Support & Contribution

**Found a bug?** Open an issue on GitHub
**Want to contribute?** Fork the repo and submit a PR
**Need help?** Check the inline code comments

---

## 🎉 You're All Set!

Run java -cp bin Main and start exploring the Library Management System!

**Happy Coding!** 💻📚

---