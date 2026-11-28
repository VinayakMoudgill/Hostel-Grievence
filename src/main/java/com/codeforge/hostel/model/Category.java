package com.codeforge.hostel.model;

public enum Category {
    ELECTRICAL("Electrical"),
    PLUMBING("Plumbing"),
    CARPENTRY("Carpentry / Furniture"),
    CLEANING("Cleaning / Hygiene"),
    INTERNET("Wi-Fi / Internet"),
    MESS("Mess / Food"),
    SECURITY("Security"),
    OTHER("Other");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
