package models;

/**
 * POJO representing an inventory/stock item in the GreenLoop ERP system.
 * Tracks quantity on hand and reorder levels for products.
 * Maps to the 'inventory' collection in MongoDB.
 */
public class Inventory {

    private int id;
    private int productId;
    private String productName;
    private int quantityOnHand;
    private int reorderLevel;
    private String supplier;

    public Inventory() {
    }

    public Inventory(int id, int productId, String productName, int quantityOnHand, int reorderLevel, String supplier) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.quantityOnHand = quantityOnHand;
        this.reorderLevel = reorderLevel;
        this.supplier = supplier;
    }

    // ==================== Getters ====================

    public int getId() {
        return id;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantityOnHand() {
        return quantityOnHand;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public String getSupplier() {
        return supplier;
    }

    // ==================== Setters ====================

    public void setId(int id) {
        this.id = id;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setQuantityOnHand(int quantityOnHand) {
        this.quantityOnHand = quantityOnHand;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    @Override
    public String toString() {
        return "Inventory{" +
                "id=" + id +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantityOnHand=" + quantityOnHand +
                ", reorderLevel=" + reorderLevel +
                ", supplier='" + supplier + '\'' +
                '}';
    }
}
