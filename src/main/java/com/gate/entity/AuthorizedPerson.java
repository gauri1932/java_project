package com.gate.entity;

/**
 * Concrete class representing a person that is authorized.
 * Demonstrates Inheritance from FaceEntity.
 */
public class AuthorizedPerson extends FaceEntity {
    private String accessLevel;
    private String misNumber;
    private String contactInfo;
    private String lastInTime;
    private String lastOutTime;
    private boolean inside;

    public AuthorizedPerson() {
        super();
    }

    public AuthorizedPerson(String id, String name, double[] faceEncoding, String accessLevel, String misNumber, String contactInfo) {
        super(id, name, faceEncoding);
        this.accessLevel = accessLevel;
        this.misNumber = misNumber;
        this.contactInfo = contactInfo;
    }

    public String getAccessLevel() {
        return accessLevel;
    }

    public void setAccessLevel(String accessLevel) {
        this.accessLevel = accessLevel;
    }

    public String getMisNumber() {
        return misNumber;
    }

    public void setMisNumber(String misNumber) {
        this.misNumber = misNumber;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public String getLastInTime() {
        return lastInTime;
    }

    public void setLastInTime(String lastInTime) {
        this.lastInTime = lastInTime;
    }

    public String getLastOutTime() {
        return lastOutTime;
    }

    public void setLastOutTime(String lastOutTime) {
        this.lastOutTime = lastOutTime;
    }

    public boolean isInside() {
        return inside;
    }

    public void setInside(boolean inside) {
        this.inside = inside;
    }

    @Override
    public String toString() {
        return "AuthorizedPerson{" +
                "id='" + getId() + '\'' +
                ", name='" + getName() + '\'' +
                ", accessLevel='" + accessLevel + '\'' +
                ", misNumber='" + misNumber + '\'' +
                ", contactInfo='" + contactInfo + '\'' +
                ", lastInTime='" + lastInTime + '\'' +
                ", lastOutTime='" + lastOutTime + '\'' +
                ", inside=" + inside +
                '}';
    }
}
