package vn.plpsoft.jdbc.jframe;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;
import vn.plpsoft.jdbc.conn.MySQLConnection;

public class JFrameStudent extends JFrame {
	private JPanel contentPane;
    private JTextField txtID;
    private JTextField txtTen;
    private JTextField txtTuoi;
    private JTextField txtDiaChi;
    private JTextField txtGPA;
    private JTable tblStudent;
    
 // Chỉ cần khai báo Connection, không cần DriverManager
    private Connection conn = null;
    private Statement stmt = null;
    private PreparedStatement pstmt = null;
    
    // Model cho table
    private DefaultTableModel tableModel;
    private String[] columnNames = {"Mã SV", "Tên SV", "Tuổi", "Địa chỉ", "Điểm GPA"};
    
    /**
     * Launch the application
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    JFrameStudent frame = new JFrameStudent();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
    
    /**
     * Create the frame
     */
    public JFrameStudent() {
        // Thiết lập frame
        setTitle("QUẢN LÝ SINH VIÊN");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 850, 600);
        
        // Content pane
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);
        
        // Kết nối database
        ketNoiCSDL();
        
        // Tạo giao diện
        createUI();
        
        // Load dữ liệu
        loadData();
    }
    
    /**
     * Kết nối database
     */
    private void ketNoiCSDL() {
        // CHỈ CẦN GỌI PHƯƠNG THỨC TỪ LỚP MySQLConnection
        conn = MySQLConnection.getConnection();
        
        if (conn != null) {
            try {
                stmt = conn.createStatement();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Lỗi tạo Statement: " + e.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this, 
                "Không thể kết nối database!\nKiểm tra lại thông tin kết nối.",
                "Lỗi kết nối", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Tạo giao diện
     */
    private void createUI() {
        // Tiêu đề
        JLabel lblTitle = new JLabel("QUẢN LÝ THÔNG TIN SINH VIÊN");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblTitle.setBounds(280, 10, 300, 30);
        contentPane.add(lblTitle);
        
        // Panel nhập liệu
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(null);
        inputPanel.setBounds(20, 50, 800, 180);
        inputPanel.setBorder(BorderFactory.createTitledBorder("Thông tin sinh viên"));
        contentPane.add(inputPanel);
        
        // Mã SV
     // ID (kiểu INT)
        JLabel lblID = new JLabel("Mã sinh viên:");
        lblID.setBounds(20, 30, 80, 25);
        inputPanel.add(lblID);
        
        
        txtID = new JTextField();
        txtID.setBounds(100, 30, 150, 25);
        inputPanel.add(txtID);
        
        JLabel lblTen = new JLabel("Tên:");
        lblTen.setBounds(20, 70, 80, 25);
        inputPanel.add(lblTen);
        txtTen = new JTextField();
        txtTen.setBounds(100, 70, 250, 25);
        inputPanel.add(txtTen);
        
        // Tuổi

        JLabel lblTuoi = new JLabel("Tuổi:");
        lblTuoi.setBounds(20, 110, 80, 25);
        inputPanel.add(lblTuoi);
        
        txtTuoi = new JTextField();
        txtTuoi.setBounds(100, 110, 100, 25);
        inputPanel.add(txtTuoi);
     // Địa chỉ
        JLabel lblDiaChi = new JLabel("Địa chỉ:");
        lblDiaChi.setBounds(370, 30, 80, 25);
        inputPanel.add(lblDiaChi);
        
        txtDiaChi = new JTextField();
        txtDiaChi.setBounds(450, 30, 200, 25);
        inputPanel.add(txtDiaChi);
        
        // Điểm GPA
        JLabel lblGPA = new JLabel("Điểm GPA:");
        lblGPA.setBounds(350, 70, 100, 25);
        inputPanel.add(lblGPA);
        
        txtGPA = new JTextField();
        txtGPA.setBounds(430, 70, 100, 25);
        inputPanel.add(txtGPA);
        
        // Nút chức năng
        JButton btnAdd = new JButton("Add New");
        btnAdd.setBounds(350, 110, 100, 30);
        btnAdd.addActionListener(e -> addStudent());
        inputPanel.add(btnAdd);
        
        JButton btnSave = new JButton("Save");
        btnSave.setBounds(460, 110, 100, 30);
        btnSave.addActionListener(e -> updateStudent());
        inputPanel.add(btnSave);
        
        JButton btnDelete = new JButton("Delete");
        btnDelete.setBounds(570, 110, 100, 30);
        btnDelete.addActionListener(e -> deleteStudent());
        inputPanel.add(btnDelete);
        
        JButton btnClear = new JButton("Clear");
        btnClear.setBounds(680, 30, 100, 30);
        btnClear.addActionListener(e -> clearFields());
        inputPanel.add(btnClear);
        
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setBounds(680, 70, 100, 30);
        btnRefresh.addActionListener(e -> loadData());
        inputPanel.add(btnRefresh);
        
        // Bảng dữ liệu
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Không cho chỉnh sửa trực tiếp
            }
        };
        
        tblStudent = new JTable(tableModel);
        tblStudent.setRowHeight(25);
        tblStudent.setFont(new Font("Tahoma", Font.PLAIN, 12));
        
     // Sự kiện click vào table
        tblStudent.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblStudent.getSelectedRow();
                if (row >= 0) {
                    txtID.setText(tableModel.getValueAt(row, 0).toString());
                    txtTen.setText(tableModel.getValueAt(row, 1).toString());
                    txtTuoi.setText(tableModel.getValueAt(row, 2).toString());
                    txtDiaChi.setText(tableModel.getValueAt(row, 3).toString());
                    txtGPA.setText(tableModel.getValueAt(row, 4).toString());
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(tblStudent);
        scrollPane.setBounds(20, 250, 850, 350);
        contentPane.add(scrollPane);
    }
    
    /**
     * Load dữ liệu từ database
     */
    private void loadData() {
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Chưa kết nối database!");
            return;
        }
        
        tableModel.setRowCount(0); // Xóa dữ liệu cũ
        
        try {
            String sql = "SELECT * FROM student";
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("id"));
                row.add(rs.getString("Ten"));
                row.add(rs.getInt("age"));
                row.add(rs.getString("address"));
                row.add(rs.getFloat("gpa"));
                
                tableModel.addRow(row);
            }
            
            rs.close();
            System.out.println("Đã load " + tableModel.getRowCount() + " sinh viên");
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi load dữ liệu: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Thêm sinh viên mới
     */
    private void addStudent() {
        if (!validateInput()) return;
        
        try {
            String sql = "INSERT INTO student (id, Ten, age, address, gpa) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, Integer.parseInt(txtID.getText().trim())); // id là INT
            pstmt.setString(2, txtTen.getText().trim());               // Ten là VARCHAR
            pstmt.setInt(3, Integer.parseInt(txtTuoi.getText().trim()));
            pstmt.setString(4, txtDiaChi.getText().trim());
            pstmt.setBigDecimal(5, new java.math.BigDecimal(txtGPA.getText().trim())); // gpa là DECIMAL
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Thêm sinh viên thành công!");
                loadData();
                clearFields();
            }
            
            pstmt.close();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi thêm sinh viên: " + e.getMessage());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Tuổi và GPA phải là số!");
        }
    }
    
    /**
     * Cập nhật sinh viên
     */
    private void updateStudent() {
        if (txtID.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chọn sinh viên để sửa!");
            return;
        }
        
        if (!validateInput()) return;
        
        try {
            String sql = "UPDATE student SET Ten = ?, age = ?, address = ?, gpa = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, txtTen.getText().trim());
            pstmt.setInt(2, Integer.parseInt(txtTuoi.getText().trim()));
            pstmt.setString(3, txtDiaChi.getText().trim());
            pstmt.setBigDecimal(4, new java.math.BigDecimal(txtGPA.getText().trim()));
            pstmt.setInt(5, Integer.parseInt(txtID.getText().trim()));
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy sinh viên!");
            }
            
            pstmt.close();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật: " + e.getMessage());
        }
    }
    
    /**
     * Xóa sinh viên
     */
    private void deleteStudent() {
        if (txtID.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chọn sinh viên để xóa!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn xóa sinh viên này?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        try {
            String sql = "DELETE FROM student WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, Integer.parseInt(txtID.getText().trim()));
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Đã xóa sinh viên!");
                loadData();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy sinh viên!");
            }
            
            pstmt.close();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi xóa: " + e.getMessage());
        }
    }
    
    /**
     * Kiểm tra dữ liệu nhập
     */
    private boolean validateInput() {
    	if (txtID.getText().trim().isEmpty() ||
                txtTen.getText().trim().isEmpty() ||
                txtTuoi.getText().trim().isEmpty() ||
                txtDiaChi.getText().trim().isEmpty() ||
                txtGPA.getText().trim().isEmpty()) {
                
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
                return false;
            }
        
        try {
            int age = Integer.parseInt(txtTuoi.getText().trim());
            float gpa = Float.parseFloat(txtGPA.getText().trim());
            
            if (age < 0 || age > 100) {
                JOptionPane.showMessageDialog(this, "Tuổi phải từ 0-100!");
                return false;
            }
            
            if (gpa < 0 || gpa > 10) {
                JOptionPane.showMessageDialog(this, "GPA phải từ 0-10!");
                return false;
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Tuổi và GPA phải là số!");
            return false;
        }
        
        return true;
    }
    
    /**
     * Xóa trắng các field
     */
    private void clearFields() {
    	 txtID.setText("");
         txtTen.setText("");
         txtTuoi.setText("");
         txtDiaChi.setText("");
         txtGPA.setText("");
        tblStudent.clearSelection();
    }
    
    /**
     * Đóng kết nối khi đóng frame
     */
    @Override
    public void dispose() {
        // ĐÓNG CONNECTION BẰNG LỚP MySQLConnection
        MySQLConnection.closeConnection(conn);
        
        try {
            if (stmt != null) stmt.close();
            if (pstmt != null) pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        super.dispose();
    }
}