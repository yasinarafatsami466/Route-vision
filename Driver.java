package routevision.driver;
import routevision.common.TransportEntity;
 Driver profile
public class Driver extends TransportEntity {
    private final int driverId;
 private String name, phone, licenseNumber;
    private int busId;
    private double rating;
public Driver(int driverId,String name,String phone,String licenseNumber,int busId,double rating){
        super(driverId); this.driverId=driverId;
        updateProfile(name, phone, licenseNumber);

 assignBus(busId);
        setRating(rating); 

 }
    public void updateProfile(String n, String p, String license) {
        if (blank(n) || blank(p) || blank(license)) throw new IllegalArgumentException("Driver name, phone and license are required.");
 name=n.trim(); phone=p.trim(); licenseNumber=license.trim();
    }

 private boolean blank(String s) { return s == null || s.trim().isEmpty(); }
    public int getDriverId(){return driverId;}
