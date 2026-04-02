# Bus Ticket Reservation System — PRD

Java Mini Project | JavaFX Desktop Application  
Subject: Object-Oriented Software Design (OOSD)

---

## 1. Project Overview

The Bus Ticket Reservation System is a standalone JavaFX desktop application that simulates an online bus booking platform.

**Platform:** JavaFX Desktop App  
**Language:** Java (JDK 11+)  
**Data Handling:** In-memory + File Serialization  
**Database:** Not used  

### Core Features
- Search buses
- View seat availability
- Book and cancel tickets
- Persist bookings locally

---

## 2. Objectives

- Implement Object-Oriented Programming principles
- Handle concurrent booking using multithreading
- Use generics for type safety
- Apply collections for data management
- Implement file handling for persistence
- Build a JavaFX GUI

---

## 3. Scope

### In Scope
- Bus and route management
- Seat availability tracking
- Passenger booking system
- Concurrent booking handling
- Booking cancellation
- File-based persistence
- JavaFX UI

### Out of Scope
- Payment gateway
- Networking/server-side features
- Database integration
- PDF ticket generation

---

## 4. System Design

### 4.1 Class Architecture

| Component       | Type        | Description                    |
|----------------|------------|--------------------------------|
| Vehicle        | Abstract   | Base transport class           |
| Bus            | Concrete   | Extends Vehicle                |
| Passenger      | Serializable | Stores user data             |
| Route          | Concrete   | Source-destination             |
| Booking        | Serializable | Booking details              |
| BookingManager | Service    | Handles booking logic          |
| BusFleet       | Service    | Manages buses                  |
| FileHandler    | Utility    | File operations                |
| Bookable       | Interface  | Booking contract               |
| SeatType       | Enum       | Seat categories                |

---

### 4.2 OOP Principles

**Encapsulation**
- Private fields with getters/setters

**Inheritance**
- `Bus extends Vehicle`

**Polymorphism**
- Runtime method resolution

**Abstraction**
- Abstract classes and interfaces

---

## 5. Enumerations

### SeatType
- WINDOW  
- AISLE  
- SLEEPER  

### BookingStatus
- CONFIRMED  
- CANCELLED  
- WAITLISTED  

### BusStatus
- ACTIVE  
- FULL  
- DEPARTED  

---

## 6. Generics

### Generic Pair Class

`Pair<T, U>`

**Use Cases**
- Seat → Passenger mapping
- Route → Bus mapping
- Booking summaries

---

### Bounded Generics

`<T extends Number> calculateFare(T basePrice, T discount)`

---

## 7. Collections

| Structure     | Type                          | Purpose              |
|--------------|-------------------------------|----------------------|
| busList       | ArrayList<Bus>               | Store buses          |
| bookingMap    | HashMap<String, Booking>     | Booking lookup       |
| passengerList | ArrayList<Passenger>         | Passenger records    |
| seatMap       | HashMap<Integer, Passenger>  | Seat allocation      |
| waitingList   | ArrayList<Passenger>         | Waitlist             |
| routeMap      | HashMap<String, List<Bus>>   | Route mapping        |

Sorting uses `Collections.sort()` with custom comparators.

---

## 8. Multithreading

### Threads

- BookingThread
- CancellationThread
- WaitlistNotifier
- FileWriterThread

### Synchronization

- `synchronized bookSeat()` prevents double booking
- Partial locking in cancellation
- `wait()` / `notify()` for waitlist handling
- Deadlock avoided via consistent locking

### Methods Used

- `sleep()`
- `join()`
- `yield()`

---

## 9. File Handling

### Serialization
- Stored in `bookings.dat`
- Uses ObjectOutputStream

### Deserialization
- Loaded at startup
- Uses ObjectInputStream

### Additional
- FileWriter for reports
- RandomAccessFile for schedules

---

## 10. UI Design (JavaFX)

### Tabs

| Tab           | Function            |
|---------------|---------------------|
| Dashboard     | Overview            |
| Search        | Find buses          |
| Book Ticket   | Booking             |
| My Bookings   | Manage bookings     |
| Manage Buses  | Admin features      |

### Components
- Label, TextField, Button
- ComboBox
- TableView
- GridPane, VBox, HBox
- Alert dialogs

### Event Handling
- setOnAction handlers
- Booking → thread execution
- Cancellation → notifier trigger

---

## 11. Modules

| Package   | Responsibility        |
|----------|-----------------------|
| model    | Core classes          |
| enums    | Enumerations          |
| service  | Business logic        |
| generics | Generic utilities     |
| fileio   | File handling         |
| threads  | Concurrency           |
| ui       | JavaFX controllers    |

---

## 12. Functional Requirements

### FR-1: Bus Management
- Add/remove buses
- Store in ArrayList
- Sort by time/fare

### FR-2: Booking
- Input passenger details
- Validate seat availability
- Store in HashMap
- Handle waitlist

### FR-3: Cancellation
- Free seat
- Notify waitlist

### FR-4: Search
- Filter by route/date
- Display availability

### FR-5: Persistence
- Save bookings
- Reload on startup
- Export reports

---

## 13. Non-Functional Requirements

- Modularity
- Thread safety
- Type safety
- Persistence
- Usability
- Portability (JDK 11+)
- No database

---

## 14. Constraints

- Must be JavaFX desktop app
- No database allowed
- Use collections (no raw arrays)
- Demonstrate real concurrency
- Use generics properly
- Handle exceptions
- Clear UI inputs after actions

---

## 15. Deliverables

| Item               | Description              |
|--------------------|--------------------------|
| Source Code        | Organized packages       |
| Executable JAR     | Runnable application     |
| bookings.dat       | Serialized data          |
| booking_report.txt | Exported report          |
| README.md          | Setup instructions       |