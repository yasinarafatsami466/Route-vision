package routevision.driver;

public class Driver {
    private int driverId, busId;
    private String name, phone, licenseNumber;
    private double rating;
    public Driver(int driverId,String name,String phone,String licenseNumber,int busId,double rating){
        this.driverId=driverId; this.name=name; this.phone=phone; this.licenseNumber=licenseNumber; this.busId=busId; this.rating=rating;
    }
    public int getDriverId(){return driverId;}
    public String getName(){return name;}
    public String getPhone(){return phone;}
    public String getLicenseNumber(){return licenseNumber;}
    public int getBusId(){return busId;}
    public double getRating(){return rating;}
}
