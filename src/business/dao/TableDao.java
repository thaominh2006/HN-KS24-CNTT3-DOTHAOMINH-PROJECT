package business.dao;

import business.entity.Table;
import utils.DataConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class TableDao {
    private DataConnection db = DataConnection.getInstance();

    public List<Table> getAllTables() {
        List<Table> list = new ArrayList<>();
        String sql = "SELECT * FROM tables ORDER BY table_id";

        try (Connection conn = db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Table t = new Table();
                t.setTableId(rs.getInt("table_id"));
                t.setTableNumber(rs.getInt("table_number"));
                t.setCapacity(rs.getInt("capacity"));
                t.setStatus(rs.getString("status"));
                list.add(t);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lấy danh sách bàn trống
    public List<Table> getAvailableTables() {
        List<Table> list = new ArrayList<>();
        String sql = "SELECT * FROM tables WHERE status = 'AVAILABLE' ORDER BY table_id";

        try (Connection conn = db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Table t = new Table();
                t.setTableId(rs.getInt("table_id"));
                t.setTableNumber(rs.getInt("table_number"));
                t.setCapacity(rs.getInt("capacity"));
                t.setStatus(rs.getString("status"));
                list.add(t);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Cập nhật trạng thái bàn
    public boolean updateTableStatus(int tableId, String status) {
        String sql = "UPDATE tables SET status = ? WHERE table_id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, tableId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    // tìm kiếm theo id
    public Table findById(int id) {
        String sql = "SELECT * FROM tables WHERE table_id=?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Table t = new Table();
                t.setTableId(rs.getInt("table_id"));
                t.setTableNumber(rs.getInt("table_number"));
                t.setCapacity(rs.getInt("capacity"));
                t.setStatus(rs.getString("status"));
                return t;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    // thêm bàn
    public boolean addTable(Table t) {
        String sql = "INSERT INTO tables (table_number, capacity, status) VALUES (?, ?, ?)";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, t.getTableNumber());
            ps.setInt(2, t.getCapacity());
            ps.setString(3, t.getStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateTable(Table t) {
        String sql = "UPDATE tables SET table_number=?, capacity=?, status=? WHERE table_id=?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, t.getTableNumber());
            ps.setInt(2, t.getCapacity());
            ps.setString(3, t.getStatus());
            ps.setInt(4, t.getTableId());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteTable(int id) {
        String sql = "DELETE FROM tables WHERE table_id=?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
