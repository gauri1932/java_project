package com.gate.service;

import com.gate.entity.AuthorizedPerson;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Acts as the Data Access layer and Facial matching service.
 * Demonstrates Polymorphism (implements FaceRecognizer).
 */
public class FaceDatabase implements FaceRecognizer {
    private List<AuthorizedPerson> persons;
    private final String dbFilePath;
    private final Gson gson;
    private static final double SIMILARITY_THRESHOLD = 0.85; // A threshold for cosine similarity

    public FaceDatabase(String dbFilePath) {
        this.dbFilePath = dbFilePath;
        this.persons = new ArrayList<>();
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        loadDatabase();
    }

    /**
     * Loads the JSON database into the 'persons' list.
     */
    private void loadDatabase() {
        try (FileReader reader = new FileReader(dbFilePath)) {
            Type listType = new TypeToken<ArrayList<AuthorizedPerson>>(){}.getType();
            List<AuthorizedPerson> loaded = gson.fromJson(reader, listType);
            if (loaded != null) {
                persons.addAll(loaded);
            }
            System.out.println("Database loaded: " + persons.size() + " authorized persons.");
        } catch (IOException e) {
            System.out.println("No existing database found at " + dbFilePath + ". Starting fresh.");
        }
    }

    /**
     * Saves the current 'persons' list to the JSON database.
     */
    public void saveDatabase() {
        try (FileWriter writer = new FileWriter(dbFilePath)) {
            gson.toJson(persons, writer);
            System.out.println("Database saved successfully.");
        } catch (IOException e) {
            System.err.println("Error saving database: " + e.getMessage());
        }
    }

    public void addPerson(AuthorizedPerson person) {
        persons.add(person);
        saveDatabase();
    }

    public List<AuthorizedPerson> getAllPersons() {
        return persons;
    }

    /**
     * Polymorphic implementation of recognize.
     * Uses Cosine Similarity to compare the incoming face encoding with DB.
     */
    @Override
    public AuthorizedPerson recognize(double[] query) {
        if (query == null || persons.isEmpty()) {
            return null;
        }

        AuthorizedPerson bestMatch = null;
        double highestSimilarity = -1.0;

        for (AuthorizedPerson person : persons) {
            double similarity = calculateCosineSimilarity(query, person.getFaceEncoding());
            if (similarity > highestSimilarity) {
                highestSimilarity = similarity;
                bestMatch = person;
            }
        }

        if (highestSimilarity >= SIMILARITY_THRESHOLD) {
            System.out.println("Matched! Similarity score: " + highestSimilarity);
            return bestMatch;
        }
        
        System.out.println("No match found. Best similarity was only: " + highestSimilarity);
        return null; // No match found above threshold
    }

    /**
     * Helper method to calculate cosine similarity between two vectors.
     */
    private double calculateCosineSimilarity(double[] vectorA, double[] vectorB) {
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        // Ensure arrays are same length, else return 0
        if (vectorA.length != vectorB.length) return 0.0;

        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += Math.pow(vectorA[i], 2);
            normB += Math.pow(vectorB[i], 2);
        }

        if (normA == 0 || normB == 0) return 0.0;

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
