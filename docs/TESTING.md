# Route Vision Testing

## Test environment and status

| Check | Result | Notes |
|---|---|---|
| Compile all production Java sources | PASS | `javac -source 8 -target 8`; only toolchain deprecation/bootstrap warnings |
| Maven test execution | NOT RUN | Maven is not installed in the execution environment |
| JUnit test source | ADDED | Existing OOP design tests retained; functional tests added |
| GUI button-by-button manual test | NOT EXECUTED | Requires desktop GUI interaction |
| File persistence restart test | TO RUN LOCALLY | Register/update data, close app, reopen and verify records remain |
| Dependency-free integration smoke test | PASS | Executed: authentication, registration, password hashing, driver account, trip update, TCP request and server shutdown |
| JUnit test source | SYNTAX CHECKED | Compiled against temporary local JUnit API stubs only; this does not execute JUnit assertions |
| Socket client/server JUnit test | TEST SOURCE ADDED | Execute with `mvn test` on a Maven-enabled machine |
| Full end-to-end role test | NOT EXECUTED | Must be performed manually on desktop |

Do not report unexecuted tests as passed. Record actual test output and date after running them locally.

## Automated test cases added

`scripts/RouteVisionSmokeTest.java` is a dependency-free integration check. Run it using the README commands. It is a smoke test, not a substitute for JUnit or GUI manual testing. File persistence must additionally be checked by restarting the application.

`src/test/java/routevision/OopDesignTest.java`
- Confirms Bus, Route and Driver share the abstract transport parent and override summary behavior.
- Confirms role policy factory returns role-specific permission objects.

`src/test/java/routevision/RouteVisionFunctionalTest.java`
- Demo admin login succeeds; wrong password fails.
- Registration stores a salted password hash and validates login.
- Driver assignment and manual trip status update work.
- TCP client receives a response from a started server and the server stops.

## Manual test checklist

- [ ] Login with each demo role.
- [ ] Reject blank credentials and incorrect password.
- [ ] Register a valid student account.
- [ ] Reject malformed email, short password and duplicate email.
- [ ] Confirm Student cannot see Admin tools or Driver trip-update controls.
- [ ] Confirm Driver sees Update My Bus and cannot see Admin tools.
- [ ] Confirm Admin can add, edit and delete buses/routes/drivers.
- [ ] Confirm a route assigned to a bus cannot be deleted.
- [ ] Confirm a bus cannot be assigned to two drivers at the same time.
- [ ] Confirm driver can assign, reassign and unassign a bus through Admin.
- [ ] Confirm Driver can update only their assigned bus.
- [ ] Confirm Student sees latest manual bus status and message.
- [ ] Confirm feedback requires a message and a 1–5 rating.
- [ ] Start server, test TCP client, stop server.
- [ ] Confirm socket client action does not freeze the GUI.
- [ ] Close dashboard while server is running and confirm it shuts down.
- [ ] Confirm invalid inputs show readable error messages.
- [ ] Register a student, add/update a bus or route, submit feedback and update trip status; close the app normally and reopen it. Confirm all changes remain.
- [ ] Back up `~/.routevision/routevision-data.ser`, then verify that deleting/replacing the project ZIP does not delete this user data file.

## How to execute tests

From the project root, with Maven installed:

```bash
mvn test
```

For a reproducible submission, capture the real Maven output and add it to your report. If Maven cannot download JUnit because of network restrictions, report that limitation and do not mark the JUnit suite as passed.
