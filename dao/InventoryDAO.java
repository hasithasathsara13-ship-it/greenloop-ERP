package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import models.Inventory;
import org.bson.Document;
import org.bson.conversions.Bson;
import utils.DatabaseConnection;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the 'inventory' collection in MongoDB.
 * Handles CRUD operations and stock tracking for inventory items.
 */
public class InventoryDAO {

    private MongoCollection<Document> collection;

    public InventoryDAO() {
        MongoDatabase database = DatabaseConnection.getInstance().getDatabase();
        if (database != null) {
            this.collection = database.getCollection("inventory");
        } else {
            System.err.println("[InventoryDAO] Cannot initialize: No database connection.");
        }
    }

    private int getNextId() {
        Document lastDoc = collection.find()
                .sort(new Document("id", -1))
                .first();
        if (lastDoc != null) {
            return lastDoc.getInteger("id") + 1;
        }
        return 1;
    }

    public boolean addInventory(Inventory inventory) {
        if (collection == null) return false;

        try {
            int newId = getNextId();
            Document doc = new Document("id", newId)
                    .append("product_id", inventory.getProductId())
                    .append("product_name", inventory.getProductName())
                    .append("quantity_on_hand", inventory.getQuantityOnHand())
                    .append("reorder_level", inventory.getReorderLevel())
                    .append("supplier", inventory.getSupplier());

            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("[InventoryDAO] Error adding inventory: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateInventory(Inventory inventory) {
        if (collection == null) return false;

        try {
            Bson filter = Filters.eq("id", inventory.getId());
            Bson updates = Updates.combine(
                    Updates.set("product_id", inventory.getProductId()),
                    Updates.set("product_name", inventory.getProductName()),
                    Updates.set("quantity_on_hand", inventory.getQuantityOnHand()),
                    Updates.set("reorder_level", inventory.getReorderLevel()),
                    Updates.set("supplier", inventory.getSupplier())
            );

            UpdateResult result = collection.updateOne(filter, updates);
            return result.getModifiedCount() > 0;
        } catch (Exception e) {
            System.err.println("[InventoryDAO] Error updating inventory: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteInventory(int id) {
        if (collection == null) return false;

        try {
            Bson filter = Filters.eq("id", id);
            DeleteResult result = collection.deleteOne(filter);
            return result.getDeletedCount() > 0;
        } catch (Exception e) {
            System.err.println("[InventoryDAO] Error deleting inventory: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public List<Inventory> getAllInventory() {
        List<Inventory> inventoryList = new ArrayList<>();
        if (collection == null) return inventoryList;

        try {
            for (Document doc : collection.find().sort(new Document("id", 1))) {
                Inventory inventory = new Inventory();
                inventory.setId(doc.getInteger("id"));
                inventory.setProductId(doc.getInteger("product_id"));
                inventory.setProductName(doc.getString("product_name"));
                inventory.setQuantityOnHand(doc.getInteger("quantity_on_hand"));
                inventory.setReorderLevel(doc.getInteger("reorder_level"));
                inventory.setSupplier(doc.getString("supplier"));
                inventoryList.add(inventory);
            }
        } catch (Exception e) {
            System.err.println("[InventoryDAO] Error fetching inventory: " + e.getMessage());
            e.printStackTrace();
        }

        return inventoryList;
    }

    /**
     * Deducts stock for a given product by the specified quantity.
     *
     * @param productId the product ID to deduct from
     * @param quantity  the quantity to deduct
     * @return true if successful, false otherwise
     */
    public boolean deductStock(int productId, int quantity) {
        if (collection == null) return false;

        try {
            Document doc = collection.find(Filters.eq("product_id", productId)).first();
            if (doc == null) {
                System.err.println("[InventoryDAO] No inventory record found for product ID: " + productId);
                return false;
            }

            int currentQty = doc.getInteger("quantity_on_hand");
            int newQty = currentQty - quantity;
            if (newQty < 0) newQty = 0;

            Bson filter = Filters.eq("product_id", productId);
            Bson update = Updates.set("quantity_on_hand", newQty);
            collection.updateOne(filter, update);
            return true;
        } catch (Exception e) {
            System.err.println("[InventoryDAO] Error deducting stock: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Returns inventory items where quantity_on_hand is below reorder_level (low stock alerts).
     */
    public List<Inventory> getLowStockItems() {
        List<Inventory> lowStock = new ArrayList<>();
        if (collection == null) return lowStock;

        try {
            for (Document doc : collection.find().sort(new Document("id", 1))) {
                int qty = doc.getInteger("quantity_on_hand");
                int reorder = doc.getInteger("reorder_level");
                if (qty <= reorder) {
                    Inventory inventory = new Inventory();
                    inventory.setId(doc.getInteger("id"));
                    inventory.setProductId(doc.getInteger("product_id"));
                    inventory.setProductName(doc.getString("product_name"));
                    inventory.setQuantityOnHand(qty);
                    inventory.setReorderLevel(reorder);
                    inventory.setSupplier(doc.getString("supplier"));
                    lowStock.add(inventory);
                }
            }
        } catch (Exception e) {
            System.err.println("[InventoryDAO] Error fetching low stock items: " + e.getMessage());
            e.printStackTrace();
        }

        return lowStock;
    }
}
