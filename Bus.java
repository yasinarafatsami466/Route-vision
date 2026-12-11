
package routevision.bus;

import routevision.common.TransportEntity;

public class Bus extends TransportEntity {

    private final int busId;
    private String busNumber;
    private int capacity, availableSeats, routeId;
    private String status;

    public Bus(int busId, String busNumber, int capacity,
               int availableSeats, String status, int routeId) {

        super(busId);

        setBusNumber(busNumber);
        setCapacityAndSeats(capacity, availableSeats);
        setStatus(status);
        setRouteId(routeId);

        this.busId = busId;
    }

    public int getBusId() {
        return busId;
    }

    @Override
    public String getDisplaySummary() {
        return busNumber + " - " + status;
    }

    public String getBusNumber() {
        return busNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public String getStatus() {
        return status;
    }

    public int getRouteId() {
        return routeId;
    }

    public void update(String number, int cap, int seats,
                       String newStatus, int newRouteId) {

        setBusNumber(number);
        setCapacityAndSeats(cap, seats);
        setStatus(newStatus);
        setRouteId(newRouteId);
    }

    private void setBusNumber(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Bus number is required.");
        }

        busNumber = value.trim();
    }

    private void setCapacityAndSeats(int cap, int seats) {
        if (cap <= 0 || seats < 0 || seats > cap) {
            throw new IllegalArgumentException(
                "Seats must be between 0 and capacity; capacity must be positive."
            );
        }

        capacity = cap;
        availableSeats = seats;
    }

    private void setStatus(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Bus status is required.");
        }

        status = value.trim();
    }

    private void setRouteId(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("Route ID cannot be negative.");
        }

        routeId = value;
    }
}
