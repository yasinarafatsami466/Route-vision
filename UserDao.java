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
