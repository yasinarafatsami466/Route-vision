# Route Vision Viva Notes

## Short project explanation

Route Vision is a Java Swing campus transportation prototype. It has Admin, Student and Driver roles. Students can browse buses/routes and see the latest manually reported trip update. Drivers update their assigned bus status. Admin manages buses, routes, drivers and assignments. A small TCP socket example demonstrates a client requesting server status.

## OOP questions to prepare

- **Encapsulation:** Model fields are private; validation occurs in constructors/update methods.
- **Inheritance:** Bus, Route and Driver extend the abstract TransportEntity class.
- **Abstraction:** TransportEntity provides common ID behavior and requires subclasses to implement getDisplaySummary().
- **Interface:** Displayable and DashboardPermission define contracts.
- **Polymorphism:** DisplaySummaryService accepts Displayable references; DashboardFrame works with DashboardPermission returned by PermissionFactory.
- **Overriding:** Each transport model implements getDisplaySummary().
- **Constructor:** Initializes a valid model and its parent state.

## Concurrency/networking questions

- The socket listener runs on a separate thread.
- Each accepted client is handled by an ExecutorService worker.
- The Swing client request runs in SwingWorker, not on the Event Dispatch Thread.
- AppData methods synchronize trip-update writes and snapshot reads; DAO operations synchronize shared list changes.
- The server supports a simple text command `STATUS` over TCP.
- The server binds to localhost and is intended only as a classroom demonstration.

## Honest limitations to explain

- Data is in memory and resets when the program closes.
- The location is manually entered by a driver; there is no GPS integration.
- The socket protocol supports only STATUS.
- Demo credentials are included for evaluation and are not production credentials.
- Performance figures must be measured by the student; the included worksheet contains no fabricated values.
