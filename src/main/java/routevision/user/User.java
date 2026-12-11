package routevision.user;

public class User implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private int userId;
    private String name;
    private String phone;
    private String email;
    private String role;

    public User(int userId, String name, String phone, String email, String role) {
        this.userId = userId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.role = role;
    }
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public void updateProfile(String newName, String newPhone) {
        if (newName == null || newName.trim().isEmpty() || newPhone == null || newPhone.trim().isEmpty())
            throw new IllegalArgumentException("Name and phone are required.");
        this.name = newName.trim();
        this.phone = newPhone.trim();
    }
}
