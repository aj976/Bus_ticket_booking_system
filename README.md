# Bus Ticket Reservation System (BRS)
**JavaFX Desktop App — Java 8 | OOSD Mini Project**

---

## Project Structure

```
BRS/
└── src/
    ├── enums/
    │   ├── SeatType.java          — WINDOW, AISLE, SLEEPER
    │   ├── BookingStatus.java     — CONFIRMED, CANCELLED, WAITLISTED
    │   └── BusStatus.java        — ACTIVE, FULL, DEPARTED
    ├── model/
    │   ├── Bookable.java          — Interface (booking contract)
    │   ├── Vehicle.java           — Abstract base class
    │   ├── Bus.java               — Extends Vehicle, implements Bookable
    │   ├── Route.java             — Source-destination + distance
    │   ├── Passenger.java         — Serializable passenger details
    │   └── Booking.java           — Serializable booking record
    ├── generics/
    │   └── Pair<T,U>.java         — Generic pair (seat→passenger mapping)
    ├── service/
    │   ├── BusFleet.java          — ArrayList<Bus>, HashMap<route, buses>
    │   └── BookingManager.java    — Thread-safe booking & cancel logic
    ├── fileio/
    │   └── FileHandler.java       — Serialization, FileWriter report
    ├── threads/
    │   ├── BookingThread.java     — Async booking with sleep()/join()
    │   ├── CancellationThread.java— Async cancellation with yield()
    │   ├── WaitlistNotifier.java  — wait()/notify() daemon thread
    │   └── FileWriterThread.java  — Auto-save every 30s daemon thread
    └── ui/
        ├── MainApp.java           — JavaFX Application main class
        ├── BusRow.java            — TableView row wrapper for Bus
        └── BookingRow.java        — TableView row wrapper for Booking
```

---

## Eclipse Setup (Java 8 — No Extra SDK Needed)

Since you have **Oracle JDK 8**, JavaFX is already bundled. Follow these steps:

### Step 1 — Import the Project
1. Open Eclipse
2. `File → Open Projects from File System…`
3. Click **Directory…** → select the `BRS` folder
4. Click **Finish**

> If it isn't detected automatically:
> `File → New → Java Project` → uncheck "Use default location" → browse to `BRS` folder → Finish

---

### Step 2 — Set the Source Folder
1. Right-click the project → `Build Path → Configure Build Path…`
2. Go to the **Source** tab
3. Ensure `BRS/src` is listed as a source folder
4. If not: click **Add Folder…** → check `src` → OK

---

### Step 3 — Set the Main Class and Run
1. Right-click `MainApp.java` → `Run As → Java Application`
2. The app will launch with a dark-themed window

---

## Output Files

| File               | Description                                |
|--------------------|--------------------------------------------|
| `bookings.dat`     | Auto-serialized bookings (saved on close)  |
| `booking_report.txt` | Human-readable report (Manage → Export) |

Both files are written to the **Eclipse workspace run directory**
(usually the project root when run from Eclipse).

---

## Features

| Tab           | What it does                                              |
|---------------|-----------------------------------------------------------|
| Dashboard     | Live stats cards + full fleet table                       |
| Search        | Filter buses by From/To city                              |
| Book Ticket   | Book a seat (auto-waitlists if bus is full)               |
| My Bookings   | View all bookings, cancel with one click                  |
| Manage Buses  | Add/remove buses, export booking report                   |

---

## OOP Concepts Demonstrated

| Concept          | Where                                              |
|------------------|----------------------------------------------------|
| Encapsulation    | Private fields + getters/setters in all model classes |
| Inheritance      | `Bus extends Vehicle`                              |
| Polymorphism     | `Bookable` interface implemented by `Bus`          |
| Abstraction      | `Vehicle` abstract class, `Bookable` interface     |
| Generics         | `Pair<T,U>`, `calculateFare<T extends Number>`     |
| Collections      | `ArrayList<Bus>`, `HashMap<String, Booking>` etc.  |
| Multithreading   | `BookingThread`, `CancellationThread`, daemons     |
| Synchronization  | `synchronized bookSeat()`, `wait()/notify()`       |
| File Handling    | `ObjectOutputStream`, `FileWriter`, serialization  |
