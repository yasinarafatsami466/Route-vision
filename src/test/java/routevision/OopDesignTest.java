package routevision;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import routevision.bus.Bus;
import routevision.route.Route;
import routevision.driver.Driver;
import routevision.common.DisplaySummaryService;
import routevision.security.DashboardPermission;
import routevision.security.PermissionFactory;

public class OopDesignTest {
    @Test
    public void transportEntitiesShareAbstractParentAndOverrideSummary() {
        List<String> summaries = new DisplaySummaryService().collectSummaries(Arrays.asList(
            new Bus(1, "RV-1", 40, 30, "Available", 1),
            new Route(1, "Campus", "Gate", "Campus", "Stop A", "8 AM"),
            new Driver(1, "Demo Driver", "010", "DL-1", 1, 4.5)
        ));
        assertEquals(3, summaries.size());
        assertTrue(summaries.get(0).contains("RV-1"));
        assertTrue(summaries.get(1).contains("Campus"));
        assertTrue(summaries.get(2).contains("Demo Driver"));
    }

    @Test
    public void permissionFactoryReturnsRoleSpecificPolymorphicPolicies() {
        DashboardPermission admin = PermissionFactory.forRole("ADMIN");
        DashboardPermission driver = PermissionFactory.forRole("DRIVER");
        DashboardPermission student = PermissionFactory.forRole("USER");
        assertTrue(admin.canManageFleet());
        assertTrue(driver.canUpdateTrip());
        assertTrue(student.canGiveFeedback());
    }
}
