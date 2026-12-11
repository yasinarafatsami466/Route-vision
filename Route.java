
package routevision.route;

import routevision.common.TransportEntity;

public class Route extends TransportEntity {

    private final int routeId;
    private String routeName, startPoint, destination, stops, scheduleTime;

    public Route(int routeId, String routeName, String startPoint,
                 String destination, String stops, String scheduleTime) {

        super(routeId);
        this.routeId = routeId;

        update(routeName, startPoint, destination, stops, scheduleTime);
    }

    public void update(String name, String start, String dest,
                       String routeStops, String time) {

        if (blank(name) || blank(start) || blank(dest)) {
            throw new IllegalArgumentException(
                "Route name, start and destination are required."
            );
        }

        routeName = name.trim();
        startPoint = start.trim();
        destination = dest.trim();
        stops = routeStops == null ? "" : routeStops.trim();
        scheduleTime = time == null ? "" : time.trim();
    }

    private boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public int getRouteId() {
        return routeId;
    }

    @Override
    public String getDisplaySummary() {
        return routeName + ": " + startPoint + " to " + destination;
    }

    public String getRouteName() {
        return routeName;
    }

    public String getStartPoint() {
        return startPoint;
    }

    public String getDestination() {
        return destination;
    }

    public String getStops() {
        return stops;
    }

    public String getScheduleTime() {
        return scheduleTime;
    }
}

