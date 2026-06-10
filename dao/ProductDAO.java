package dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import models.Product;
import org.bson.Document;
import org.bson.conversions.Bson;
import utils.DatabaseConnection;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the 'products' collection in MongoDB.
 * Handles all CRUD operations for Product documents.
 */
public class ProductDAO {

    private MongoCollection<Document> collection;

    /**
     * Constructs the DAO and retrieves the 'products' collection from MongoDB.
     */
    public ProductDAO() {
        MongoDatabase database = DatabaseConnection.getInstance().getDatabase();
        if (database != null) {
            this.collection = database.getCollection("products");
        } else {
            System.err.println("[ProductDAO] Cannot initialize: No database connection.");
        }
    }

    /**
     * Generates the next sequential ID for a new product.
     * Finds the maximum existing ID and increments by 1.
     *
     * @return the next available integer ID
     */
    private int getNextId() {
        Document lastDoc = collection.find()
                .sort(new Document("id", -1))
                .first();
        if (lastDoc != null) {
            return lastDoc.getInteger("id") + 1;
        }
        return 1;
    }

    /**
     * Inserts a new product into the products collection.
     *
     * @param product the Product object to insert
     * @return true if the insert was successful, false otherwise
     */
    public boolean addProduct(Product product) {
        if (collection == null) {
            System.err.println("[ProductDAO] Cannot add product: Collection not available.");
            return false;
        }

        try {
            int newId = getNextId();
            Document doc = new Document("id", newId)
                    .append("name", product.getName())
                    .append("price", product.getPrice())
                    .append("eco_rating", product.getEcoRating());

            collection.insertOne(doc);
            return true;
        } catch (Exception e) {
            System.err.println("[ProductDAO] Error adding product: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Updates an existing product in the products collection.
     *
     * @param product the Product object with updated values (must have a valid id)
     * @return true if the update was successful, false otherwise
     */
    public boolean updateProduct(Product product) {
        if (collection == null) {
            System.err.println("[ProductDAO] Cannot update product: Collection not available.");
            return false;
        }

        try {
            Bson filter = Filters.eq("id", product.getId());
            Bson updates = Updates.combine(
                    Updates.set("name", product.getName()),
                    Updates.set("price", product.getPrice()),
                    Updates.set("eco_rating", product.getEcoRating())
            );

            UpdateResult result = collection.updateOne(filter, updates);
            return result.getModifiedCount() > 0;
        } catch (Exception e) {
            System.err.println("[ProductDAO] Error updating product: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Deletes a product from the products collection by its ID.
     *
     * @param id the ID of the product to delete
     * @return true if the deletion was successful, false otherwise
     */
    public boolean deleteProduct(int id) {
        if (collection == null) {
            System.err.println("[ProductDAO] Cannot delete product: Collection not available.");
            return false;
        }

        try {
            Bson filter = Filters.eq("id", id);
            DeleteResult result = collection.deleteOne(filter);
            return result.getDeletedCount() > 0;
        } catch (Exception e) {
            System.err.println("[ProductDAO] Error deleting product: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retrieves all products from the products collection.
     *
     * @return a List of Product objects; empty list if none found or on error
     */
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();

        if (collection == null) {
            System.err.println("[ProductDAO] Cannot fetch products: Collection not available.");
            return products;
        }

        try {
            for (Document doc : collection.find().sort(new Document("id", 1))) {
                Product product = new Product();
                product.setId(doc.getInteger("id"));
                product.setName(doc.getString("name"));
                product.setPrice(doc.getDouble("price"));
                product.setEcoRating(doc.getInteger("eco_rating"));
                products.add(product);
            }
        } catch (Exception e) {
            System.err.println("[ProductDAO] Error fetching all products: " + e.getMessage());
            e.printStackTrace();
        }

        return products;
    }
}
