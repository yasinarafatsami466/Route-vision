package routevision.driver;

import routevision.common.AppData;
import routevision.bus.Bus;
import routevision.user.User;
import routevision.security.PasswordUtil;
import java.util.regex.Pattern;
import java.util.ArrayList;
import java.util.List;

public class DriverDAO {
    public void addDriver(String name,String phone,String license,int busId) {
 synchronized(AppData.class) {
            validateBus(busId); ensureBusNotAssigned(busId,0);
AppData.drivers.add(new Driver(AppData.nextDriverId++,name,phone,license,busId,0.0));
            AppData.persist();
    } 
       }    
public void addDriver(String name,String phone,String license,int busId,String email,String password) {
        synchronized(AppData.class) {
validateBus(busId); ensureBusNotAssigned(busId,0);
            if(email==null || !Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matcher(email.trim()).matches())
  throw new IllegalArgumentException("Enter a valid driver email address.");
            if(password==null || password.length()<6) throw new IllegalArgumentException("Driver password must contain at least 6 characters.");
            for(User u:AppData.users) if(u.getEmail().equalsIgnoreCase(email.trim()))
                throw new IllegalArgumentException("This email is already registered.");
            Driver driver=new Driver(AppData.nextDriverId++,name,phone,license,busId,0.0);
            AppData.drivers.add(driver);
 User account=new User(AppData.nextUserId++,name.trim(),phone.trim(),email.trim(),"DRIVER");
            AppData.users.add(account);
 AppData.passwords.put(email.trim().toLowerCase(),PasswordUtil.hash(password));
            AppData.persist();
        }
    }
 public void assignDriver(int driverId,int busId) {
        synchronized(AppData.class) {
 Driver driver=find(driverId); if(driver==null) throw new IllegalArgumentException("Driver not found.");
            validateBus(busId); ensureBusNotAssigned(busId,driverId);
            driver.assignBus(busId);
 AppData.persist();
        }
    }
 public void updateDriver(int id,String name,String phone,String license) {
        synchronized(AppData.class) {
 Driver driver=find(id); if(driver==null) throw new IllegalArgumentException("Driver not found.");
            String oldName=driver.getName();
            driver.updateProfile(name,phone,license);
 for(User account:AppData.users) if("DRIVER".equals(account.getRole()) && account.getName().equalsIgnoreCase(oldName))
                account.updateProfile(name,phone);
 AppData.persist();
        }
    }

public List<String[]> getAllDrivers() {
        synchronized(AppData.class) {
 List<String[]> rows=new ArrayList<String[]>();
            for(Driver d:AppData.drivers) rows.add(new String[]{String.valueOf(d.getDriverId()),d.getName(),d.getPhone(),d.getLicenseNumber(),d.getBusId()<=0?"":String.valueOf(d.getBusId()),String.valueOf(d.getRating())});
return rows;
        }
    }
 public void deleteDriver(int id) {
        synchronized(AppData.class) {
for(int i=0;i<AppData.drivers.size();i++) if(AppData.drivers.get(i).getDriverId()==id) {
                String driverName=AppData.drivers.get(i).getName();
 AppData.drivers.remove(i);
                for(int u=AppData.users.size()-1;u>=0;u--) {
                    User account=AppData.users.get(u);
if("DRIVER".equals(account.getRole()) && account.getName().equalsIgnoreCase(driverName)) {
                        AppData.passwords.remove(account.getEmail().toLowerCase());
 AppData.users.remove(u);
                    }
                }
 AppData.persist();
                return;
             }
        }
    }


  public Driver findByName(String name) {
        synchronized(AppData.class) { for(Driver d:AppData.drivers) if(d.getName().equalsIgnoreCase(name)) return d; }
return null;
    }
 private Driver find(int id) { for(Driver d:AppData.drivers) if(d.getDriverId()==id) return d; return null; }
    private void validateBus(int id) {
 if(id<0) throw new IllegalArgumentException("Bus ID cannot be negative.");
        if(id>0) { boolean found=false; for(Bus b:AppData.buses) if(b.getBusId()==id) found=true;
if(!found) throw new IllegalArgumentException("Bus not found."); }
    }

 private void ensureBusNotAssigned(int busId,int currentDriverId) {
        if(busId==0) return;
 for(Driver d:AppData.drivers) if(d.getBusId()==busId && d.getDriverId()!=currentDriverId)
            throw new IllegalArgumentException("This bus is already assigned to another driver. Reassign it first.");
   }
}
