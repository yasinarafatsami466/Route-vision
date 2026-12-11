package routevision.security;
public class DriverPermission implements DashboardPermission {
    public boolean canManageFleet() { return false; }
    public boolean canUpdateTrip() { return true; }
    public boolean canGiveFeedback() { return false; }
}
