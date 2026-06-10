package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import models.Order;
import models.OrderItem;
import org.bson.Document;
import org.bson.conversions.Bson;
import utils.DatabaseConnection;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the 'orders' collection in MongoDB.
 * Handles all CRUD operations for Order documents including embedded order items.
 */
public class OrderDAO {

    private MongoCollection<Document> collection;

    public OrderDAO() {
        MongoDatabase database = DatabaseConnection.getInstance().getDatabase();
        if (database != null) {
            this.collection = database.getCollection("orders");
        } else {
            System.err.println("[OrderDAO] Cannot initialize: No database connection.");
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

    public boolean addOrder(Order order) {
        if (collection == null) return false;

        try {
            int newId = getNextId();

            // Convert order items to list of documents
            List<Document> itemDocs = new ArrayList<>();
            for (OrderItem item : order.getItems()) {
                Document itemDoc = new Document("product_id", item.getProductId())
                        .append("product_name", item.getProductName())
                        .append("unit_price", item.getUnitPrice())
                        .append("quantity", item.getQuantity())
                        .append("line_total", item.getLineTotal());
                itemDocs.add(itemDoc);
            }

            Document doc = new Document("id", newId)
                    .append("client_id", order.getClientId())
                    .append("client_name", order.getClientName())
                    .append("order_date", order.getOrderDate())
                    .append("total_amount", order.getTotalAmount())
                    .append("status", order.getStatus())
                    .append("delivery_agent_id", order.getDeliveryAgentId())
                    .append("delivery_agent_name", order.getDeliveryAgentName())
                    .append("items", itemDocs);

            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("[OrderDAO] Error adding order: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateOrderStatus(int orderId, String status) {
        if (collection == null) return false;

        try {
            Bson filter = Filters.eq("id", orderId);
            Bson update = Updates.set("status", status);
            UpdateResult result = collection.updateOne(filter, update);
            return result.getModifiedCount() > 0;
        } catch (Exception e) {
            System.err.println("[OrderDAO] Error updating order status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean assignDeliveryAgent(int orderId, int agentId, String agentName) {
        if (collection == null) return false;

        try {
            Bson filter = Filters.eq("id", orderId);
            Bson updates = Updates.combine(
                    Updates.set("delivery_agent_id", agentId),
                    Updates.set("delivery_agent_name", agentName),
                    Updates.set("status", "Dispatched")
            );
            UpdateResult result = collection.updateOne(filter, updates);
            return result.getModifiedCount() > 0;
        } catch (Exception e) {
            System.err.println("[OrderDAO] Error assigning delivery agent: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteOrder(int id) {
        if (collection == null) return false;

        try {
            Bson filter = Filters.eq("id", id);
            DeleteResult result = collection.deleteOne(filter);
            return result.getDeletedCount() > 0;
        } catch (Exception e) {
            System.err.println("[OrderDAO] Error deleting order: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        if (collection == null) return orders;

        try {
            for (Document doc : collection.find().sort(new Document("id", -1))) {
                Order order = documentToOrder(doc);
                orders.add(order);
            }
        } catch (Exception e) {
            System.err.println("[OrderDAO] Error fetching orders: " + e.getMessage());
            e.printStackTrace();
        }

        return orders;
    }

    public Order getOrderById(int id) {
        if (collection == null) return null;

        try {
            Document doc = collection.find(Filters.eq("id", id)).first();
            if (doc != null) {
                return documentToOrder(doc);
            }
        } catch (Exception e) {
            System.err.println("[OrderDAO] Error fetching order by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Returns all orders for a specific month (format: "YYYY-MM").
     */
    public List<Order> getOrdersByMonth(String yearMonth) {
        List<Order> orders = new ArrayList<>();
        if (collection == null) return orders;

        try {
            for (Document doc : collection.find().sort(new Document("id", -1))) {
                String orderDate = doc.getString("order_date");
                if (orderDate != null && orderDate.startsWith(yearMonth)) {
                    orders.add(documentToOrder(doc));
                }
            }
        } catch (Exception e) {
            System.err.println("[OrderDAO] Error fetching orders by month: " + e.getMessage());
            e.printStackTrace();
        }

        return orders;
    }

    @SuppressWarnings("unchecked")
    private Order documentToOrder(Document doc) {
        Order order = new Order();
        order.setId(doc.getInteger("id"));
        order.setClientId(doc.getInteger("client_id", 0));
        order.setClientName(doc.getString("client_name"));
        order.setOrderDate(doc.getString("order_date"));
        order.setTotalAmount(doc.getDouble("total_amount") != null ? doc.getDouble("total_amount") : 0.0);
        order.setStatus(doc.getString("status"));
        order.setDeliveryAgentId(doc.getInteger("delivery_agent_id", 0));
        order.setDeliveryAgentName(doc.getString("delivery_agent_name"));

        // Parse embedded items
        List<Document> itemDocs = (List<Document>) doc.get("items");
        if (itemDocs != null) {
            List<OrderItem> items = new ArrayList<>();
            for (Document itemDoc : itemDocs) {
                OrderItem item = new OrderItem();
                item.setProductId(itemDoc.getInteger("product_id", 0));
                item.setProductName(itemDoc.getString("product_name"));
                item.setUnitPrice(itemDoc.getDouble("unit_price") != null ? itemDoc.getDouble("unit_price") : 0.0);
                item.setQuantity(itemDoc.getInteger("quantity", 0));
                item.setLineTotal(itemDoc.getDouble("line_total") != null ? itemDoc.getDouble("line_total") : 0.0);
                items.add(item);
            }
            order.setItems(items);
        }

        return order;
    }
}
