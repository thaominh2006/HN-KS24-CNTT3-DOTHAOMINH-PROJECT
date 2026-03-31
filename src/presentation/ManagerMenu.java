package presentation;

import business.dao.MenuItemDao;
import business.dao.TableDao;
import business.dao.UserDao;
import business.entity.MenuItem;
import business.entity.Table;
import business.entity.User;
import utils.DataConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ManagerMenu {
    private static final Scanner sc = new Scanner(System.in);
    private static final MenuItemDao menuDAO = new MenuItemDao();
    private static final TableDao tableDAO = new TableDao();
    private static final UserDao userDAO = new UserDao();
    private static final DataConnection db = DataConnection.getInstance();

    public static void showMenu(User manager) {
        System.out.println("\n========================================");
        System.out.println("     HỆ THỐNG QUẢN LÝ NHÀ HÀNG");
        System.out.println("========================================");
        System.out.println("Xin chào Manager: " + manager.getFullName());

        while (true) {
            showManagerMenu();
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số!");
                continue;
            }

            switch (choice) {
                case 1:
                    manageMenu();
                    break;
                case 2:
                    manageTables();
                    break;
                case 3:
                    manageUsers();
                    break;
                case 4:
                    System.out.println("Đăng xuất thành công!");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ! Vui lòng chọn 1-4.");
            }
        }
    }

    private static void showManagerMenu() {
        System.out.println("\n============= MENU QUẢN LÝ =============");
        System.out.println("1. Quản lý thực đơn");
        System.out.println("2. Quản lý bàn ăn");
        System.out.println("3. Quản lý người dùng");
        System.out.println("4. Đăng xuất");
        System.out.println("========================================");
        System.out.print("Chọn: ");
    }

    // ==================== QUẢN LÝ THỰC ĐƠN ====================
    private static void manageMenu() {
        while (true) {
            showMenuManagementMenu();
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.err.println("Vui lòng nhập số!");
                continue;
            }

            switch (choice) {
                case 1:
                    displayMenuList();
                    break;
                case 2:
                    addMenuItem();
                    break;
                case 3:
                    updateMenuItem();
                    break;
                case 4:
                    deleteMenuItem();
                    break;
                case 5:
                    searchMenuItem();
                    break;
                case 6:
                    return;
                default:
                    System.err.println("Lựa chọn không hợp lệ! Vui lòng chọn 1-6.");
            }
        }
    }

    private static void showMenuManagementMenu() {
        System.out.println("\n=========== QUẢN LÝ THỰC ĐƠN ===========");
        System.out.println("1. Xem danh sách món");
        System.out.println("2. Thêm món mới");
        System.out.println("3. Sửa món");
        System.out.println("4. Xóa món");
        System.out.println("5. Tìm kiếm món");
        System.out.println("6. Quay lại");
        System.out.println("========================================");
        System.out.print("Chọn: ");
    }

    private static void displayMenuList() {
        List<MenuItem> items = menuDAO.getAllMenuItems();

        if (items.isEmpty()) {
            System.err.println("\nDanh sách món trống!");
            return;
        }

        System.out.println("\n==================== DANH SÁCH MÓN ĂN ====================");
        System.out.printf("%-3s | %-25s | %-10s | %-15s\n","ID", "Tên món", "Loại", "Giá (VNĐ)");
        System.out.println("===========================================================");

        for (MenuItem item : items) {
            String loai = item.getType().equals("FOOD") ? "Món ăn" : "Đồ uống";
            System.out.printf("%-3d | %-25s | %-10s | %-,15.0f\n",
                    item.getMenuItemId(),
                    item.getName(),
                    loai,
                    item.getPrice());
        }
        System.out.println("===========================================================");
    }

    private static void addMenuItem() {
        System.out.println("\n=== THÊM MÓN MỚI ===");
        String type = "";
        while (true) {
            System.out.print("Loại món (1. Đồ ăn / 2. Đồ uống): ");
            String choice = sc.nextLine();
            if (choice.equals("1")) {
                type = "FOOD";
                break;
            } else if (choice.equals("2")) {
                type = "DRINK";
                break;
            } else {
                System.err.println("Vui lòng chọn 1 hoặc 2!");
            }
        }

        String name;
        while (true) {
            System.out.print("Tên món: ");
            name = sc.nextLine();
            if (name == null || name.trim().isEmpty()) {
                System.err.println("Tên món không được để trống!");
            } else if (name.length() < 2) {
                System.err.println("Tên món phải có ít nhất 2 ký tự!");
            } else {
                break;
            }
        }

        double price = 0;
        while (true) {
            System.out.print("Giá (VNĐ): ");
            try {
                price = Double.parseDouble(sc.nextLine());
                if (price <= 0) {
                    System.err.println("Giá phải lớn hơn 0!");
                } else {
                    break;
                }
            } catch (NumberFormatException e) {
                System.err.println("Giá phải là số!");
            }
        }

        MenuItem newItem = new MenuItem(name, price, type);

        if (menuDAO.addMenuItem(newItem)) {
            System.out.println("\nThêm món thành công!");
        } else {
            System.err.println("\nThêm món thất bại!");
        }
    }

    private static void updateMenuItem() {
        displayMenuList();
        int id;
        while (true) {
            System.out.print("\nNhập ID món muốn sửa: ");
            try {
                id = Integer.parseInt(sc.nextLine());
                break;
            } catch (NumberFormatException e) {
                System.err.println("ID phải là số!");
            }
        }

        MenuItem existingItem = menuDAO.findById(id);
        if (existingItem == null) {
            System.err.println("Không tìm thấy món với ID = " + id);
            return;
        }

        System.out.println("\n=== THÔNG TIN HIỆN TẠI ===");
        System.out.println("ID: " + existingItem.getMenuItemId());
        System.out.println("Tên: " + existingItem.getName());
        System.out.println("Giá: " + existingItem.getPrice() + " VNĐ");
        System.out.println("Loại: " + (existingItem.getType().equals("FOOD") ? "Đồ ăn" : "Đồ uống"));

        System.out.println("\n=== NHẬP THÔNG TIN MỚI ===");

        System.out.print("Tên mới (" + existingItem.getName() + "): ");
        String newName = sc.nextLine();
        if (!newName.trim().isEmpty()) {
            if (newName.length() >= 2) {
                existingItem.setName(newName);
            } else {
                System.err.println("Tên phải có ít nhất 2 ký tự, giữ nguyên tên cũ!");
            }
        }

        System.out.print("Giá mới (" + existingItem.getPrice() + " VNĐ): ");
        String newPriceStr = sc.nextLine();
        if (!newPriceStr.trim().isEmpty()) {
            try {
                double newPrice = Double.parseDouble(newPriceStr);
                if (newPrice > 0) {
                    existingItem.setPrice(newPrice);
                } else {
                    System.err.println("Giá phải lớn hơn 0, giữ nguyên giá cũ!");
                }
            } catch (NumberFormatException e) {
                System.err.println("Giá không hợp lệ, giữ nguyên giá cũ!");
            }
        }

        if (menuDAO.updateMenuItem(existingItem)) {
            System.out.println("\nSửa món thành công!");
        } else {
            System.err.println("\nSửa món thất bại!");
        }
    }

    private static void deleteMenuItem() {
        displayMenuList();
        int id;
        while (true) {
            System.out.print("\nNhập ID món muốn xóa: ");
            try {
                id = Integer.parseInt(sc.nextLine());
                break;
            } catch (NumberFormatException e) {
                System.err.println("ID phải là số!");
            }
        }

        MenuItem item = menuDAO.findById(id);
        if (item == null) {
            System.err.println("Không tìm thấy món với ID = " + id);
            return;
        }

        System.out.println("\n=== THÔNG TIN MÓN CẦN XÓA ===");
        System.out.println("ID: " + item.getMenuItemId());
        System.out.println("Tên: " + item.getName());
        System.out.println("Giá: " + item.getPrice() + " VNĐ");
        System.out.println("Loại: " + (item.getType().equals("FOOD") ? "Đồ ăn" : "Đồ uống"));
        System.err.print("\nBạn có chắc chắn muốn xóa món này không? (y/n): ");
        String confirm = sc.nextLine();

        if (confirm.equalsIgnoreCase("y")) {
            if (menuDAO.deleteMenuItem(id)) {
                System.out.println("\nXóa món thành công!");
            } else {
                System.err.println("\nXóa món thất bại!");
            }
        } else {
            System.err.println("\nĐã hủy xóa món!");
        }
    }

    private static void searchMenuItem() {
        System.out.print("\nNhập tên món cần tìm: ");
        String keyword = sc.nextLine();

        if (keyword.trim().isEmpty()) {
            System.err.println("Không được để trống!");
            return;
        }

        List<MenuItem> results = menuDAO.searchByName(keyword);

        if (results.isEmpty()) {
            System.err.println("\nKhông tìm thấy món nào!");
            return;
        }

        System.out.println("\n=================== KẾT QUẢ TÌM KIẾM ======================");
        System.out.printf("%-3s | %-25s | %-10s | %-15s\n",
                "ID", "Tên món", "Loại", "Giá (VNĐ)");
        System.out.println("===========================================================");

        for (MenuItem item : results) {
            String loai = item.getType().equals("FOOD") ? "Món ăn" : "Đồ uống";
            System.out.printf("%-3d | %-25s | %-10s | %-,15.0f\n",
                    item.getMenuItemId(),
                    item.getName(),
                    loai,
                    item.getPrice());
        }
        System.out.println("===========================================================");
    }

    // ==================== QUẢN LÝ BÀN ĂN ====================
    private static void manageTables() {
        while (true) {
            System.out.println("\n=========== QUẢN LÝ BÀN ĂN ===========");
            System.out.println("1. Xem danh sách bàn");
            System.out.println("2. Thêm bàn");
            System.out.println("3. Sửa bàn");
            System.out.println("4. Xóa bàn");
            System.out.println("5. Quay lại");
            System.out.print("Chọn: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.err.println("Nhập số!");
                continue;
            }

            switch (choice) {
                case 1:
                    displayTables();
                    break;
                case 2:
                    addTable();
                    break;
                case 3:
                    updateTable();
                    break;
                case 4:
                    deleteTable();
                    break;
                case 5:
                    return;
                default:
                    System.err.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private static void displayTables() {
        List<Table> list = tableDAO.getAllTables();

        if (list.isEmpty()) {
            System.err.println("Chưa có bàn!");
            return;
        }

        System.out.printf("%-5s | %-10s | %-10s | %-12s\n", "ID", "Số bàn", "Sức chứa", "Trạng thái");
        System.out.println("=============================================");
        for (Table t : list) {
            System.out.printf("%-5d | %-10s | %-10d | %-12s\n",
                    t.getTableId(),
                    t.getTableNumber(),
                    t.getCapacity(),
                    t.getStatus());
        }
    }

    private static void addTable() {
        int number;
        while (true) {
            System.out.print("Số bàn: ");
            try {
                number = Integer.parseInt(sc.nextLine());
                if (number > 0) break;
                System.err.println("Số bàn phải > 0!");
            } catch (NumberFormatException e) {
                System.err.println("Phải nhập số!");
            }
        }
        int capacity;
        while (true) {
            System.out.print("Sức chứa: ");
            try {
                capacity = Integer.parseInt(sc.nextLine());
                if (capacity > 0) break;
            } catch (Exception ignored) {}
            System.err.println("Phải > 0!");
        }
        String status = "AVAILABLE";

        while (true) {
            System.out.print("Chọn trạng thái (1.Available 2.Occupied 3.Reserved): ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    status = "AVAILABLE";
                    break;
                case "2":
                    status = "OCCUPIED";
                    break;
                case "3":
                    status = "RESERVED";
                    break;
                default:
                    System.err.println("Chọn sai, nhập lại!");
                    continue;
            }
            break;
        }

        Table t = new Table(number, capacity);
        t.setStatus(status);
        if (tableDAO.addTable(t)) {
            System.out.println("Thêm thành công!");
        } else {
            System.err.println("Thêm thất bại!");
        }
    }

    private static void updateTable() {
        displayTables();
        int id;
        while (true) {
            System.out.print("Nhập ID: ");
            try {
                id = Integer.parseInt(sc.nextLine());
                break;
            } catch (NumberFormatException e) {
                System.err.println("ID phải là số!");
            }
        }
        Table t = tableDAO.findById(id);
        if (t == null) {
            System.err.println("Không tìm thấy!");
            return;
        }

        System.out.print("Số bàn mới (" + t.getTableNumber() + "): ");
        String numberStr = sc.nextLine();
        if (!numberStr.trim().isEmpty()) {
            try {
                int number = Integer.parseInt(numberStr);
                if (number > 0) {
                    t.setTableNumber(number);
                } else {
                    System.err.println("Số bàn phải > 0, giữ nguyên!");
                }
            } catch (NumberFormatException e) {
                System.err.println("Số bàn phải là số, giữ nguyên!");
            }
        }

        System.out.print("Sức chứa mới (" + t.getCapacity() + "): ");
        String capStr = sc.nextLine();
        if (!capStr.trim().isEmpty()) {
            try {
                int cap = Integer.parseInt(capStr);
                if (cap > 0) {
                    t.setCapacity(cap);
                } else {
                    System.err.println("Sức chứa phải > 0, giữ nguyên!");
                }
            } catch (NumberFormatException e) {
                System.err.println("Sức chứa phải là số, giữ nguyên!");
            }
        }
        System.out.print("Trạng thái mới (" + t.getStatus() + ") (1.Available 2.Occupied 3.Reserved): ");
        String statusChoice = sc.nextLine();

        if (!statusChoice.trim().isEmpty()) {
            switch (statusChoice) {
                case "1":
                    t.setStatus("AVAILABLE");
                    break;
                case "2":
                    t.setStatus("OCCUPIED");
                    break;
                case "3":
                    t.setStatus("RESERVED");
                    break;
                default:
                    System.err.println("Không hợp lệ, giữ nguyên!");
            }
        }
        if (tableDAO.updateTable(t)) {
            System.out.println("Sửa thành công!");
        } else {
            System.err.println("Sửa thất bại!");
        }
    }

    private static void deleteTable() {
        displayTables();
        System.out.print("Nhập ID: ");
        int id = Integer.parseInt(sc.nextLine());
        if (tableDAO.deleteTable(id))
            System.out.println("Xóa thành công!");
        else
            System.err.println("Xóa thất bại!");
    }

    // ==================== QUẢN LÝ NGƯỜI DÙNG ====================
    private static void manageUsers() {
        while (true) {
            System.out.println("\n=========== QUẢN LÝ NGƯỜI DÙNG ===========");
            System.out.println("1. Xem danh sách khách hàng");
            System.out.println("2. Khóa tài khoản");
            System.out.println("3. Mở khóa tài khoản");
            System.out.println("4. Quay lại");
            System.out.print("Chọn: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.err.println("Vui lòng nhập số!");
                continue;
            }

            switch (choice) {
                case 1:
                    displayCustomers();
                    break;
                case 2:
                    lockUserAccount();
                    break;
                case 3:
                    unlockUserAccount();
                    break;
                case 4:
                    return;
                default:
                    System.err.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private static void displayCustomers() {
        List<User> customers = userDAO.getAllCustomers();

        if (customers.isEmpty()) {
            System.err.println("\nChưa có khách hàng nào!");
            return;
        }

        System.out.println("\n==================== DANH SÁCH KHÁCH HÀNG =================");
        System.out.printf("%-3s | %-20s | %-25s | %-15s | %-10s\n",
                "ID", "Tên đăng nhập", "Họ và tên", "Số điện thoại", "Trạng thái");
        System.out.println("==============================================================");

        for (User u : customers) {
            String status = u.isActive() ? "Đang hoạt động" : "Đã khóa";
            System.out.printf("%-3d | %-20s | %-25s | %-15s | %-10s\n",
                    u.getUserId(),
                    u.getUsername(),
                    u.getFullName(),
                    u.getPhone() != null ? u.getPhone() : "Chưa có",
                    status);
        }
        System.out.println("===============================================================");
    }

    private static void lockUserAccount() {
        displayCustomers();

        final int[] userId = new int[1];
        while (true) {
            System.out.print("\nNhập ID khách hàng cần khóa: ");
            try {
                userId[0] = Integer.parseInt(sc.nextLine());
                break;
            } catch (NumberFormatException e) {
                System.err.println("ID phải là số!");
            }
        }

        User user = userDAO.getAllCustomers().stream()
                .filter(u -> u.getUserId() == userId[0])
                .findFirst()
                .orElse(null);

        if (user == null) {
            System.err.println("Không tìm thấy khách hàng!");
            return;
        }

        if (!user.isActive()) {
            System.err.println("Tài khoản đã bị khóa trước đó!");
            return;
        }

        System.err.print("Bạn có chắc chắn muốn khóa tài khoản " + user.getUsername() + "? (y/n): ");
        String confirm = sc.nextLine();

        if (confirm.equalsIgnoreCase("y")) {
            if (userDAO.lockUser(userId[0])) {
                System.out.println("\nĐã khóa tài khoản " + user.getUsername() + " thành công!");
            } else {
                System.err.println("Khóa tài khoản thất bại!");
            }
        } else {
            System.err.println("Đã hủy khóa tài khoản!");
        }
    }

    private static void unlockUserAccount() {
        displayCustomers();
        final int[] userId = new int[1];
        while (true) {
            System.out.print("\nNhập ID khách hàng cần mở khóa: ");
            try {
                userId[0] = Integer.parseInt(sc.nextLine());
                break;
            } catch (NumberFormatException e) {
                System.err.println("ID phải là số!");
            }
        }

        User user = userDAO.getAllCustomers().stream()
                .filter(u -> u.getUserId() == userId[0])
                .findFirst()
                .orElse(null);

        if (user == null) {
            System.err.println("Không tìm thấy khách hàng!");
            return;
        }

        if (user.isActive()) {
            System.err.println("Tài khoản đang hoạt động, không cần mở khóa!");
            return;
        }

        System.err.print("Bạn có chắc chắn muốn mở khóa tài khoản " + user.getUsername() + "? (y/n): ");
        String confirm = sc.nextLine();

        if (confirm.equalsIgnoreCase("y")) {
            if (userDAO.unlockUser(userId[0])) {
                System.out.println("\nĐã mở khóa tài khoản " + user.getUsername() + " thành công!");
            } else {
                System.err.println("Mở khóa tài khoản thất bại!");
            }
        } else {
            System.err.println("Đã hủy mở khóa tài khoản!");
        }
    }
}