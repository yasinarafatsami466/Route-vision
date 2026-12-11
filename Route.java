package routevision.route;
import routevision.common.TransportEntity;
public class Route extends TransportEntity {
private final int routeId;
    private String routeName, startPoint, destination, stops, scheduleTime;
     public Route(int routeId, String routeName, String startPoint, String destination, String stops, String scheduleTime) {
        super(routeId);
        this.routeId = routeId;
        update(routeName, startPoint, destination, stops, scheduleTime);
    }


