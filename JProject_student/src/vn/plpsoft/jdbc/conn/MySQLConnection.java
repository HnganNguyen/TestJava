package vn.plpsoft.jdbc.conn;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class MySQLConnection {
    
    // THÔNG TIN KẾT NỐI - ĐIỀU CHỈNH THEO CỦA BẠN
    private static final String DB_URL = "jdbc:mysql://localhost:3306/sampledb1";
    private static final String USER_NAME = "root";
    private static final String PASSWORD = ""; // Để trống nếu không có password
    
    /**
     * Phương thức tạo kết nối
     */
    public static Connection getConnection() {
        Connection conn = null;
        try {
            // BƯỚC 1: Đăng ký Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // BƯỚC 2: Tạo kết nối
            conn = DriverManager.getConnection(DB_URL, USER_NAME, PASSWORD);
            System.out.println("✅ Kết nối thành công!");
            
        } catch (ClassNotFoundException e) {
            System.out.println("❌ Không tìm thấy MySQL Driver!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("❌ Kết nối thất bại!");
            System.out.println("Lỗi: " + e.getMessage());
            e.printStackTrace();
        }
        return conn;
    }
    
    /**
     * Đóng kết nối
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("✅ Đã đóng kết nối");
            } catch (SQLException e) {
                System.out.println("❌ Lỗi khi đóng: " + e.getMessage());
            }
        }
    }
    
    /**
     * TEST KẾT NỐI - CHẠY ĐỘC LẬP
     */
    public static void main(String[] args) {
        System.out.println("=== KIEM TRA KET NOI MYSQL ===");
        System.out.println("Database URL: " + DB_URL);
        System.out.println("Username: " + USER_NAME);
        System.out.println("Password: " + (PASSWORD.isEmpty() ? "(empty)" : "***"));
        
        Connection conn = getConnection();
        if (conn != null) {
            System.out.println("✅ Test ket noi: THANH CONG");
            
            // Test thực thi câu lệnh
            try {
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT 1");
                
                if (rs.next()) {
                    System.out.println("✅ Test query: THANH CONG");
                }
                
                // Đóng tài nguyên
                rs.close();
                stmt.close();
                
            } catch (SQLException e) {
                System.out.println("❌ Test query: THAT BAI - " + e.getMessage());
                e.printStackTrace();
            }
            
            closeConnection(conn);
        } else {
            System.out.println("❌ Test ket noi: THAT BAI");
        }
    }
}