package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import models.Client;
import org.bson.Document;
import org.bson.conversions.Bson;
import utils.DatabaseConnection;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the 'clients' collection in MongoDB.
 * Handles all CRUD operations for Client documents.
 */
public class ClientDAO {

    private MongoCollection<Document> collection;

    public ClientDAO() {
        MongoDatabase database = DatabaseConnection.getInstance().getDatabase();
        if (database != null) {
            this.collection = database.getCollection("clients");
        } else {
            System.err.println("[ClientDAO] Cannot initialize: No database connection.");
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

    public boolean addClient(Client client) {
        if (collection == null) return false;

        try {
            int newId = getNextId();
            Document doc = new Document("id", newId)
                    .append("name", client.getName())
                    .append("email", client.getEmail())
                    .append("phone", client.getPhone())
                    .append("address", client.getAddress());

            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("[ClientDAO] Error adding client: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateClient(Client client) {
        if (collection == null) return false;

        try {
            Bson filter = Filters.eq("id", client.getId());
            Bson updates = Updates.combine(
                    Updates.set("name", client.getName()),
                    Updates.set("email", client.getEmail()),
                    Updates.set("phone", client.getPhone()),
                    Updates.set("address", client.getAddress())
            );

            UpdateResult result = collection.updateOne(filter, updates);
            return result.getModifiedCount() > 0;
        } catch (Exception e) {
            System.err.println("[ClientDAO] Error updating client: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteClient(int id) {
        if (collection == null) return false;

        try {
            Bson filter = Filters.eq("id", id);
            DeleteResult result = collection.deleteOne(filter);
            return result.getDeletedCount() > 0;
        } catch (Exception e) {
            System.err.println("[ClientDAO] Error deleting client: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public List<Client> getAllClients() {
        List<Client> clients = new ArrayList<>();
        if (collection == null) return clients;

        try {
            for (Document doc : collection.find().sort(new Document("id", 1))) {
                Client client = new Client();
                client.setId(doc.getInteger("id"));
                client.setName(doc.getString("name"));
                client.setEmail(doc.getString("email"));
                client.setPhone(doc.getString("phone"));
                client.setAddress(doc.getString("address"));
                clients.add(client);
            }
        } catch (Exception e) {
            System.err.println("[ClientDAO] Error fetching clients: " + e.getMessage());
            e.printStackTrace();
        }

        return clients;
    }

    public Client getClientById(int id) {
        if (collection == null) return null;

        try {
            Document doc = collection.find(Filters.eq("id", id)).first();
            if (doc != null) {
                Client client = new Client();
                client.setId(doc.getInteger("id"));
                client.setName(doc.getString("name"));
                client.setEmail(doc.getString("email"));
                client.setPhone(doc.getString("phone"));
                client.setAddress(doc.getString("address"));
                return client;
            }
        } catch (Exception e) {
            System.err.println("[ClientDAO] Error fetching client by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}
