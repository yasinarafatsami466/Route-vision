# Route Vision UML Diagrams

These Mermaid diagrams describe the current source code and implemented flows. They are editable text diagrams; preview them in GitHub or a Mermaid-compatible editor.

## 1. Class diagram

```mermaid
classDiagram
    class Displayable {
      <<interface>>
      +getDisplaySummary() String
    }
    class TransportEntity {
      <<abstract>>
      -int id
      +getId() int
      +getDisplaySummary()* String
    }
    class Bus {
      -int busId
      -String busNumber
      -int capacity
      -int availableSeats
      -String status
      -int routeId
      +update(...)
      +getDisplaySummary() String
    }
    class Route {
      -int routeId
      -String routeName
      -String startPoint
      -String destination
      +update(...)
      +getDisplaySummary() String
    }
    class Driver {
      -int driverId
      -String name
      -String phone
      -String licenseNumber
      -int busId
      -double rating
      +assignBus(int)
      +getDisplaySummary() String
    }
    class DashboardPermission {
      <<interface>>
      +canManageFleet() boolean
      +canUpdateTrip() boolean
      +canGiveFeedback() boolean
    }
    class AdminPermission
    class DriverPermission
    class StudentPermission
    class PermissionFactory
    class DisplaySummaryService
    class User
    class UserDAO
    class AppData
    class TripUpdate
    class TripUpdateDAO
    class RouteVisionServer
    class RouteVisionClient

    Displayable <|.. TransportEntity
    TransportEntity <|-- Bus
    TransportEntity <|-- Route
    TransportEntity <|-- Driver
    DashboardPermission <|.. AdminPermission
    DashboardPermission <|.. DriverPermission
    DashboardPermission <|.. StudentPermission
    PermissionFactory ..> DashboardPermission
    DisplaySummaryService ..> Displayable
    UserDAO ..> User
    UserDAO ..> AppData
    TripUpdateDAO ..> AppData
    TripUpdateDAO ..> TripUpdate
    RouteVisionServer ..> AppData
    RouteVisionClient ..> RouteVisionServer
    AppData o-- User
    AppData o-- Bus
    AppData o-- Route
    AppData o-- Driver
    AppData o-- TripUpdate
```

## 2. Sequence diagram — Driver reports a trip update

```mermaid
sequenceDiagram
    actor Driver
    participant GUI as DashboardFrame
    participant DAO as DriverDAO
    participant TripDAO as TripUpdateDAO
    participant Data as AppData

    Driver->>GUI: Select Update My Bus
    GUI->>DAO: findByName(account name)
    DAO->>Data: Read driver snapshot
    Data-->>DAO: Driver profile
    DAO-->>GUI: Assigned driver
    GUI->>GUI: Resolve assigned bus and collect status/note
    Driver->>GUI: Confirm update
    GUI->>TripDAO: updateStatus(busId, status, note, driverName)
    TripDAO->>Data: Read bus snapshot
    Data-->>TripDAO: Verify bus exists
    TripDAO->>Data: saveTripUpdate(update) [synchronized]
    Data-->>TripDAO: Saved latest update
    TripDAO-->>GUI: Complete
    GUI-->>Driver: Show success message
```

## 3. Sequence diagram — TCP status request

```mermaid
sequenceDiagram
    actor Admin
    participant GUI as DashboardFrame
    participant Worker as SwingWorker
    participant Client as RouteVisionClient
    participant Server as RouteVisionServer
    participant Pool as ExecutorService

    Admin->>GUI: Test Socket Client
    GUI->>Worker: execute()
    Worker->>Client: requestStatus(127.0.0.1, 5050)
    Client->>Server: TCP connect + STATUS
    Server->>Pool: Submit client handler
    Pool->>Server: Read STATUS
    Server-->>Client: OK|...|Buses=...|Routes=...
    Client-->>Worker: Response string
    Worker-->>GUI: done()
    GUI-->>Admin: Display response dialog
```

## 4. Activity diagram — Role-based session

```mermaid
flowchart TD
    A([Start]) --> B[Open Login]
    B --> C[Enter email and password]
    C --> D{Credentials valid?}
    D -- No --> E[Show validation/error message]
    E --> B
    D -- Yes --> F{Account role}
    F -- Admin --> G[Admin dashboard]
    F -- Student --> H[Student dashboard]
    F -- Driver --> I[Driver dashboard]
    G --> J[Manage fleet, routes, drivers, feedback, TCP demo]
    H --> K[Browse buses/routes, search, view updates, feedback]
    I --> L[View assigned bus and submit manual trip update]
    J --> M[Logout or close]
    K --> M
    L --> M
    M --> N([End])
```

## Diagram scope notes

- No GPS tracking, map feed, remote database or live location stream is represented because those features are not present in the current source.
- The TCP demonstration supports the `STATUS` command only.
- Data is in-memory; UML does not imply persistence.
