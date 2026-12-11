package routevision.bus;
import routevision.common.AppData;
import routevision.route.Route;
import java.util.ArrayList;
import java.util.List;
public class BusDAO {
    public void addBus(String number, int capacity, int seats, String status, int routeId) {
                synchronized (AppData.class) {
            validateRoute(routeId);
            AppData.buses.add(new Bus(AppData.nextBusId++, number, capacity, seats, status, routeId));
                     AppData.persist();
        }
    }
    public void updateBus(int id, String number, int capacity, int seats, String status, int routeId) {
        synchronized (AppData.class) {
            validateRoute(routeId);
             Bus bus=find(id); if(bus==null) throw new IllegalArgumentException("Bus not found.");
            bus.update(number,capacity,seats,status,routeId);
            AppData.persist();
        }
    }
public List<String[]> getAllBuses() {
        synchronized (AppData.class) {
            List<String[]> rows=new ArrayList<String[]>();
            for(Bus b:AppData.buses) rows.add(new String[]{String.valueOf(b.getBusId()),b.getBusNumber(),String.valueOf(b.getCapacity()),String.valueOf(b.getAvailableSeats()),b.getStatus(),b.getRouteId()<=0?"":String.valueOf(b.getRouteId())});
            return rows;
             }
    }
    public void deleteBus(int id) {
        synchronized (AppData.class) {
            for (int i=0;i<AppData.buses.size();i++) if(AppData.buses.get(i).getBusId()==id) {
                AppData.buses.remove(i);
                for (routevision.driver.Driver d:AppData.drivers) if(d.getBusId()==id) d.assignBus(0);
                AppData.persist();
                return;
                 }
        }
             }
    public List<String[]> searchByRoute(String route) {
        String q=route==null?"":route.trim().toLowerCase();
        List<String[]> rows=new ArrayList<String[]>();
        synchronized (AppData.class) {
            
            for(Bus b:AppData.buses) for(Route r:AppData.routes)
                if(b.getRouteId()==r.getRouteId() && r.getRouteName().toLowerCase().contains(q))
                    rows.add(new String[]{b.getBusNumber(),String.valueOf(b.getAvailableSeats()),b.getStatus(),r.getRouteName()});
        }
        return rows;
 }
    private Bus find(int id) { for(Bus b:AppData.buses) if(b.getBusId()==id) return b; return null; }
    private void validateRoute(int routeId) {
        if(routeId<0) throw new IllegalArgumentException("Route ID cannot be negative.");
        if(routeId>0) { boolean found=false; for(Route r:AppData.routes) if(r.getRouteId()==routeId) found=true;
            if(!found) throw new IllegalArgumentException("Selected route does not exist."); }
    }
}
