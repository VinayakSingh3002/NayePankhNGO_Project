package com.nayepankh.model;

import java.io.Serializable;

public class Beneficiary implements Serializable, Searchable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private int age;
    private String city;
    private String category;   // Food, Sanitary Pads, Clothes, Education
    private String contact;
    private String status;     // Active / Inactive
    private String registrationDate;

    public Beneficiary(int id, String name, int age, String city, String category,
                        String contact, String status, String registrationDate) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.city = city;
        this.category = category;
        this.contact = contact;
        this.status = status;
        this.registrationDate = registrationDate;
    }

    // ── Getters / Setters ─────────
    public int getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(String d) { this.registrationDate = d; }

    @Override
    public boolean matches(String query) {
        String q = query.toLowerCase();
        return name.toLowerCase().contains(q)
                || city.toLowerCase().contains(q)
                || category.toLowerCase().contains(q)
                || status.toLowerCase().contains(q)
                || String.valueOf(id).equals(q);
    }

    /** CSV row used by the file-based storage layer. */
    public String toCsv() {
        return id + "," + esc(name) + "," + age + "," + esc(city) + "," + esc(category) + ","
                + esc(contact) + "," + esc(status) + "," + esc(registrationDate);
    }

    public static Beneficiary fromCsv(String line) {
        String[] p = line.split(",", -1);
        return new Beneficiary(Integer.parseInt(p[0]), unesc(p[1]), Integer.parseInt(p[2]),
                unesc(p[3]), unesc(p[4]), unesc(p[5]), unesc(p[6]), unesc(p[7]));
    }

    private static String esc(String s) { return s == null ? "" : s.replace(",", ";"); }
    private static String unesc(String s) { return s; }

    @Override
    public String toString() {
        return String.format("#%-4d %-20s Age:%-4d %-12s %-15s %-12s %-10s %s",
                id, name, age, city, category, contact, status, registrationDate);
    }
}
