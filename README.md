# 🚆 Railway Reservation Management System

## 📌 Project Overview

The **Railway Reservation Management System** is a Java-based console application developed using Java, JDBC, and MySQL.

This application allows passengers to register, log in, search for trains, book tickets, view booking details, and cancel tickets. It also provides an admin module to manage trains, passengers, bookings, RAC, and Waiting List information.

The system manages ticket allocation, seat availability, cancellations, and automatic promotion of passengers between Confirmed, RAC, and Waiting List statuses.

## 🛠️ Technologies Used

- **Programming Language:** Java
- **Database:** MySQL
- **Database Connectivity:** JDBC
- **IDE:** Eclipse
- **Version Control:** Git and GitHub

## ✨ Features

### 👨‍💼 Admin Module

- Admin Login
- Add New Trains
- View All Trains
- Update Train Details
- Delete Trains
- View All Registered Passengers
- View All Bookings
- View RAC and Waiting List

### 👤 Passenger Module

- Passenger Registration
- Passenger Login
- Search Train by Train Number
- Search Available Trains by Source and Destination
- Book Train Tickets
- View My Bookings
- Search Ticket Using PNR Number
- Cancel Tickets
- View RAC and Waiting List

### 🎫 Ticket Booking Features

- Confirmed Ticket Allocation
- RAC (Reservation Against Cancellation)
- Waiting List Management
- Automatic PNR Number Generation
- Partial Ticket Cancellation
- Seat Availability Management
- Automatic RAC and Waiting List Promotion
- FIFO (First In, First Out) Queue Management
- Partial Promotion from RAC to Confirmed
- Partial Promotion from Waiting List to RAC
- Separate PNR Generation During Partial Promotion
- Automatic Queue Updates After Ticket Cancellation

### 🔄 RAC and Waiting List Management

- Passengers are allocated Confirmed, RAC, or Waiting List tickets based on seat availability.
- When a Confirmed ticket is cancelled, available seats are first allocated to RAC passengers.
- When RAC seats become available, Waiting List passengers are promoted to RAC.
- The system follows FIFO order while promoting passengers.
- If only some seats are available for promotion, the system splits the booking into separate PNR records.
- The original PNR retains the remaining seats, while a new PNR is generated for the promoted seats.
- Queue information is updated automatically after cancellations and promotions.

## 📂 Project Structure

```text
RailwayReservationSystem/
│
├── src/
│   └── com/
│       └── railway/
│           ├── Main.java
│           ├── Admin.java
│           ├── AdminDashboard.java
│           ├── AdminManager.java
│           ├── Passenger.java
│           ├── PassengerDashboard.java
│           ├── PassengerManager.java
│           ├── Train.java
│           ├── TrainManager.java
│           ├── Booking.java
│           ├── BookingManager.java
│           ├── QueueManager.java
│           └── DBConnection.java
│
├── .classpath
├── .project
├── .gitignore
└── README.md
```

## ⚙️ Requirements

Before running this project, install:

1. Java Development Kit (JDK)
2. Eclipse IDE
3. MySQL Server
4. MySQL Connector/J (JDBC Driver)

## 🚀 How to Run the Project

1. Clone or download this repository.
2. Open Eclipse IDE.
3. Import the project as an Existing Project into Workspace.
4. Configure the MySQL database connection in `DBConnection.java` using your local database credentials.
5. Create the required database and tables in MySQL.
6. Add the MySQL Connector/J library to the project's build path.
7. Open `Main.java` inside `src/com/railway/`.
8. Run the application as a Java Application.

**Note:** The application expects a MySQL database named `RailwayReservation` and the required tables: `admins`, `passengers`, `trains`, and `bookings`. A database setup SQL script is not currently included in this repository.

## 🗄️ Database Connectivity

The application uses JDBC to connect Java with MySQL.

Database connection details are configured in:

`src/com/railway/DBConnection.java`

**Security Note:** Do not upload database passwords or other sensitive credentials to GitHub. Configure credentials securely on your local machine.

## 🔮 Future Enhancements

- Graphical User Interface (GUI)
- Online Payment Integration
- Email or SMS Ticket Notifications
- Improved Password Security
- Admin and Passenger Account Management

## 👩‍💻 Author

**Mahesha S**

Railway Reservation Management System

---

⭐ If you find this project useful, feel free to explore the repository!