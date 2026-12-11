package routevision.security;

/** Interface defining actions allowed for each account role. */
public interface DashboardPermission {
    boolean canManageFleet();
    boolean canUpdateTrip();
    boolean canGiveFeedback();
}
