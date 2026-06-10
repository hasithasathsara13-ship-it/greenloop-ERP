package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import models.DeliveryAgent;
import org.bson.Document;
import org.bson.conversions.Bson;
import utils.DatabaseConnection;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the 'delivery_agents' collection in MongoDB.
 * Handles all CRUD operations for DeliveryAgent documents.
 */
public class DeliveryAgentDAO {

    private MongoCollection<Document> collection;

    public DeliveryAgentDAO() {
        MongoDatabase database = DatabaseConnection.getInstance().getDatabase();
        if (database != null) {
            this.collection = database.getCollection("delivery_agents");
        } else {
            System.err.println("[DeliveryAgentDAO] Cannot initialize: No database connection.");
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

    public boolean addDeliveryAgent(DeliveryAgent agent) {
        if (collection == null) return false;

        try {
            int newId = getNextId();
            Document doc = new Document("id", newId)
                    .append("name", agent.getName())
                    .append("phone", agent.getPhone())
                    .append("email", agent.getEmail())
                    .append("vehicle_type", agent.getVehicleType())
                    .append("vehicle_number", agent.getVehicleNumber());

            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("[DeliveryAgentDAO] Error adding agent: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateDeliveryAgent(DeliveryAgent agent) {
        if (collection == null) return false;

        try {
            Bson filter = Filters.eq("id", agent.getId());
            Bson updates = Updates.combine(
                    Updates.set("name", agent.getName()),
                    Updates.set("phone", agent.getPhone()),
                    Updates.set("email", agent.getEmail()),
                    Updates.set("vehicle_type", agent.getVehicleType()),
                    Updates.set("vehicle_number", agent.getVehicleNumber())
            );

            UpdateResult result = collection.updateOne(filter, updates);
            return result.getModifiedCount() > 0;
        } catch (Exception e) {
            System.err.println("[DeliveryAgentDAO] Error updating agent: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteDeliveryAgent(int id) {
        if (collection == null) return false;

        try {
            Bson filter = Filters.eq("id", id);
            DeleteResult result = collection.deleteOne(filter);
            return result.getDeletedCount() > 0;
        } catch (Exception e) {
            System.err.println("[DeliveryAgentDAO] Error deleting agent: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public List<DeliveryAgent> getAllDeliveryAgents() {
        List<DeliveryAgent> agents = new ArrayList<>();
        if (collection == null) return agents;

        try {
            for (Document doc : collection.find().sort(new Document("id", 1))) {
                DeliveryAgent agent = new DeliveryAgent();
                agent.setId(doc.getInteger("id"));
                agent.setName(doc.getString("name"));
                agent.setPhone(doc.getString("phone"));
                agent.setEmail(doc.getString("email"));
                agent.setVehicleType(doc.getString("vehicle_type"));
                agent.setVehicleNumber(doc.getString("vehicle_number"));
                agents.add(agent);
            }
        } catch (Exception e) {
            System.err.println("[DeliveryAgentDAO] Error fetching agents: " + e.getMessage());
            e.printStackTrace();
        }

        return agents;
    }

    public DeliveryAgent getDeliveryAgentById(int id) {
        if (collection == null) return null;

        try {
            Document doc = collection.find(Filters.eq("id", id)).first();
            if (doc != null) {
                DeliveryAgent agent = new DeliveryAgent();
                agent.setId(doc.getInteger("id"));
                agent.setName(doc.getString("name"));
                agent.setPhone(doc.getString("phone"));
                agent.setEmail(doc.getString("email"));
                agent.setVehicleType(doc.getString("vehicle_type"));
                agent.setVehicleNumber(doc.getString("vehicle_number"));
                return agent;
            }
        } catch (Exception e) {
            System.err.println("[DeliveryAgentDAO] Error fetching agent by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}
