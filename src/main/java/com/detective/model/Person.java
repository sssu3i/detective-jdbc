package com.detective.model;

public class Person {
    private int id;
    private String name;
    private String passport;
    private String appearance;
    private String motive;
    private String alibi;
    private String status;

    public Person() {}

    public Person(String name, String passport, String appearance,
                  String motive, String alibi, String status) {
        this.name = name;
        this.passport = passport;
        this.appearance = appearance;
        this.motive = motive;
        this.alibi = alibi;
        this.status = status;
    }

    public Person(int id, String name, String passport, String appearance,
                  String motive, String alibi, String status) {
        this.id = id;
        this.name = name;
        this.passport = passport;
        this.appearance = appearance;
        this.motive = motive;
        this.alibi = alibi;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public String getPassport() { return passport; }
    public String getAppearance() { return appearance; }
    public void setAppearance(String appearance) { this.appearance = appearance; }
    public String getMotive() { return motive; }
    public String getAlibi() { return alibi; }
    public String getStatus() { return status; }

    @Override
    public String toString() {
        return "Person{id=" + id + ", name='" + name +
                "', status='" + status + "', motive='" + motive + "'}";
    }
}