package business.dao;

import utils.DataConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {
    private DataConnection db = DataConnection.getInstance();

    // tạo đơn hàng mới
    public int createOrder(int userId, int tableId) {
        String sql = "INSERT INTO orders (user_id, table_id, status) VALUES (?, ?, 'ACTIVE')";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, userId);
            ps.setInt(2, tableId);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // thêm chi tiết đơn hàng
    public boolean addOrderDetail(int orderId, int menuItemId, int quantity, double price) {
        String sql = "INSERT INTO order_items (order_id, menu_item_id, quantity, status) " +
                "VALUES (?, ?, ?, 'PENDING')";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.setInt(2, menuItemId);
            ps.setInt(3, quantity);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // lấy chi tiết đơn hàng với trạng thái
    public List<Object[]> getOrderDetailsWithStatus(int orderId) {
        List<Object[]> details = new ArrayList<>();
        String sql = "SELECT oi.order_items_id, m.name, oi.quantity, m.price, oi.status " +
                "FROM order_items oi " +
                "JOIN menu_items m ON oi.menu_item_id = m.menu_item_id " +
                "WHERE oi.order_id = ? " +
                "ORDER BY oi.order_items_id";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] detail = new Object[5];
                detail[0] = rs.getInt("order_items_id");
                detail[1] = rs.getString("name");
                detail[2] = rs.getInt("quantity");
                detail[3] = rs.getDouble("price");
                detail[4] = rs.getString("status");
                details.add(detail);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return details;
    }
    // Hủy món
    public boolean cancelOrderItem(int orderItemId) {
        String sql = "UPDATE order_items SET status = 'CANCELLED' WHERE order_items_id = ? AND status = 'PENDING'";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderItemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}