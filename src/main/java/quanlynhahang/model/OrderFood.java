package quanlynhahang.model;

public class OrderFood {
    private int id;
    private String foodID;
    private String orderID;
    private int quantity;
    private int totalsPrice;

    // Constructor mặc định
    public OrderFood() {
    }

    // Constructor đầy đủ tham số
    public OrderFood(int id, String foodID, String orderID, int quantity, int totalsPrice) {
        this.id = id;
        this.foodID = foodID;
        this.orderID = orderID;
        this.quantity = quantity;
        this.totalsPrice = totalsPrice;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getFoodID() {
        return foodID;
    }

    public String getOrderID() {
        return orderID;
    }

    public int getQuantity() {
        return quantity;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setFoodID(String foodID) {
        this.foodID = foodID;
    }

    public void setOrderID(String orderID) {
        this.orderID = orderID;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "OrderFood{" +
                "id=" + id +
                ", foodID='" + foodID + '\'' +
                ", orderID='" + orderID + '\'' +
                ", quantity=" + quantity +
                '}';
    }

    public int getTotalsPrice() {
        return totalsPrice;
    }

    public void setTotalsPrice(int totalsPrice) {
        this.totalsPrice = totalsPrice;
    }
}