package presentation;

import business.dao.MenuItemDao;
import business.dao.TableDao;
import business.dao.OrderDao;
import business.entity.MenuItem;
import business.entity.Table;
import business.entity.User;
import java.util.List;
import java.util.Scanner;

public class CustomerMenu {
    private static Scanner sc = new Scanner(System.in);
    private static MenuItemDao menuDAO = new MenuItemDao();
    private static TableDao tableDAO = new TableDao();
    private static OrderDao orderDAO = new OrderDao();
    private static User currentCustomer;
    private static int currentOrderId = -1;
    private static int selectedTableId = -1;

    public static void showMenu(User customer) {
        currentCustomer = customer;
        System.out.println("\n========================================");
        System.out.println("     HỆ THỐNG QUẢN LÝ NHÀ HÀNG");
        System.out.println("========================================");
        System.out.println("Xin chào Khách hàng: " + customer.getFullName());

        while (true) {
            showCustomerMenu();
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số!");
                continue;
            }

            switch (choice) {
                case 1:
                    viewMenu();
                    break;
                case 2:
                    viewTables();
                    break;
                case 3:
                    selectTableAndOrder();
                    break;
                case 4:
                    addToOrder();
                    break;
                case 5:
                    viewOrderStatus();
                    break;
                case 6:
                    viewOrderedItems();
                    break;
                case 7:
                    cancelOrderItem();
                    break;
                case 8:
                    System.out.println("Đăng xuất thành công!");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ! Vui lòng chọn 1-8.");
            }
        }
    }

    private static void showCustomerMenu() {
        System.out.println("\n============= MENU KHÁCH HÀNG =============");
        System.out.println("1. Xem thực đơn");
        System.out.println("2. Xem danh sách bàn trống");
        System.out.println("3. Chọn bàn và gọi món");
        System.out.println("4. Gọi thêm món");
        System.out.println("5. Xem trạng thái món đã gọi");
        System.out.println("6. Xem lại món đã gọi");
        System.out.println("7. Hủy món đã gọi");
        System.out.println("8. Đăng xuất");
        System.out.println("===========================================");
        System.out.print("Chọn: ");
    }

    private static void cancelOrderItem() {
        if (currentOrderId == -1) {
            System.err.println("\nBạn chưa có đơn hàng nào!");
            return;
        }

        List<Object[]> orderDetails = orderDAO.getOrderDetailsWithStatus(currentOrderId);

        if (orderDetails.isEmpty()) {
            System.err.println("\nBạn chưa gọi món nào!");
            return;
        }

        System.out.println("\n==================== DANH SÁCH MÓN ĐÃ GỌI ====================");
        System.out.printf("%-3s | %-30s | %-10s | %-15s\n", "ID", "Tên món", "Số lượng", "Trạng thái");
        System.out.println("----------------------------------------------------------------");

        for (Object[] detail : orderDetails) {
            int id = (int) detail[0];
            String name = (String) detail[1];
            int quantity = (int) detail[2];
            String status = (String) detail[4];

            String statusText = "";
            switch (status) {
                case "PENDING": statusText = "Chờ xử lý"; break;
                case "COOKING": statusText = "Đang nấu"; break;
                case "READY": statusText = "Đã xong"; break;
                case "SERVED": statusText = "Đã phục vụ"; break;
                case "CANCELLED": statusText = "Đã hủy"; break;
                default: statusText = status;
            }

            System.out.printf("%-3d | %-30s | %-10d | %-15s\n", id, name, quantity, statusText);
        }
        System.out.println("================================================================");

        System.out.print("\nNhập ID món muốn hủy (0 để quay lại): ");
        int orderItemId;
        try {
            orderItemId = Integer.parseInt(sc.nextLine());
            if (orderItemId == 0) {
                return;
            }
        } catch (NumberFormatException e) {
            System.err.println("Vui lòng nhập số!");
            return;
        }

        // Tìm món theo ID
        Object[] targetItem = null;
        for (Object[] detail : orderDetails) {
            if ((int) detail[0] == orderItemId) {
                targetItem = detail;
                break;
            }
        }

        if (targetItem == null) {
            System.err.println("Không tìm thấy món với ID = " + orderItemId);
            return;
        }

        String status = (String) targetItem[4];
        String name = (String) targetItem[1];

        // Chỉ được hủy khi trạng thái là PENDING
        if (!status.equals("PENDING")) {
            System.err.println("Không thể hủy món \"" + name + "\" vì đang ở trạng thái: " + getStatusText(status));
            System.err.println("Chỉ có thể hủy món khi đang ở trạng thái CHỜ XỬ LÝ!");
            return;
        }

        System.err.print("Bạn có chắc chắn muốn hủy món \"" + name + "\"? (y/n): ");
        String confirm = sc.nextLine();

        if (confirm.equalsIgnoreCase("y")) {
            if (orderDAO.cancelOrderItem(orderItemId)) {
                System.out.println("\nĐã hủy món \"" + name + "\" thành công!");
            } else {
                System.err.println("Hủy món thất bại!");
            }
        } else {
            System.err.println("Đã hủy thao tác!");
        }
    }

    private static String getStatusText(String status) {
        switch (status) {
            case "PENDING": return "Chờ xử lý";
            case "COOKING": return "Đang nấu";
            case "READY": return "Đã xong";
            case "SERVED": return "Đã phục vụ";
            case "CANCELLED": return "Đã hủy";
            default: return status;
        }
    }
    // Xem thực đơn
    private static void viewMenu() {
        System.out.println("\n==================== THỰC ĐƠN ====================");

        // Hiển thị món ăn
        List<MenuItem> foods = menuDAO.getByType("FOOD");
        System.out.println("\n==================== ĐỒ ĂN =======================");
        if (foods.isEmpty()) {
            System.err.println("Chưa có món ăn nào!");
        } else {
            System.out.printf("%-3s | %-30s | %-15s\n", "ID", "Tên món", "Giá (VNĐ)");
            System.out.println("------------------------------------------------");
            for (MenuItem item : foods) {
                System.out.printf("%-3d | %-30s | %-,15.0f\n",
                        item.getMenuItemId(), item.getName(), item.getPrice());
            }
        }

        // Hiển thị đồ uống
        List<MenuItem> drinks = menuDAO.getByType("DRINK");
        System.out.println("\n==================== ĐỒ UỐNG =====================");
        if (drinks.isEmpty()) {
            System.err.println("Chưa có đồ uống nào!");
        } else {
            System.out.printf("%-3s | %-30s | %-15s\n", "ID", "Tên món", "Giá (VNĐ)");
            System.out.println("------------------------------------------------");
            for (MenuItem item : drinks) {
                System.out.printf("%-3d | %-30s | %-,15.0f\n",
                        item.getMenuItemId(), item.getName(), item.getPrice());
            }
        }
        System.out.println("===================================================");
    }

    // Xem danh sách bàn trống
    private static void viewTables() {
        List<Table> tables = tableDAO.getAvailableTables();

        System.out.println("\n==================== DANH SÁCH BÀN TRỐNG ====================");
        if (tables.isEmpty()) {
            System.err.println("Hiện không có bàn trống!");
            return;
        }

        System.out.printf("%-5s | %-10s | %-12s\n", "ID", "Số bàn", "Sức chứa");
        System.out.println("------------------------------------------------");
        for (Table t : tables) {
            System.out.printf("%-5d | %-10s | %-12d\n",
                    t.getTableId(), t.getTableNumber(), t.getCapacity());
        }
        System.out.println("=============================================================");
    }

    // Chọn bàn và gọi món
    private static void selectTableAndOrder() {
        // kiểm tra xem đã có order đang hoạt động chưa
        if (currentOrderId != -1) {
            System.out.println("\nBạn đang có đơn hàng đang hoạt động!");
            System.err.println("Vui lòng hoàn thành đơn hàng hiện tại trước khi tạo đơn mới.");
            return;
        }

        viewTables();

        int tableId;
        while (true) {
            System.out.print("\nChọn ID bàn: ");
            try {
                tableId = Integer.parseInt(sc.nextLine());
                Table table = tableDAO.findById(tableId);
                if (table == null) {
                    System.err.println("Bàn không tồn tại!");
                } else if (!table.getStatus().equals("AVAILABLE")) {
                    System.err.println("Bàn đã được đặt hoặc đang có người!");
                } else {
                    selectedTableId = tableId;
                    break;
                }
            } catch (NumberFormatException e) {
                System.err.println("ID phải là số!");
            }
        }

        // Cập nhật trạng thái bàn thành OCCUPIED
        tableDAO.updateTableStatus(selectedTableId, "OCCUPIED");

        // Tạo order mới
        currentOrderId = orderDAO.createOrder(currentCustomer.getUserId(), selectedTableId);

        if (currentOrderId != -1) {
            System.out.println("\nĐã chọn bàn thành công! Bắt đầu gọi món...");
            addToOrder();
        } else {
            System.err.println("Tạo đơn hàng thất bại!");
        }
    }

    // Gọi thêm món
    private static void addToOrder() {
        if (currentOrderId == -1) {
            System.err.println("\nBạn chưa chọn bàn! Vui lòng chọn bàn trước.");
            return;
        }

        viewMenu();
        while (true) {
            int itemId;
            int quantity;

            System.out.print("\nChọn ID món (0 để hoàn tất gọi món): ");
            try {
                itemId = Integer.parseInt(sc.nextLine());
                if (itemId == 0) {
                    break;
                }

                MenuItem item = menuDAO.findById(itemId);
                if (item == null) {
                    System.err.println("Món không có trong hệ thống!");
                    continue;
                }

                System.out.print("Số lượng: ");
                quantity = Integer.parseInt(sc.nextLine());

                if (quantity <= 0) {
                    System.err.println("Số lượng phải lớn hơn 0!");
                    continue;
                }

                if (orderDAO.addOrderDetail(currentOrderId, itemId, quantity, item.getPrice())) {
                    System.out.println("Đã thêm " + quantity + " " + item.getName() + " vào đơn hàng!");
                } else {
                    System.err.println("Thêm món thất bại!");
                }

            } catch (NumberFormatException e) {
                System.err.println("Vui lòng nhập số!");
            }
        }
        System.out.println("\nHoàn tất gọi món!");
    }

    // Xem trạng thái món đã gọi
    private static void viewOrderStatus() {
        if (currentOrderId == -1) {
            System.err.println("\nBạn chưa có đơn hàng nào!");
            return;
        }

        List<Object[]> orderDetails = orderDAO.getOrderDetailsWithStatus(currentOrderId);

        if (orderDetails.isEmpty()) {
            System.err.println("\nĐơn hàng trống!");
            return;
        }

        System.out.println("\n==================== TRẠNG THÁI ĐƠN HÀNG ====================");
        System.out.printf("%-3s | %-30s | %-10s | %-15s\n", "ID", "Tên món", "Số lượng", "Trạng thái");
        System.out.println("----------------------------------------------------------------");

        double total = 0;
        for (Object[] detail : orderDetails) {
            int id = (int) detail[0];
            String name = (String) detail[1];
            int quantity = (int) detail[2];
            double price = (double) detail[3];
            String status = (String) detail[4];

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
                case "SERVED":
                    statusText = "Đã phục vụ";
                    break;
                case "CANCELLED":
                    statusText = "Đã hủy";
                    break;
                default:
                    statusText = status;
            }

            System.out.printf("%-3d | %-30s | %-10d | %-15s\n", id, name, quantity, statusText);
            if (!status.equals("CANCELLED")) {
                total += price * quantity;
            }
        }

        System.out.println("----------------------------------------------------------------");
        System.out.printf("Tổng tiền tạm tính: %-,15.0f VNĐ\n", total);
        System.out.println("================================================================");
    }

    // Xem lại những món đã gọi
    private static void viewOrderedItems() {
        if (currentOrderId == -1) {
            System.err.println("\nBạn chưa có đơn hàng nào!");
            return;
        }

        List<Object[]> orderDetails = orderDAO.getOrderDetailsWithStatus(currentOrderId);

        if (orderDetails.isEmpty()) {
            System.err.println("\nBạn chưa gọi món nào!");
            return;
        }

        System.out.println("\n==================== DANH SÁCH MÓN ĐÃ GỌI ====================");
        System.out.printf("%-3s | %-30s | %-10s | %-15s\n", "ID", "Tên món", "Số lượng", "Thành tiền");
        System.out.println("----------------------------------------------------------------");

        double total = 0;
        for (Object[] detail : orderDetails) {
            int id = (int) detail[0];
            String name = (String) detail[1];
            int quantity = (int) detail[2];
            double price = (double) detail[3];
            double subtotal = price * quantity;

            System.out.printf("%-3d | %-30s | %-10d | %-,15.0f\n", id, name, quantity, subtotal);
            total += subtotal;
        }

        System.out.println("----------------------------------------------------------------");
        System.out.printf("TỔNG CỘNG: %-,15.0f VNĐ\n", total);
        System.out.println("================================================================");
    }
}