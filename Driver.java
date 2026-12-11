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
