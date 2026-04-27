package com.gate.entity;

/**
 * Abstract class representing a generic person with a face.
 * Demonstrates Abstraction and Encapsulation.
 */
public abstract class FaceEntity {
    private String id;
    private String name;
    // We use a flat double array to represent a compressed face feature vector
    private double[] faceEncoding;

    // Default constructor needed for Gson serialization
    public FaceEntity() {
    }

    public FaceEntity(String id, String name, double[] faceEncoding) {
        this.id = id;
        this.name = name;
        this.faceEncoding = faceEncoding;
    }

    // Encapsulation: Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double[] getFaceEncoding() {
        return faceEncoding;
    }

    public void setFaceEncoding(double[] faceEncoding) {
        this.faceEncoding = faceEncoding;
    }
}
