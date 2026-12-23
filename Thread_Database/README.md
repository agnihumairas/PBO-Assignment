# Thread and Database in Java

A Java Swing application for managing student data (CRUD) with MySQL. Database work runs on a separate thread, so the GUI stays responsive.

## Features
- Create, read, update, and delete students
- DAO using `Connection`, `PreparedStatement`, `ResultSet`
- Transaction (`commit` / `rollback`): each data change is saved together with its activity log
- Buttons are disabled and a status label ("Saving...") is shown while processing

## Structure
| File | Purpose |
|---|---|
| `src/Main.java` | Starts the GUI |
| `src/MainFrame.java` | GUI, click handlers, threading |
| `src/StudentDAO.java` | CRUD and transaction |
| `src/DBConnection.java` | Database connection |
| `src/Student.java` | Data model |
| `schema.sql` | Database and tables |

## Threading Pattern
Click → disable buttons → show "Saving..." → database on a new thread → `SwingUtilities.invokeLater` → update GUI

A 1 second delay (`Thread.sleep`) is added on purpose so the progress label can be seen.

## How to Run
1. Start MySQL in XAMPP.
2. Run `schema.sql` in phpMyAdmin (SQL tab).
3. Download MySQL Connector/J and copy the `.jar` into `lib/`.
4. In VS Code, check that it appears under **Java Projects > Referenced Libraries**.
5. Run `src/Main.java` (JDK 17 or newer).

## Screenshots
![Main window](screenshots/main.png)
![Saving](screenshots/saving.png)
![Data saved](screenshots/saved.png)
![Duplicate NIM rollback](screenshots/error.png)
