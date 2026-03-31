package presentation;

import business.dao.UserDao;
import business.entity.User;
import java.util.Scanner;
import java.util.regex.Pattern;

public class RegisterLogin {
    private static Scanner sc = new Scanner(System.in);
    private static UserDao userDAO = new UserDao();

    public static void main(String[] args) {
        while (true) {
            showMenu();
        }
    }

    private static void showMenu() {
        System.out.println("\n|=========================================|");
        System.out.println("|     HỆ THỐNG QUẢN LÝ NHÀ HÀNG           |");
        System.out.println("|=========================================|");
        System.out.println("| 1. Đăng nhập                            |");
        System.out.println("| 2. Đăng ký (Khách hàng)                 |");
        System.out.println("| 3. Thoát                                |");
        System.out.println("|=========================================|");
        System.out.print("Chọn: ");

        int choice;
        try {
            choice = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.err.println("Vui lòng nhập số!");
            return;
        }

        switch (choice) {
            case 1:
                login();
                break;
            case 2:
                register();
                break;
            case 3:
                System.out.println("Cảm ơn bạn đã sử dụng hệ thống!");
                System.exit(0);
                break;
            default:
                System.err.println("Lựa chọn không hợp lệ!");
        }
    }

    private static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) return false;
        String regex = "^[a-zA-Z0-9]{3,20}$";
        return Pattern.matches(regex, username);
    }

    private static boolean isValidPassword(String password) {
        if (password == null || password.trim().isEmpty()) return false;
        return password.length() >= 6;
    }

    private static boolean isValidFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) return false;
        String regex = "^[a-zA-ZÀ-ỹ\\s]{2,50}$";
        return Pattern.matches(regex, fullName);
    }

    private static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) return true;
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return Pattern.matches(regex, email);
    }

    private static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) return true;
        String regex = "^0[0-9]{9,10}$";
        return Pattern.matches(regex, phone);
    }

    private static void login() {
        System.out.println("\n===== ĐĂNG NHẬP =====");

        while (true) {
            System.out.print("Tên đăng nhập: ");
            String username = sc.nextLine();
            if (!isValidUsername(username)) {
                System.err.println("Tên đăng nhập phải từ 3-20 ký tự, chỉ gồm chữ và số!");
                System.out.println("Nhấn Enter để quay lại menu chính...");
                sc.nextLine();
                return;
            }
            System.out.print("Mật khẩu: ");
            String password = sc.nextLine();
            if (!isValidPassword(password)) {
                System.err.println("Mật khẩu phải có ít nhất 6 ký tự!");
                System.out.println("Nhấn Enter để quay lại menu chính...");
                sc.nextLine();
                return;
            }
            User user = userDAO.login(username, password);

            if (user != null) {
                System.out.println("\nĐăng nhập thành công!");
                System.out.println("Xin chào bạn: " + user.getFullName());
                redirectToMenu(user);
                break;
            } else {
                System.err.println("\nSai tên đăng nhập hoặc mật khẩu!");
                System.err.println("Vui lòng đăng nhập lại!\n");
            }
        }
    }

    private static void register() {
        System.out.println("\n=== ĐĂNG KÝ TÀI KHOẢN KHÁCH HÀNG ===");

        String username;
        while (true) {
            System.out.print("Tên đăng nhập: ");
            username = sc.nextLine();
            if (!isValidUsername(username)) {
                System.err.println("Tên đăng nhập phải từ 3-20 ký tự, chỉ gồm chữ và số!");
                continue;
            }
            if (userDAO.isUsernameExists(username)) {
                System.err.println("Tên đăng nhập đã tồn tại! Vui lòng chọn tên khác.");
            } else {
                break;
            }
        }

        String password;
        while (true) {
            System.out.print("Mật khẩu: ");
            password = sc.nextLine();
            if (!isValidPassword(password)) {
                System.err.println("Mật khẩu phải có ít nhất 6 ký tự!");
            } else {
                break;
            }
        }

        String fullName;
        while (true) {
            System.out.print("Họ và tên: ");
            fullName = sc.nextLine();
            if (!isValidFullName(fullName)) {
                System.err.println("Họ tên phải từ 2-50 ký tự và không chứa số!");
            } else {
                break;
            }
        }

        System.out.print("Email: ");
        String email = sc.nextLine();
        if (!isValidEmail(email)) {
            System.err.println("Email không hợp lệ! (ví dụ: abc@gmail.com)");
            email = null;
        } else {
            if (email.trim().isEmpty()) email = null;
        }

        System.out.print("Số điện thoại: ");
        String phone = sc.nextLine();
        if (!isValidPhone(phone)) {
            System.err.println("Số điện thoại phải có 10 số và bắt đầu bằng 0!");
            phone = null;
        } else {
            if (phone.trim().isEmpty()) phone = null;
        }

        User newUser = new User(username, password, fullName, email, phone, "CUSTOMER");

        if (userDAO.register(newUser)) {
            System.out.println("\nĐăng ký tài khoản thành công!");
            System.out.println("Vui lòng đăng nhập để tiếp tục.\n");
        } else {
            System.err.println("\nĐăng ký tài khoản thất bại! Vui lòng thử lại.\n");
        }
    }

    private static void redirectToMenu(User user) {
        String role = user.getRole();

        switch (role) {
            case "MANAGER":
                System.out.println("\nBạn đăng nhập với quyền là QUẢN LÝ");
                ManagerMenu.showMenu(user);
                break;
            case "CHEF":
                System.out.println("\nBạn đăng nhập với quyền là ĐẦU BẾP");
                ChefMenu.showMenu(user);
                break;
            case "CUSTOMER":
                System.out.println("\nBạn đăng nhập với quyền là KHÁCH HÀNG");
                CustomerMenu.showMenu(user);
                break;
            default:
                System.err.println("Vai trò chưa được xác định!");
        }
    }
}