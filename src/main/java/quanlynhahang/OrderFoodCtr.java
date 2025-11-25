package quanlynhahang;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import quanlynhahang.model.Food;
import quanlynhahang.model.Order;
import quanlynhahang.model.OrderFood;
import quanlynhahang.model.Table;
import quanlynhahang.model.User;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class OrderFoodCtr extends Application {
    private static final DAO dao = new DAO();
    private static final User staffOrder = dao.getUser(1); // Nhân viên phục vụ cố định

    @FXML
    private ComboBox<String> tableComboBox;

    @FXML
    private TextField customerNameField;

    @FXML
    private TableView<OrderFood> menuFood;

    @FXML
    private TableColumn<OrderFood, String> foodNameColumn;

    @FXML
    private TableColumn<OrderFood, Integer> quantityColumn;

    @FXML
    private TableColumn<OrderFood, Integer> priceColumn;

    @FXML
    private Button actionButton; // Nút tạo đơn hoặc thanh toán

    @FXML
    private Label totalPriceLabel; // Hiển thị tổng tiền tạm tính
    @FXML
    private VBox foodMenuVBox; // Vùng chứa danh sách món ăn

    private Table selectedTable; // Bàn được chọn
    private Order currentOrder; // Đơn hàng hiện tại
    private List<Table> tables; // Danh sách bàn được lưu trong bộ nhớ

    @FXML
    public void initialize() {
        loadTables(); // Tải danh sách bàn từ DB
        loadFoodMenu(); // Tải danh sách món ăn từ DB

        // Cấu hình các cột trong bảng menuFood
        foodNameColumn.setCellValueFactory(cellData -> {
            // Lấy tên món từ foodID (truy vấn từ DB)
            String foodName = dao.getFoodNameById(cellData.getValue().getFoodID());
            return new ReadOnlyStringWrapper(foodName);
        });

        quantityColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().getQuantity()));

        priceColumn.setCellValueFactory(cellData -> {
            // Tính tiền tạm tính (quantity * price)
            int quantity = cellData.getValue().getQuantity();
            int price = dao.getFoodPriceById(cellData.getValue().getFoodID());
            return new ReadOnlyObjectWrapper<>(quantity * price);
        });

        tableComboBox.setOnAction(event -> handleTableSelection());
        actionButton.setOnAction(event -> handleActionButton());
    }

    private void loadTables() {
        this.tables = dao.getListTable(); // Lấy danh sách bàn từ DB
        tableComboBox.getItems().clear();
        for (Table table : tables) {
            tableComboBox.getItems().add(table.getName());
        }
    }

    private void loadFoodMenu() {
        List<Food> foods = dao.getListFood(); // Lấy danh sách món ăn từ DB
        foodMenuVBox.getChildren().clear();

        for (Food food : foods) {
            HBox foodRow = new HBox(10);
            Label foodLabel = new Label(food.getName() + ": " + food.getPrice() + " VND");
            TextField quantityField = new TextField();
            quantityField.setPromptText("Nhập số lượng");
            Button orderButton = new Button("GỌI");
            orderButton.setOnAction(event -> handleOrderFood(food, quantityField));

            foodRow.getChildren().addAll(foodLabel, quantityField, orderButton);
            foodMenuVBox.getChildren().add(foodRow);
        }
    }

    private void handleTableSelection() {
        String selectedTableName = tableComboBox.getValue();

        // Tìm đối tượng Table tương ứng trong danh sách tables
        selectedTable = tables.stream()
                .filter(table -> table.getName().equals(selectedTableName))
                .findFirst()
                .orElse(null);

        if (selectedTable == null) {
            showAlert("Không tìm thấy bàn được chọn.");
            return;
        }

        // Lấy đơn hàng hiện tại của bàn
        currentOrder = dao.getOrderByTableAndStatus(selectedTable.getId(), "chưa thanh toán");

        if (currentOrder == null) {
            // Bàn trống, hiển thị nút "Tạo đơn"
            actionButton.setText("Tạo đơn");
            customerNameField.setEditable(true);
            menuFood.getItems().clear();
            totalPriceLabel.setText("Tổng tiền tạm tính: 0 VND");
        } else {
            // Bàn đang được sử dụng, hiển thị nút "Thanh toán"
            actionButton.setText("Thanh toán");
            customerNameField.setText(currentOrder.getCustomerName());
            customerNameField.setEditable(false);

            // Hiển thị danh sách món đã gọi
            List<OrderFood> orderFoods = currentOrder.getOrderFoods();
            menuFood.getItems().clear();
            menuFood.getItems().addAll(orderFoods);

            // Cập nhật tổng tiền tạm tính
            updateTotalPrice(orderFoods);
        }
    }

    private void updateTotalPrice(List<OrderFood> orderFoods) {
        int totalPrice = 0;
        for (OrderFood orderFood : orderFoods) {
            int price = dao.getFoodPriceById(orderFood.getFoodID());
            totalPrice += price * orderFood.getQuantity();
        }
        totalPriceLabel.setText("Tổng tiền tạm tính: " + totalPrice + " VND");
    }

    private void handleOrderFood(Food food, TextField quantityField) {
        if (currentOrder == null) {
            showAlert("Vui lòng tạo đơn trước khi gọi món.");
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityField.getText());
            dao.saveOrderFood(food.getId(), currentOrder.getId(), quantity);

            // Tải lại danh sách món đã gọi
            List<OrderFood> updatedOrderFoods = dao.getOrderFoodsByOrderID(currentOrder.getId());
            menuFood.getItems().clear();
            menuFood.getItems().addAll(updatedOrderFoods);

            // Cập nhật tổng tiền tạm tính
            updateTotalPrice(updatedOrderFoods);

            showAlert("Đã thêm món " + food.getName() + " vào đơn hàng.");
        } catch (NumberFormatException e) {
            showAlert("Số lượng không hợp lệ.");
        }
    }

    private void handleActionButton() {
        if ("Tạo đơn".equals(actionButton.getText())) {
            String customerName = customerNameField.getText();
            if (customerName.isEmpty()) {
                showAlert("Vui lòng nhập tên khách hàng.");
                return;
            }

            dao.createOrder(selectedTable.getId(), customerName, staffOrder.getId());
            dao.updateTableStatus(selectedTable.getId(), "occupied"); // Đổi trạng thái bàn thành đang sử dụng
            handleTableSelection(); // Cập nhật lại giao diện
        } else if ("Thanh toán".equals(actionButton.getText())) {
            dao.updateOrderStatus(currentOrder.getId(), "đã thanh toán");
            dao.updateTableStatus(selectedTable.getId(), "available"); // Đổi trạng thái bàn thành còn trống
            handleTableSelection(); // Cập nhật lại giao diện
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setContentText(message);
        alert.show();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/quanlynhahang/OrderFoodFrm.fxml"));
        Parent root = loader.load();
        primaryStage.setTitle("Quản lý nhà hàng");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}