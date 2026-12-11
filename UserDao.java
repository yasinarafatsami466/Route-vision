package routevision.user;

import routevision.common.AppData;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;
import routevision.security.PasswordUtil;

/** Authentication, registration and feedback operations for the local file-backed store. */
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
        synchronized(AppData.class) {
            for(User user:AppData.users) if(user.getEmail().equalsIgnoreCase(email.trim()))
                throw new IllegalArgumentException("This email is already registered.");
            User user=new User(AppData.nextUserId++,name.trim(),phone.trim(),email.trim(),"USER");
            AppData.users.add(user); AppData.passwords.put(email.trim().toLowerCase(),PasswordUtil.hash(password));
            AppData.persist();
        }
    }
    public void giveFeedback(int userId,String message,int rating) {
        if(blank(message)) throw new IllegalArgumentException("Feedback message cannot be empty.");
        if(rating<1||rating>5) throw new IllegalArgumentException("Rating must be between 1 and 5.");
        synchronized(AppData.class) {
            String name="Unknown User";
            for(User user:AppData.users) if(user.getUserId()==userId) name=user.getName();
            String date=new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
            AppData.feedback.add(new String[]{String.valueOf(AppData.nextFeedbackId++),name,message.trim(),String.valueOf(rating),date});
            AppData.persist();
        }
    }
    /** Backward-compatible overload for existing callers. */
    public void giveFeedback(int userId,String message) { giveFeedback(userId,message,5); }
    private boolean blank(String s) { return s==null||s.trim().isEmpty(); }
}

