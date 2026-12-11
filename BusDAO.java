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
