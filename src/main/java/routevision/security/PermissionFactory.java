package routevision.security;

/** Selects a role policy; unknown roles are rejected rather than granted student access. */
public final class PermissionFactory {
    private PermissionFactory() { }
    public static DashboardPermission forRole(String role) {
        if ("ADMIN".equalsIgnoreCase(role)) return new AdminPermission();
        if ("DRIVER".equalsIgnoreCase(role)) return new DriverPermission();
        if ("USER".equalsIgnoreCase(role) || "STUDENT".equalsIgnoreCase(role)) return new StudentPermission();
        throw new IllegalArgumentException("Unknown account role: " + role);
    }
}
