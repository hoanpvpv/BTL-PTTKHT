package quanlynhahang;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import quanlynhahang.model.Food;
import quanlynhahang.model.Order;
import quanlynhahang.model.OrderFood;
import quanlynhahang.model.Table;
import quanlynhahang.model.User;

public class DAO {
    private Connection conn;
    private static final String URL = "jdbc:mysql://localhost:3306/quanlynhahang";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "123456";

    // Constructor
    public DAO() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }

    // Lấy danh sách Food
    public List<Food> getListFood() {
        List<Food> foodList = new ArrayList<>();
        String sql = "SELECT * FROM Food";

        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Food food = new Food(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getLong("price"),
                        rs.getString("category"),
                        rs.getString("description"));
                foodList.add(food);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return foodList;
    }

    // Lưu đơn hàng thực phẩm
    public void saveOrderFood(int foodID, int orderID, int quantity) {
        String sql = "INSERT INTO OrderFood (foodID, orderID, quantity) VALUES (?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, foodID);
            ps.setInt(2, orderID);
            ps.setInt(3, quantity);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Lấy danh sách bàn theo trạng thái
    public List<Table> getListTable() {
        List<Table> tableList = new ArrayList<>();
        String sql = "SELECT * FROM `Table`";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                // Tạo đối tượng Table từ kết quả truy vấn
                Table table = new Table(
                        rs.getString("id"), // ID của bàn
                        rs.getString("name"), // Tên bàn
                        rs.getString("status") // Trạng thái bàn
                );
                tableList.add(table);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return tableList;
    }

    // Lấy User theo ID
    public User getUser(int userID) {
        String sql = "SELECT * FROM User WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userID);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getString("username"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public Order getOrderByTableAndStatus(String tableID, String status) {
        String sql = "SELECT * FROM `Order` WHERE tableID = ? AND status = ?";
        Order order = null;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tableID);
            ps.setString(2, status);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int orderID = rs.getInt("id");
                order = new Order(
                        orderID,
                        rs.getString("CustomerName"),
                        getOrderFoodsByOrderID(orderID), // Lấy danh sách OrderFood
                        rs.getString("tableID"),
                        getUser(rs.getInt("staffOrderID")), // Lấy thông tin nhân viên phục vụ
                        rs.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return order;
    }

    public String getFoodNameById(String foodID) {
        String sql = "SELECT name FROM Food WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, foodID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int getFoodPriceById(String foodID) {
        String sql = "SELECT price FROM Food WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, foodID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("price");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<OrderFood> getOrderFoodsByOrderID(int orderID) {
        List<OrderFood> orderFoods = new ArrayList<>();
        String sql = "SELECT * FROM OrderFood WHERE orderID = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderID);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                OrderFood orderFood = new OrderFood(
                        rs.getInt("id"),
                        rs.getString("foodID"),
                        rs.getString("orderID"),
                        rs.getInt("quantity"),
                        rs.getInt("totalsPrice"));
                orderFoods.add(orderFood);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orderFoods;
    }

    public void createOrder(String tableID, String customerName, int staffOrderID) {
        String sql = "INSERT INTO `Order` (CustomerName, tableID, staffOrderID, status) VALUES (?, ?, ?, 'chưa thanh toán')";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerName);
            ps.setString(2, tableID);
            ps.setInt(3, staffOrderID);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateTableStatus(String tableID, String status) {
        String sql = "UPDATE `Table` SET status = ? WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, tableID);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateOrderStatus(int orderID, String status) {
        String sql = "UPDATE `Order` SET status = ? WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderID);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Đóng kết nối
    public void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}