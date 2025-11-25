package quanlynhahang.model;

import java.util.List;

public class Order {
    private int id;
    private String customerName;
    private List<OrderFood> orderFoods;
    private String table;
    private User staffOrder;
    private String status;

    // Constructor mặc định
    public Order() {
    }

    // Constructor đầy đủ tham số
    public Order(int id, String customerName, List<OrderFood> orderFoods, String table, User staffOrder,
            String status) {
        this.id = id;
        this.customerName = customerName;
        this.orderFoods = orderFoods;
        this.table = table;
        this.staffOrder = staffOrder;
        this.status = status;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getTable() {
        return table;
    }

    public User getStaffOrder() {
        return staffOrder;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setTable(String table) {
        this.table = table;
    }

    public void setStaffOrder(User staffOrder) {
        this.staffOrder = staffOrder;
    }

    @Override
    public String toString() {
        return "Order [id=" + id + ", customerName=" + customerName + ", orderFoods=" + orderFoods + ", table=" + table
                + ", staffOrder=" + staffOrder + ", status=" + status + "]";
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<OrderFood> getOrderFoods() {
        return orderFoods;
    }

    public void setOrderFoods(List<OrderFood> orderFoods) {
        this.orderFoods = orderFoods;
    }
}