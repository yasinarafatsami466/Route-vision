import routevision.user.User;
import routevision.user.UserDAO;
import routevision.driver.DriverDAO;
import routevision.bus.BusDAO;
import routevision.common.AppData;
import routevision.common.TripUpdateDAO;
import routevision.common.RouteVisionServer;
import routevision.common.RouteVisionClient;
import routevision.security.PasswordUtil;

/**
 * Dependency-free integration smoke test.
 * Run after compiling production classes; this is not a replacement for the JUnit suite.
 */
public class RouteVisionSmokeTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) throws Exception {
        UserDAO users = new UserDAO();
        check("ADMIN".equals(users.login("admin@routevision.com", "admin123").getRole()), "Admin login");
        check(users.login("admin@routevision.com", "incorrect") == null, "Reject incorrect password");

        String studentEmail = "smoke-" + System.nanoTime() + "@example.com";
        users.register("Smoke Student", "01711111111", studentEmail, "student1");
        check(users.login(studentEmail, "student1") != null, "Student registration/login");
        check(PasswordUtil.verify("admin123", AppData.passwords.get("admin@routevision.com")), "Stored password hash");

        new BusDAO().addBus("SMOKE-" + System.nanoTime(), 40, 25, "Available", 1);
        int busId = AppData.nextBusId - 1;
        String driverName = "Smoke Driver " + System.nanoTime();
        String driverEmail = "driver-" + System.nanoTime() + "@example.com";
        DriverDAO drivers = new DriverDAO();
        drivers.addDriver(driverName, "01722222222", "LIC-" + System.nanoTime(), busId, driverEmail, "driver1");
        User driverAccount = users.login(driverEmail, "driver1");
        check(driverAccount != null && "DRIVER".equals(driverAccount.getRole()), "Separate driver login");

        new TripUpdateDAO().updateStatus(busId, "On the Way", "Smoke test location", driverName);
        check(new TripUpdateDAO().getUpdateForBus(busId) != null, "Driver trip update");

        java.net.ServerSocket probe = new java.net.ServerSocket(0);
        int port = probe.getLocalPort();
        probe.close();
        RouteVisionServer server = new RouteVisionServer(port);
        try {
            server.start();
            String response = new RouteVisionClient().requestStatus("127.0.0.1", port);
            check(response.startsWith("OK|"), "TCP STATUS response");
        } finally {
            server.stop();
        }
        check(!server.isRunning(), "Socket server stops");

        System.out.println("PASS: login, registration, password hashing, driver account, trip update, TCP request and server shutdown.");
    }
}
