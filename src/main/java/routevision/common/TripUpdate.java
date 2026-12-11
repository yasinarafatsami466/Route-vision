package routevision.common;

/** Latest manual trip update submitted by a driver. */
public class TripUpdate implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private int busId;
    private String status, note, updatedBy, updatedAt;

    public TripUpdate(int busId, String status, String note, String updatedBy, String updatedAt) {
        this.busId = busId; this.status = status; this.note = note;
        this.updatedBy = updatedBy; this.updatedAt = updatedAt;
    }
    public int getBusId() { return busId; }
    public String getStatus() { return status; }
    public String getNote() { return note; }
    public String getUpdatedBy() { return updatedBy; }
    public String getUpdatedAt() { return updatedAt; }
}
