# RailConnect – Online Reservation System

RailConnect is a Java-based Online Reservation System developed to simplify train ticket reservations and management. The application provides a user-friendly graphical interface built with Java Swing and uses SQLite for storing and managing reservation data.

The system allows users to create accounts, log in, search for available trains, book tickets, view their reservations and cancel existing bookings.

## Features

### 1. User Registration and Login
- Create a new user account using an email address.
- Secure password storage using password hashing.
- Login authentication.
- Validation of user credentials.

### 2. Train Booking
- View available trains.
- Select a train and travel class.
- Enter passenger information.
- Select a journey date.
- Generate a unique Passenger Name Record (PNR).
- Receive booking confirmation.

### 3. Reservation Management
- View personal reservations.
- Retrieve booking information.
- Track reservation status.

### 4. Ticket Cancellation
- Search for reservations using a PNR.
- View reservation details before cancellation.
- Confirm ticket cancellation.

### 5. Database Management
- SQLite database integration.
- JDBC connectivity.
- Persistent storage of users, trains and reservations.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application development |
| Java Swing | Graphical User Interface |
| SQLite | Database management |
| JDBC | Database connectivity |
| Git & GitHub | Version control |

## Project Structure

```text
JavDev-Task1-OnlineReservationSystem/
│
├── Database/
│   └── reservation.db
│
├── lib/
│   └── sqlite-jdbc-3.54.1.0.jar
│
├── out/
│
├── src/
│   ├── Main.java
│   ├── LoginFrame.java
│   ├── RegisterFrame.java
│   ├── DashboardFrame.java
│   ├── BookingFrame.java
│   ├── BookingDAO.java
│   ├── BookingHandler.java
│   ├── ReservationDAO.java
│   ├── ReservationsFrame.java
│   ├── CancellationDAO.java
│   ├── CancellationFrame.java
│   ├── UserDAO.java
│   └── DBConnection.java
│
└── README.md
```

## Requirements

Before running the application, ensure you have:

- Java Development Kit (JDK) 17 or later.
- Visual Studio Code or another Java IDE.
- SQLite JDBC driver.

## Installation and Setup

### 1. Clone the repository

```bash
git clone https://github.com/LunganiFk450/OIBSIP.git
```

### 2. Navigate to the project directory

```bash
cd JavDev-Task1-OnlineReservationSystem
```

### 3. Compile the Java files

Open PowerShell in the project directory and execute:

```powershell
$files = Get-ChildItem .\src -Filter *.java -Recurse | ForEach-Object { $_.FullName }

javac --add-modules jdk.httpserver -cp "lib\sqlite-jdbc-3.54.1.0.jar" -d out $files
```

### 4. Run the application

```powershell
java --add-modules jdk.httpserver -cp "out;lib\sqlite-jdbc-3.54.1.0.jar" Main
```

## Database

RailConnect uses SQLite to store application data.

The database is located in:

```text
Database/reservation.db
```

The database manages information such as:
- User accounts.
- Train information.
- Passenger reservations.
- Booking details and reservation status.

## Application Workflow

1. Launch the application.
2. Register a new account or log in.
3. Access the main dashboard.
4. Search and select an available train.
5. Enter passenger and journey details.
6. Confirm the booking and receive a PNR.
7. View or cancel reservations when necessary.

## Future Improvements

Potential enhancements include:
- Automated email notifications for registration and successful bookings.
- Improved train search and filtering.
- Enhanced reporting and reservation history.
- Additional user interface improvements.
- Deployment as a web-based reservation platform.

## Author

**Lungani Fakazi**

Computer Science Honours Graduate Candidate  
University of KwaZulu-Natal (UKZN)

## Project Purpose

This project was developed as part of the Oasis Infobyte Internship (OIBSIP) Java Development programme to demonstrate practical skills in Java programming, object-oriented development, GUI design, database integration and software development.