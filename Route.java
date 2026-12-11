package routevision.route;
public class Route {
    private int routeId;
    private String routeName,startPoint,destination,stops,scheduleTime;
    public Route(int routeId,String routeName,String startPoint,String destination,String stops,String scheduleTime) {
        this.routeId=routeId; 
        this.routeName=routeName; 
        this.startPoint=startPoint;
        this.destination=destination; 
        this.stops=stops;
        this.scheduleTime=scheduleTime;
    }
    public int getRouteId(){return routeId;}
    public String getRouteName(){return routeName;}
    public String getStartPoint(){return startPoint;}
    public String getDestination(){return destination;}
    public String getStops(){return stops;}
    public String getScheduleTime(){return scheduleTime;}
}
