package routevision.user;

import routevision.common.AppData;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;
import routevision.security.PasswordUtil;

public class UserDAO {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    public User login(String email,String password) {
        if(email==null || password==null || email.trim().isEmpty() || password.isEmpty())
               throw new IllegalArgumentException("Enter both email and password.");
        synchronized(AppData.class) {
            for(User user:AppData.users) if(user.getEmail().equalsIgnoreCase(email.trim())
                && PasswordUtil.verify(password, AppData.passwords.get(user.getEmail().toLowerCase())))
                return user;
        }
        return null;
}
    public void register(String name,String phone,String email,String password) {
        if(blank(name)||blank(phone)||blank(email)||password==null||password.trim().isEmpty())
            throw new IllegalArgumentException("Please fill in all fields.");
        if(!EMAIL.matcher(email.trim()).matches()) throw new IllegalArgumentException("Enter a valid email address.");
        if(password.length()<6) throw new IllegalArgumentException("Password must contain at least 6 characters.");
