package utils;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

/**
 * Singleton class to manage MongoDB connections for GreenLoop ERP.
 * Provides a single shared MongoDatabase instance for 'greenloop_db'.
 */
public class DatabaseConnection {

    private static DatabaseConnection instance;
    private MongoClient mongoClient;
    private MongoDatabase database;

    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "greenloop_db";

    /**
     * Private constructor to prevent external instantiation.
     * Establishes a connection to MongoDB.
     */
    private DatabaseConnection() {
        try {
            mongoClient = MongoClients.create(CONNECTION_STRING);
            database = mongoClient.getDatabase(DATABASE_NAME);
            System.out.println("[DatabaseConnection] Successfully connected to MongoDB database: " + DATABASE_NAME);
        } catch (Exception e) {
            System.err.println("[DatabaseConnection] Failed to connect to MongoDB.");
            System.err.println("[DatabaseConnection] Connection String: " + CONNECTION_STRING);
            System.err.println("[DatabaseConnection] Please verify that MongoDB is running on localhost:27017.");
            e.printStackTrace();
        }
    }

    /**
     * Returns the single instance of DatabaseConnection.
     * Creates the instance on first call (lazy initialization).
     *
     * @return the singleton DatabaseConnection instance
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Returns the active MongoDB database instance.
     *
     * @return the MongoDatabase object, or null if connection failed
     */
    public MongoDatabase getDatabase() {
        return database;
    }

    /**
     * Closes the MongoDB client connection gracefully.
     * Should be called on application shutdown.
     */
    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("[DatabaseConnection] MongoDB connection closed.");
        }
    }
}
