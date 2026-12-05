package routevision.driver;
import routevision.common.DBConnection;
import java.sql.*;
import java.util.*;

public class DriverDAO {
    public void addDriver(String name,String phone,String license,int busId) throws SQLException {
        String sql="INSERT INTO drivers(name,phone,license_number,bus_id) VALUES(?,?,?,?)";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,name); p.setString(2,phone); p.setString(3,license);
            if(busId<=0) p.setNull(4,Types.INTEGER); else p.setInt(4,busId);
            p.executeUpdate();
        }
    }
    public List<String[]> getAllDrivers() throws SQLException {
        List<String[]> rows=new ArrayList<String[]>();
        String sql="SELECT driver_id,name,phone,license_number,COALESCE(bus_id,''),rating FROM drivers ORDER BY driver_id";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()){
        while(r.next()) rows.add(new String[]{r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getString(6)});
        }
        return rows;
    }
    public void deleteDriver(int id) throws SQLException {
      try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("DELETE FROM drivers WHERE driver_id=?")){
          p.setInt(1,id); p.executeUpdate();
        }
    }
}
