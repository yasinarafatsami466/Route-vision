# CSE222 Route Vision — Project Report Outline

The supplied guideline PDF describes a 20-mark report with four 5-mark areas: Introduction (EP6), System Architecture (EP1), Implementation and Results (EP2), and Engineering Standards and Mapping (EP3). It also asks for class, sequence and activity UML diagrams, Java source structure, socket programs, concurrency analysis, ethics and CO/PO mapping.

> The guideline references a separate `Project Report Template [V1.0].docx`, but that DOCX was not included in the uploaded materials. This outline follows the headings and criteria visible in the supplied PDF; transfer it into the official DOCX template if your instructor provides it.

## Cover page
- Project title: Route Vision — Campus Transport Management System
- Course: CSE222 — Object Oriented Programming Lab
- Department of CSE
- Group number and group title: Group 1 — Route Vision
- Team lead and member names/IDs (fill with verified details)
- Submission date

## A. Introduction — EP6 (5 marks)
1. Background and problem statement: explain campus transport information challenges.
2. Project definition and objectives.
3. Stakeholders: students, drivers, transport/admin staff, university management.
4. Scope: account roles, bus/route directory, manual trip updates, feedback, admin fleet management.
5. Constraints: in-memory data, localhost socket demonstration, manual location reporting, no GPS, limited prototype scale.
6. Stakeholder requirements and role permissions.

## B. System Architecture — EP1 (5 marks)
1. Architecture overview and package structure.
2. UML Class Diagram.
3. UML Sequence Diagram(s): login/trip update and TCP status request.
4. UML Activity Diagram: role-based session.
5. OOP principles with actual class/method examples.
6. Access modifiers and encapsulation rules.
7. Collections and data flow.

## C. Implementation and Results — EP2 (5 marks)
1. Java Swing implementation and screenshots captured from the actual running application.
2. Authentication and role-based dashboard behavior.
3. Bus, route and driver operations.
4. Manual trip update workflow.
5. TCP client/server demonstration and protocol (`STATUS`).
6. Multithreading and synchronization design.
7. Exception handling and invalid-input recovery.
8. Unit and manual test cases with actual outcomes.
9. Concurrency/performance trade-off discussion.
10. Include only measurements actually collected.

## D. Engineering Standards and Mapping — EP3 (5 marks)
1. Ethical handling of user information and password hashing.
2. Data privacy, access permissions and limitations of demo credentials.
3. Socio-technical and operational impact.
4. Sustainability and maintainability considerations.
5. Trade-offs: data persistence vs simplicity; synchronization vs throughput; local TCP vs deployable networking.
6. CO/PO/EP mapping table.

| Project activity | Course Outcome (CO) | Program Outcome (PO) | Engineering attribute |
|---|---|---|---|
| OOP class design and UML | Fill from official course CO list | Fill from official program PO list | EP1 |
| Shared data, synchronization and TCP | Fill from official course CO list | Fill from official program PO list | EP2 |
| UML workflow and performance analysis | Fill from official course CO list | Fill from official program PO list | EP3 |
| Role and stakeholder requirements | Fill from official course CO list | Fill from official program PO list | EP6 |

Do not invent CO or PO identifiers; obtain the approved mapping from the instructor/course outline.

## Appendices
- Selected source-code excerpts (not the entire code pasted without explanation).
- Test-case table and actual output.
- Performance measurement table.
- Actual application screenshots.
- Team contribution statement.

## Demonstration plan (10 marks)
1. Start application and log in as Student.
2. Browse buses/routes/drivers, search route, view latest manual update, submit feedback.
3. Log out and log in as Driver; update assigned bus status and location note.
4. Log out and log in as Admin; add/edit/assign fleet records and view ratings.
5. Start TCP server, run client status request, stop server.
6. Show invalid input recovery.

## Viva/follow-up preparation (10 marks)
Explain the selected OOP examples, UML interactions, synchronization scope, socket protocol, exception handling, data-storage limitations and performance trade-offs.
