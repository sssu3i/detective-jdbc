package com.detective.model;

public class Detective {
    private int id;
    private String name;
    private String specialization;

    public Detective() {}

    public Detective(String name, String specialization) {
        this.name = name;
        this.specialization = specialization;
    }

    public Detective(int id, String name, String specialization) {
        this.id = id;
        this.name = name;
        this.specialization = specialization;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    @Override
    public String toString() {
        return "Detective{id=" + id + ", name='" + name + "', specialization='" + specialization + "'}";
    }
}