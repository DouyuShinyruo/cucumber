package io.github.shinyruo.hellocucumber.agent;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import lombok.Getter;
import lombok.extern.log4j.Log4j2;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

@Getter
@Log4j2
public class MongoAgent extends AbstractAgent {

    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 27017;
    private static final String DEFAULT_CONNECTION_STRING = "mongodb://localhost:27017";

    private MongoClient mongoClient;
    private final String connectionString;

    public MongoAgent(String agentName, Properties properties) {
        super(agentName, properties);
        this.connectionString = properties.getProperty("connectionString",
                properties.getProperty("host", DEFAULT_HOST) + ":" +
                properties.getProperty("port", String.valueOf(DEFAULT_PORT)));
    }

    public void connect() {
        String fullConnectionString = connectionString;
        if (!fullConnectionString.startsWith("mongodb://") && !fullConnectionString.startsWith("mongodb+srv://")) {
            fullConnectionString = "mongodb://" + fullConnectionString;
        }
        this.mongoClient = MongoClients.create(fullConnectionString);
        log.info("MongoAgent {} connected to {}", getAgentName(), fullConnectionString);
    }

    public void disconnect() {
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
            log.info("MongoAgent {} disconnected", getAgentName());
        }
    }

    public MongoDatabase getDatabase(String dbName) {
        if (mongoClient == null) {
            throw new IllegalStateException("MongoClient is not connected. Call connect() first.");
        }
        return mongoClient.getDatabase(dbName);
    }

    public String insertOne(String dbName, String collectionName, String jsonDocument) {
        MongoDatabase database = getDatabase(dbName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        Document document = Document.parse(jsonDocument);
        InsertOneResult result = collection.insertOne(document);
        log.info("Inserted document into {}.{} with id: {}", dbName, collectionName, result.getInsertedId());
        return result.getInsertedId().toString();
    }

    public String findOne(String dbName, String collectionName, String jsonFilter) {
        MongoDatabase database = getDatabase(dbName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        Bson filter = parseFilter(jsonFilter);
        Document result = collection.find(filter).first();
        if (result == null) {
            log.info("No document found in {}.{} matching filter: {}", dbName, collectionName, jsonFilter);
            return null;
        }
        String jsonResult = result.toJson();
        log.info("Found document in {}.{}: {}", dbName, collectionName, jsonResult);
        return jsonResult;
    }

    public List<String> find(String dbName, String collectionName, String jsonFilter) {
        MongoDatabase database = getDatabase(dbName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        Bson filter = parseFilter(jsonFilter);
        List<String> results = new ArrayList<>();
        for (Document doc : collection.find(filter)) {
            results.add(doc.toJson());
        }
        log.info("Found {} documents in {}.{} matching filter: {}", results.size(), dbName, collectionName, jsonFilter);
        return results;
    }

    public long deleteOne(String dbName, String collectionName, String jsonFilter) {
        MongoDatabase database = getDatabase(dbName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        Bson filter = parseFilter(jsonFilter);
        DeleteResult result = collection.deleteOne(filter);
        log.info("Deleted {} document(s) from {}.{} matching filter: {}", result.getDeletedCount(), dbName, collectionName, jsonFilter);
        return result.getDeletedCount();
    }

    public long updateOne(String dbName, String collectionName, String jsonFilter, String jsonUpdate) {
        MongoDatabase database = getDatabase(dbName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        Bson filter = parseFilter(jsonFilter);
        Bson update = Document.parse(jsonUpdate);
        UpdateResult result = collection.updateOne(filter, update);
        log.info("Updated {} document(s) in {}.{} matching filter: {}", result.getModifiedCount(), dbName, collectionName, jsonFilter);
        return result.getModifiedCount();
    }

    public List<String> aggregate(String dbName, String collectionName, String pipelineJson) {
        MongoDatabase database = getDatabase(dbName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        List<? extends Bson> pipeline = Document.parse(pipelineJson).getList("pipeline", Document.class);
        List<String> results = new ArrayList<>();
        for (Document doc : collection.aggregate(pipeline)) {
            results.add(doc.toJson());
        }
        log.info("Aggregation on {}.{} returned {} results", dbName, collectionName, results.size());
        return results;
    }

    public List<String> findWithSort(String dbName, String collectionName, String jsonFilter, String sortJson) {
        MongoDatabase database = getDatabase(dbName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        Bson filter = parseFilter(jsonFilter);
        Bson sort = Document.parse(sortJson);
        List<String> results = new ArrayList<>();
        for (Document doc : collection.find(filter).sort(sort)) {
            results.add(doc.toJson());
        }
        log.info("Found {} sorted documents in {}.{} matching filter: {}", results.size(), dbName, collectionName, jsonFilter);
        return results;
    }

    public long countDocuments(String dbName, String collectionName) {
        MongoDatabase database = getDatabase(dbName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        long count = collection.countDocuments();
        log.info("Collection {}.{} has {} documents", dbName, collectionName, count);
        return count;
    }

    private Bson parseFilter(String jsonFilter) {
        if (jsonFilter == null || jsonFilter.trim().isEmpty() || "{}".equals(jsonFilter.trim())) {
            return new Document();
        }
        return Document.parse(jsonFilter);
    }

    @Override
    public void cleanup() {
        disconnect();
    }
}
