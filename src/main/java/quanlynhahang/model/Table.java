package quanlynhahang.model;

public class Table {
    private String id;
    private String name;
    private String status;

    // Constructor mặc định
    public Table() {
    }

    // Constructor đầy đủ tham số
    public Table(String id, String name, String status) {
        this.id = id;
        this.name = name;
        this.status = status;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getStatus() {
        return status;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Table{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}