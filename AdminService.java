package routevision.admin;

import routevision.common.DBConnection;
import java.sql.*;
import java.util.*;

public class AdminService {
    public List<String[]> getAllFeedback() throws SQLException {
        List<String[]> rows=new ArrayList<String[]>();
        String sql="SELECT f.feedback_id,u.name,f.message,f.created_at FROM feedback f JOIN users u ON f.user_id=u.user_id ORDER BY f.created_at DESC";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()){
            while(r.next()) rows.add(new String[]{r.getString(1),r.getString(2),r.getString(3),r.getString(4)});
        }
        return rows;
    }
    public void deleteFeedback(int id) throws SQLException {
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement("DELETE FROM feedback WHERE feedback_id=?")){
            p.setInt(1,id); p.executeUpdate();
        }
    }
}
