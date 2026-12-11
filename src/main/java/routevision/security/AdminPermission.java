package routevision.security;
public class AdminPermission implements DashboardPermission {
    public boolean canManageFleet() { return true; }
    public boolean canUpdateTrip() { return false; }
    public boolean canGiveFeedback() { return false; }
}
