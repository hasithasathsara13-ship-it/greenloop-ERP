package models;

/**
 * POJO representing a delivery agent/personnel in the GreenLoop ERP system.
 * Maps to the 'delivery_agents' collection in MongoDB.
 */
public class DeliveryAgent {

    private int id;
    private String name;
    private String phone;
    private String email;
    private String vehicleType;
    private String vehicleNumber;

    public DeliveryAgent() {
    }

    public DeliveryAgent(int id, String name, String phone, String email, String vehicleType, String vehicleNumber) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.vehicleType = vehicleType;
        this.vehicleNumber = vehicleNumber;
    }

    // ==================== Getters ====================

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    // ==================== Setters ====================

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    @Override
    public String toString() {
        return "DeliveryAgent{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", vehicleType='" + vehicleType + '\'' +
                ", vehicleNumber='" + vehicleNumber + '\'' +
                '}';
    }
}
