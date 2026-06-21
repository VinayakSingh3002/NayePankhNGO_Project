package com.nayepankh.model;

import java.io.Serializable;

/** Represents a donor who has contributed money or kind to NayePankh Foundation. */
public class Donor implements Serializable, Searchable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private double amount;
    private String type;       // One-time, Monthly, Corporate, In-Kind
    private String category;   // What the donation supports
    private String contact;
    private String date;

    public Donor(int id, String name, double amount, String type, String category,
                 String contact, String date) {
        this.id = id;
        this.name = name;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.contact = contact;
        this.date = date;
    }

    public int getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    @Override
    public boolean matches(String query) {
        String q = query.toLowerCase();
        return name.toLowerCase().contains(q)
                || type.toLowerCase().contains(q)
                || category.toLowerCase().contains(q)
                || String.valueOf(id).equals(q);
    }

    public String toCsv() {
        return id + "," + esc(name) + "," + amount + "," + esc(type) + "," + esc(category) + ","
                + esc(contact) + "," + esc(date);
    }

    public static Donor fromCsv(String line) {
        String[] p = line.split(",", -1);
        return new Donor(Integer.parseInt(p[0]), unesc(p[1]), Double.parseDouble(p[2]),
                unesc(p[3]), unesc(p[4]), unesc(p[5]), unesc(p[6]));
    }

    private static String esc(String s) { return s == null ? "" : s.replace(",", ";"); }
    private static String unesc(String s) { return s; }

    @Override
    public String toString() {
        return String.format("#%-4d %-20s Rs.%-10.2f %-10s %-12s %-12s %s",
                id, name, amount, type, category, contact, date);
    }
}
