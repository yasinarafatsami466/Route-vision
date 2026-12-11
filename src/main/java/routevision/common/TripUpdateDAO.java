package routevision.common;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;
import routevision.bus.Bus;

/** Saves and reads the latest manually submitted driver trip progress. */
public class TripUpdateDAO {
    public void updateStatus(int busId,String status,String note,String driverName) {
        if(status==null||status.trim().isEmpty()) throw new IllegalArgumentException("Select a trip status.");
        boolean busExists=false;
        for(Bus bus:AppData.getBusSnapshot()) if(bus.getBusId()==busId) busExists=true;
        if(!busExists) throw new IllegalArgumentException("Assigned bus was not found.");
        String time=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        AppData.saveTripUpdate(new TripUpdate(busId,status.trim(),note==null?"":note.trim(),driverName,time));
    }
    public List<String[]> getAllUpdates() {
        List<String[]> rows=new ArrayList<String[]>();
        List<Bus> buses=AppData.getBusSnapshot();
        for(TripUpdate update:AppData.getTripUpdateSnapshot()) {
            String number="Bus ID "+update.getBusId();
            for(Bus bus:buses) if(bus.getBusId()==update.getBusId()) number=bus.getBusNumber();
            rows.add(new String[]{number,update.getStatus(),update.getNote(),update.getUpdatedBy(),update.getUpdatedAt()});
        }
        return rows;
    }
    public TripUpdate getUpdateForBus(int busId) {
        for(TripUpdate update:AppData.getTripUpdateSnapshot()) if(update.getBusId()==busId) return update;
        return null;
    }
}
