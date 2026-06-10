package models;

import java.util.ArrayList;
import java.util.List;

/**
 * POJO representing a client order in the GreenLoop ERP system.
 * Maps to the 'orders' collection in MongoDB.
 */
public class Order {

    private int id;
    private int clientId;
    private String clientName;
    private String orderDate;
    private double totalAmount;
    private String status; // Pending, Dispatched, Delivered
    private int deliveryAgentId;
    private String deliveryAgentName;
    private List<OrderItem> items;

    public Order() {
        this.items = new ArrayList<>();
    }

    public Order(int id, int clientId, String clientName, String orderDate, double totalAmount, String status) {
        this.id = id;
        this.clientId = clientId;
        this.clientName = clientName;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.status = status;
        this.items = new ArrayList<>();
    }

    // ==================== Getters ====================

    public int getId() {
        return id;
    }

    public int getClientId() {
        return clientId;
    }

    public String getClientName() {
        return clientName;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public int getDeliveryAgentId() {
        return deliveryAgentId;
    }

    public String getDeliveryAgentName() {
        return deliveryAgentName;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    // ==================== Setters ====================

    public void setId(int id) {
        this.id = id;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setDeliveryAgentId(int deliveryAgentId) {
        this.deliveryAgentId = deliveryAgentId;
    }

    public void setDeliveryAgentName(String deliveryAgentName) {
        this.deliveryAgentName = deliveryAgentName;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", clientId=" + clientId +
                ", clientName='" + clientName + '\'' +
                ", orderDate='" + orderDate + '\'' +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                ", deliveryAgentId=" + deliveryAgentId +
                '}';
    }
}
