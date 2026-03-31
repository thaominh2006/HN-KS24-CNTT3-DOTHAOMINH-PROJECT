package presentation;

import business.entity.User;
import utils.DataConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ChefMenu {
    private static Scanner sc = new Scanner(System.in);
    private static DataConnection db = DataConnection.getInstance();

    public static void showMenu(User chef) {
        System.out.println("\n========================================");
        System.out.println("     HỆ THỐNG QUẢN LÝ NHÀ HÀNG");
        System.out.println("========================================");
        System.out.println("Xin chào Đầu bếp: " + chef.getFullName());

        while (true) {
            showChefMenu();
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số!");
                continue;
            }
            switch (choice) {
                case 1:
                    viewOrders();
                    break;
                case 2:
                    updateOrderStatus();
                    break;
                case 3:
                    System.out.println("Đăng xuất thành công!");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ! Vui lòng chọn 1-3.");
            }
        }
    }

    private static void showChefMenu() {
        System.out.println("\n============= MENU ĐẦU BẾP =============");
        System.out.println("1. Xem danh sách món cần nấu");
        System.out.println("2. Cập nhật trạng thái món");
        System.out.println("3. Đăng xuất");
        System.out.println("========================================");
        System.out.print("Chọn: ");
    }

    private static void viewOrders() {
        List<Object[]> orders = getPendingOrders();
        System.out.println("\n==================== DANH SÁCH MÓN CẦN NẤU ====================");
        if (orders.isEmpty()) {
            System.out.println("Hiện không có món nào cần xử lý!");
            System.out.println("\nNhấn Enter để quay lại...");
            sc.nextLine();
            return;
        }

        System.out.printf("%-5s | %-5s | %-30s | %-10s | %-15s\n",
                "ID", "Bàn", "Tên món", "Số lượng", "Trạng thái");
        System.out.println("=================================================================");

        for (Object[] order : orders) {
            int orderItemId = (int) order[0];
            int tableNumber = (int) order[1];
            String itemName = (String) order[2];
            int quantity = (int) order[3];
            String status = (String) order[4];

            String statusText = "";
            switch (status) {
                case "PENDING":
                    statusText = "Chờ xử lý";
                    break;
                case "COOKING":
                    statusText = "Đang nấu";
                    break;
                case "READY":
                    statusText = "Đã xong";
                    break;
                default:
                    statusText = status;
            }

            System.out.printf("%-5d | %-5d | %-30s | %-10d | %-15s\n",
                    orderItemId, tableNumber, itemName, quantity, statusText);
        }
        System.out.println("=================================================================");
        System.out.println("\nNhấn Enter để quay lại...");
        sc.nextLine();
    }

    private static void updateOrderStatus() {
        while (true) {
            List<Object[]> orders = getPendingOrders();

            if (orders.isEmpty()) {
                System.out.println("\nHiện không có món nào cần xử lý!");
                System.out.println("Nhấn Enter để quay lại...");
                sc.nextLine();
                return;
            }

            System.out.println("\n==================== DANH SÁCH MÓN CẦN XỬ LÝ ====================");
            System.out.printf("%-5s | %-5s | %-30s | %-10s | %-15s\n",
                    "ID", "Bàn", "Tên món", "Số lượng", "Trạng thái");
            System.out.println("===================================================================");

            for (Object[] order : orders) {
                int orderItemId = (int) order[0];
                int tableNumber = (int) order[1];
                String itemName = (String) order[2];
                int quantity = (int) order[3];
                String status = (String) order[4];

                String statusText = status.equals("PENDING") ? "Chờ xử lý" : "Đang nấu";
                System.out.printf("%-5d | %-5d | %-30s | %-10d | %-15s\n",
                        orderItemId, tableNumber, itemName, quantity, statusText);
            }
            System.out.println("===================================================================");

            System.out.print("\nNhập ID món cần cập nhật (0 để quay lại): ");
            int orderItemId;
            try {
                orderItemId = Integer.parseInt(sc.nextLine());
                if (orderItemId == 0) {
                    return;
                }
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số!");
                continue;
            }

            Object[] currentOrder = getOrderItemById(orderItemId);
            if (currentOrder == null) {
                System.out.println("Không tìm thấy món với ID = " + orderItemId);
                continue;
            }

            String currentStatus = (String) currentOrder[4];
            String itemName = (String) currentOrder[2];

            System.out.println("\n--- THÔNG TIN MÓN CẦN CẬP NHẬT ---");
            System.out.println("ID: " + orderItemId);
            System.out.println("Tên món: " + itemName);
            System.out.println("Trạng thái hiện tại: " + (currentStatus.equals("PENDING") ? "Chờ xử lý" : "Đang nấu"));

            String nextStatus = getNextStatus(currentStatus);
            if (nextStatus == null) {
                System.out.println("Món đã hoàn thành, không thể cập nhật thêm!");
                System.out.println("Nhấn Enter để tiếp tục...");
                sc.nextLine();
                continue;
            }

            System.out.println("\nChọn trạng thái mới:");
            System.out.println("1. " + (nextStatus.equals("COOKING") ? "Đang nấu" : "Đã xong"));
            System.out.println("2. Quay lại");

            System.out.print("Chọn: ");
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
                if (choice == 2) {
                    continue;
                } else if (choice == 1) {
                    if (updateOrderItemStatus(orderItemId, nextStatus)) {
                        System.out.println("\nĐã cập nhật trạng thái món \"" + itemName + "\" thành " +
                                (nextStatus.equals("COOKING") ? "Đang nấu" : "Đã xong") + "!");
                    } else {
                        System.out.println("Cập nhật thất bại!");
                    }
                } else {
                    System.out.println("Lựa chọn không hợp lệ!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số!");
            }

            System.out.println("\nNhấn Enter để tiếp tục...");
            sc.nextLine();
        }
    }

    private static List<Object[]> getPendingOrders() {
        List<Object[]> orders = new ArrayList<>();
        String sql = "SELECT oi.order_items_id, t.table_number, m.name, oi.quantity, oi.status " +
                "FROM order_items oi " +
                "JOIN orders o ON oi.order_id = o.order_id " +
                "JOIN tables t ON o.table_id = t.table_id " +
                "JOIN menu_items m ON oi.menu_item_id = m.menu_item_id " +
                "WHERE oi.status IN ('PENDING', 'COOKING') " +
                "ORDER BY FIELD(oi.status, 'PENDING', 'COOKING'), oi.order_items_id";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] order = new Object[5];
                order[0] = rs.getInt("order_items_id");
                order[1] = rs.getInt("table_number");
                order[2] = rs.getString("name");
                order[3] = rs.getInt("quantity");
                order[4] = rs.getString("status");
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    private static Object[] getOrderItemById(int orderItemId) {
        String sql = "SELECT oi.order_items_id, t.table_number, m.name, oi.quantity, oi.status " +
                "FROM order_items oi " +
                "JOIN orders o ON oi.order_id = o.order_id " +
                "JOIN tables t ON o.table_id = t.table_id " +
                "JOIN menu_items m ON oi.menu_item_id = m.menu_item_id " +
                "WHERE oi.order_items_id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderItemId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Object[] order = new Object[5];
                order[0] = rs.getInt("order_items_id");
                order[1] = rs.getInt("table_number");
                order[2] = rs.getString("name");
                order[3] = rs.getInt("quantity");
                order[4] = rs.getString("status");
                return order;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private static boolean updateOrderItemStatus(int orderItemId, String status) {
        String sql = "UPDATE order_items SET status = ? WHERE order_items_id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, orderItemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static String getNextStatus(String currentStatus) {
        switch (currentStatus) {
            case "PENDING":
                return "COOKING";
            case "COOKING":
                return "READY";
            case "READY":
                return "SERVED";
            default:
                return null;
        }
    }
}