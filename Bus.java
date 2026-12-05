package routevision.bus;

public class Bus {
    private int busId, capacity, availableSeats, routeId;
    private String busNumber, status;

    public Bus(int busId, String busNumber, int capacity, int availableSeats, String status, int routeId) {
        this.busId = busId; this.busNumber = busNumber; this.capacity = capacity;
        this.availableSeats = availableSeats; this.status = status; this.routeId = routeId;
    }
    public int getBusId() { return busId; }
    public String getBusNumber() { return busNumber; }
    public int getCapacity() { return capacity; }
    public int getAvailableSeats() { return availableSeats; }
    public String getStatus() { return status; }
    public int getRouteId() { return routeId; }
}
