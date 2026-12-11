package routevision.route;
import routevision.common.AppData;
import java.util.ArrayList;
import java.util.List;
public class RouteDAO {
    public void addRoute(String name,String start,String destination,String stops,String time) {
        synchronized(AppData.class) { AppData.routes.add(new Route(AppData.nextRouteId++,name,start,destination,stops,time)); AppData.persist(); }
    }
    public void updateRoute(int id,String name,String start,String destination,String stops,String time) {
        synchronized(AppData.class) {
            Route route=find(id); if(route==null) throw new IllegalArgumentException("Route not found.");
            route.update(name,start,destination,stops,time); AppData.persist();
        }
    }
public List<String[]> getAllRoutes() {
        synchronized(AppData.class) {
            List<String[]> rows=new ArrayList<String[]>();
            for(Route r:AppData.routes) rows.add(new String[]{String.valueOf(r.getRouteId()),r.getRouteName(),r.getStartPoint(),r.getDestination(),r.getStops(),r.getScheduleTime()});
            return rows;
        }
    }
 public void deleteRoute(int id) {
        synchronized(AppData.class) {
            for(routevision.bus.Bus b:AppData.buses) if(b.getRouteId()==id) throw new IllegalArgumentException("Cannot delete a route assigned to a bus.");
            for(int i=0;i<AppData.routes.size();i++) if(AppData.routes.get(i).getRouteId()==id){AppData.routes.remove(i); AppData.persist(); return;}
        }
    }
    private Route find(int id) { for(Route r:AppData.routes) if(r.getRouteId()==id) return r; return null; }
}
