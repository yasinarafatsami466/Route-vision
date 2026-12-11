package routevision;

import org.junit.Test;
import static org.junit.Assert.*;
import routevision.user.User;
import routevision.user.UserDAO;
import routevision.driver.DriverDAO;
import routevision.bus.BusDAO;
import routevision.common.TripUpdateDAO;
import routevision.common.TripUpdate;
import routevision.common.RouteVisionServer;
import routevision.common.RouteVisionClient;
import routevision.common.AppData;

/** Focused functional tests for authentication, permissions, assignment, updates and TCP. */
public class RouteVisionFunctionalTest {
    @Test public void demoLoginAndInvalidLoginAreHandled() {
        UserDAO dao = new UserDAO();
        assertEquals("ADMIN", dao.login("admin@routevision.com","admin123").getRole());
        assertNull(dao.login("admin@routevision.com","wrong-password"));
    }

    @Test public void registrationValidatesAndStoresHashedPassword() {
        UserDAO dao = new UserDAO();
        String email = "test-" + System.nanoTime() + "@example.com";
        dao.register("Test Student","01711111111",email,"secret1");
        assertNotNull(dao.login(email,"secret1"));
        assertNull(dao.login(email,"wrong"));
        assertFalse("Password should be stored as a hash",
                "secret1".equals(AppData.passwords.get(email.toLowerCase())));
    }

    @Test public void driverAssignmentAndTripStatusWork() {
        BusDAO buses = new BusDAO();
        DriverDAO drivers = new DriverDAO();
        buses.addBus("TEST-" + System.nanoTime(),30,20,"Available",1);
        int busId = AppData.nextBusId - 1;
        String driverName = "Test Driver " + System.nanoTime();
        drivers.addDriver(driverName,"01722222222","TEST-LIC-" + System.nanoTime(),0);
        int driverId = AppData.nextDriverId - 1;
        drivers.assignDriver(driverId,busId);
        assertEquals(busId, drivers.findByName(driverName).getBusId());
        new TripUpdateDAO().updateStatus(busId,"On the Way","Test location","Test Driver");
        TripUpdate update = new TripUpdateDAO().getUpdateForBus(busId);
        assertNotNull(update);
        assertEquals("On the Way",update.getStatus());
        drivers.assignDriver(driverId,0);
    }


    @Test public void adminCanCreateDriverWithSeparateLogin() {
        String name = "New Driver " + System.nanoTime();
        String email = "driver-" + System.nanoTime() + "@example.com";
        new DriverDAO().addDriver(name,"01733333333","LIC-" + System.nanoTime(),0,email,"driver1");
        User account = new UserDAO().login(email,"driver1");
        assertNotNull(account);
        assertEquals("DRIVER",account.getRole());
        assertEquals(name,account.getName());
    }

    @Test public void socketServerRespondsAndStops() throws Exception {
        java.net.ServerSocket probe = new java.net.ServerSocket(0);
        int port = probe.getLocalPort(); probe.close();
        RouteVisionServer server = new RouteVisionServer(port);
        try {
            server.start();
            String response = new RouteVisionClient().requestStatus("127.0.0.1",port);
            assertTrue(response.startsWith("OK|Route Vision server is running"));
        } finally { server.stop(); }
        assertFalse(server.isRunning());
    }
}
