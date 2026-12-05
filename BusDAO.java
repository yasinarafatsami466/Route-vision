package routevision.bus;

import routevision.common.DBConnection;
import java.sql.*;
import java.util.*;

public class BusDAO {
    public void addBus(String number, int capacity, int seats, String status, int routeId) throws SQLException {
        String sql = "INSERT INTO buses(bus_number,capacity,available_seats,status,route_id) VALUES(?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, number); p.setInt(2, capacity); p.setInt(3, seats); p.setString(4, status);
            if (routeId <= 0) p.setNull(5, Types.INTEGER); else p.setInt(5, routeId);
            p.executeUpdate();
        }
    }
    public List<String[]> getAllBuses() throws SQLException {
        List<String[]> rows = new ArrayList<String[]>();
        String sql = "SELECT bus_id,bus_number,capacity,available_seats,status,COALESCE(route_id,'') FROM buses ORDER BY bus_id";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            while (r.next()) rows.add(new String[]{r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5),r.getString(6)});
        }
        return rows;
    }
    public void deleteBus(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement("DELETE FROM buses WHERE bus_id=?")) {
            p.setInt(1,id); p.executeUpdate();
        }
    }
    public List<String[]> searchByRoute(String route) throws SQLException {
        List<String[]> rows = new ArrayList<String[]>();
        String sql = "SELECT b.bus_number,b.available_seats,b.status,r.route_name FROM buses b LEFT JOIN routes r ON b.route_id=r.route_id WHERE r.route_name LIKE ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, "%" + route + "%");
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) rows.add(new String[]{rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4)});
            }
        }
        return rows;
    }
}
