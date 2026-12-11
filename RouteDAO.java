package routevision.route;
import routevision.common.AppData;
import java.util.ArrayList;
import java.util.List;
public class RouteDAO {
    public void addRoute(String name,String start,String destination,String stops,String time) {
        synchronized(AppData.class) { AppData.routes.add(new Route(AppData.nextRouteId++,name,start,destination,stops,time)); AppData.persist(); }
    }
