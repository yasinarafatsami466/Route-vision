package routevision.common;

import java.io.*;
import java.util.*;
import routevision.user.User;
import routevision.bus.Bus;
import routevision.route.Route;
import routevision.driver.Driver;
import routevision.security.PasswordUtil;

/** Shared repository with local file persistence. All writes are synchronized. */
public final class AppData {
    private static final String DATA_DIRECTORY = System.getProperty("user.home") + File.separator + ".routevision";
    private static final File DATA_FILE = new File(DATA_DIRECTORY, "routevision-data.ser");
    public static final List<User> users = new ArrayList<User>();
    public static final Map<String, String> passwords = new HashMap<String, String>();
    public static final List<Bus> buses = new ArrayList<Bus>();
    public static final List<Route> routes = new ArrayList<Route>();
    public static final List<Driver> drivers = new ArrayList<Driver>();
    public static final List<String[]> feedback = new ArrayList<String[]>();
    public static final List<TripUpdate> tripUpdates = new ArrayList<TripUpdate>();
    public static int nextUserId = 4, nextBusId = 2, nextRouteId = 2, nextDriverId = 2, nextFeedbackId = 1;

    static {
        if (!loadFromFile()) {
            seedDemoData();
            persist();
        }
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            public void run() { persist(); }
        }, "routevision-save-on-exit"));
    }

    private AppData() { }

    private static void seedDemoData() {
        users.add(new User(1, "Route Vision Admin", "01700000000", "admin@routevision.com", "ADMIN"));
        passwords.put("admin@routevision.com", PasswordUtil.hash("admin123"));
        users.add(new User(2, "Demo Student", "01800000000", "student@routevision.com", "USER"));
        passwords.put("student@routevision.com", PasswordUtil.hash("student123"));
        users.add(new User(3, "Demo Driver", "01900000000", "driver@routevision.com", "DRIVER"));
        passwords.put("driver@routevision.com", PasswordUtil.hash("driver123"));
        routes.add(new Route(1, "Campus Route", "Main Gate", "DIU Campus", "Main Gate, Bus Stand", "08:00 AM"));
        buses.add(new Bus(1, "RV-101", 40, 35, "Available", 1));
        drivers.add(new Driver(1, "Demo Driver", "01900000000", "DL-1001", 1, 4.5));
    }

    private static boolean loadFromFile() {
        if (!DATA_FILE.isFile()) return false;
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(new FileInputStream(DATA_FILE)))) {
            StoreData data = (StoreData) in.readObject();
            users.addAll(data.users); passwords.putAll(data.passwords); buses.addAll(data.buses);
            routes.addAll(data.routes); drivers.addAll(data.drivers);
            for (String[] row : data.feedback) feedback.add(row.clone());
            tripUpdates.addAll(data.tripUpdates);
            nextUserId=data.nextUserId; nextBusId=data.nextBusId; nextRouteId=data.nextRouteId;
            nextDriverId=data.nextDriverId; nextFeedbackId=data.nextFeedbackId;
            return true;
        } catch (Exception ex) {
            System.err.println("Could not load Route Vision data: " + ex.getMessage());
            System.err.println("A fresh demo dataset will be created. Existing data file is left untouched.");
            users.clear(); passwords.clear(); buses.clear(); routes.clear(); drivers.clear(); feedback.clear(); tripUpdates.clear();
            return false;
        }
    }

    /** Saves a consistent snapshot using a temporary file before replacing the old file. */
    public static synchronized void persist() {
        File temp = new File(DATA_DIRECTORY, "routevision-data.tmp");
        try {
            File directory = new File(DATA_DIRECTORY);
            if (!directory.exists() && !directory.mkdirs()) throw new IOException("Cannot create data directory: " + directory);
            StoreData data = new StoreData();
            data.users.addAll(users); data.passwords.putAll(passwords); data.buses.addAll(buses);
            data.routes.addAll(routes); data.drivers.addAll(drivers);
            for (String[] row : feedback) data.feedback.add(row.clone());
            data.tripUpdates.addAll(tripUpdates);
            data.nextUserId=nextUserId; data.nextBusId=nextBusId; data.nextRouteId=nextRouteId;
            data.nextDriverId=nextDriverId; data.nextFeedbackId=nextFeedbackId;
            try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(temp)))) { out.writeObject(data); }
            try {
                java.nio.file.Files.move(temp.toPath(), DATA_FILE.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
                java.nio.file.Files.move(temp.toPath(), DATA_FILE.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            System.err.println("WARNING: Route Vision data could not be saved: " + ex.getMessage());
        }
    }

    private static final class StoreData implements Serializable {
        private static final long serialVersionUID = 1L;
        List<User> users=new ArrayList<User>(); Map<String,String> passwords=new HashMap<String,String>();
        List<Bus> buses=new ArrayList<Bus>(); List<Route> routes=new ArrayList<Route>(); List<Driver> drivers=new ArrayList<Driver>();
        List<String[]> feedback=new ArrayList<String[]>(); List<TripUpdate> tripUpdates=new ArrayList<TripUpdate>();
        int nextUserId=4,nextBusId=2,nextRouteId=2,nextDriverId=2,nextFeedbackId=1;
    }

    public static synchronized void saveTripUpdate(TripUpdate update) {
        for (int i=0; i<tripUpdates.size(); i++) if (tripUpdates.get(i).getBusId()==update.getBusId()) { tripUpdates.set(i, update); persist(); return; }
        tripUpdates.add(update); persist();
    }
    public static synchronized List<TripUpdate> getTripUpdateSnapshot() { return new ArrayList<TripUpdate>(tripUpdates); }
    public static synchronized List<Bus> getBusSnapshot() { return new ArrayList<Bus>(buses); }
    public static synchronized List<Route> getRouteSnapshot() { return new ArrayList<Route>(routes); }
    public static synchronized List<Driver> getDriverSnapshot() { return new ArrayList<Driver>(drivers); }
    public static synchronized List<User> getUserSnapshot() { return new ArrayList<User>(users); }
}
