package com.moha.practice.managers;

import com.moha.practice.PracticePlugin;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientURI;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class DatabaseManager {

    private final PracticePlugin plugin;
    private MongoClient mongoClient;
    private MongoDatabase database;

    public DatabaseManager(PracticePlugin plugin) {
        this.plugin = plugin;
        connect();
    }

    private void connect() {
        String uri = plugin.getConfig().getString("mongodb.uri", "mongodb://localhost:27017");
        String dbName = plugin.getConfig().getString("mongodb.database", "moha_practice");

        try {
            com.mongodb.MongoClientOptions.Builder options = com.mongodb.MongoClientOptions.builder()
                    .connectTimeout(3000)
                    .serverSelectionTimeout(3000);
            
            MongoClientURI clientURI = new MongoClientURI(uri, options);
            this.mongoClient = new MongoClient(clientURI);
            this.database = mongoClient.getDatabase(dbName);
            plugin.getLogger().info("Successfully connected to MongoDB!");
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to connect to MongoDB!");
            e.printStackTrace();
        }
    }

    public MongoDatabase getDatabase() {
        return database;
    }

    public MongoCollection<Document> getPlayersCollection() {
        return database.getCollection("players");
    }

    public MongoCollection<Document> getMatchesCollection() {
        return database.getCollection("matches");
    }

    public void close() {
        if (mongoClient != null) {
            try {
                mongoClient.close();
            } catch (Throwable t) {
                // Ignore MongoDB shutdown classloading errors (NoClassDefFoundError) during plugin disable
            }
        }
    }
}
