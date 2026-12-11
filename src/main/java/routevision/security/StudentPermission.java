package routevision.security;
public class StudentPermission implements DashboardPermission {
    public boolean canManageFleet() { return false; }
    public boolean canUpdateTrip() { return false; }
    public boolean canGiveFeedback() { return true; }
}
