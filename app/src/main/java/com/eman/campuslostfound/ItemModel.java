package com.eman.campuslostfound;

public class ItemModel {
    private int id;
    private String title;
    private String category;
    private String type; // "LOST" or "FOUND"
    private String location;
    private String date;
    private String contactEmail;
    private String description;
    private String status; // "Open" or "Claimed"

    public ItemModel() {
    }

    public ItemModel(int id, String title, String category, String type, String location, String date, String contactEmail, String description, String status) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.type = type;
        this.location = location;
        this.date = date;
        this.contactEmail = contactEmail;
        this.description = description;
        this.status = status;
    }

    public ItemModel(String title, String category, String type, String location, String date, String contactEmail, String description, String status) {
        this.title = title;
        this.category = category;
        this.type = type;
        this.location = location;
        this.date = date;
        this.contactEmail = contactEmail;
        this.description = description;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}