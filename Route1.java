package routevision.route;

import routevision.common.DBConnection;
import java.sql.*;
import java.util.*;

public class RouteDAO {
    public void addRoute(String name, String start, String destination, String stops, String time) throws SQLException {
        String sql="INSERT INTO routes(route_name,start_point,destination,stops,schedule_time) VALUES(?,?,?,?,?)";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,name); p.setString(2,start); p.setString(3,destination); p.setString(4,stops); p.setString(5,time); p.executeUpdate();
        }
    }
    public List<String[]> getAllRoutes() throws SQLException {
        List<String[]> rows=new ArrayList<String[]>();
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("SELECT route_id,route_name,start_point,destination,stops,schedule_time FROM routes ORDER BY route_id"); ResultSet r=p.executeQuery()){
            while(r.next()) rows.add(new String[]{r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getString(6)});
        }
        return rows;
    }
    public void deleteRoute(int id) throws SQLException {
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("DELETE FROM routes WHERE route_id=?")){
            p.setInt(1,id); p.executeUpdate();
        }
    }
}
