
package routevision.driver;

import routevision.common.TransportEntity;

public class Driver extends TransportEntity {

    private final int driverId;
    private String name, phone, licenseNumber;
    private int busId;
    private double rating;

    public Driver(int driverId, String name, String phone,
                  String licenseNumber, int busId, double rating) {

        super(driverId);
        this.driverId = driverId;

        updateProfile(name, phone, licenseNumber);
        assignBus(busId);
        setRating(rating);
    }

    public void updateProfile(String n, String p, String license) {
        if (blank(n) || blank(p) || blank(license)) {
            throw new IllegalArgumentException(
                "Driver name, phone and license are required."
            );
        }

        name = n.trim();
        phone = p.trim();
        licenseNumber = license.trim();
    }

    private boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public int getDriverId() {
        return driverId;
    }

    @Override
    public String getDisplaySummary() {
        return name + " (Bus ID: " + busId + ")";
    }

    public void assignBus(int newBusId) {
        if (newBusId < 0) {
            throw new IllegalArgumentException(
                "Bus ID cannot be negative."
            );
        }

        this.busId = newBusId;
    }

    private void setRating(double value) {
        if (value < 0 || value > 5) {
            throw new IllegalArgumentException(
                "Rating must be between 0 and 5."
            );
        }

        rating = value;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public int getBusId() {
        return busId;
    }

    public double getRating() {
        return rating;
    }
}
