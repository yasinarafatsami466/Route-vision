package routevision.common;

/** Abstract parent for the main transport records in Route Vision. */
public abstract class TransportEntity implements Displayable, java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;

    protected TransportEntity(int id) {
        if (id <= 0) throw new IllegalArgumentException("ID must be positive.");
        this.id = id;
    }

    public int getId() { return id; }

    @Override
    public abstract String getDisplaySummary();
}
