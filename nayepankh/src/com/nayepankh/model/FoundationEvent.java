package com.nayepankh.model;

import java.io.Serializable;

/** Represents an event run by NayePankh Foundation (drives, camps, workshops). */
public class FoundationEvent implements Serializable, Searchable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String title;
    private String date;
    private String city;
    private String type;          // Food, Clothes, Education, Awareness, Medical, General
    private int beneficiariesServed;
    private String status;        // Upcoming, Ongoing, Completed

    public FoundationEvent(int id, String title, String date, String city, String type,
                            int beneficiariesServed, String status) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.city = city;
        this.type = type;
        this.beneficiariesServed = beneficiariesServed;
        this.status = status;
    }

    public int getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getBeneficiariesServed() { return beneficiariesServed; }
    public void setBeneficiariesServed(int n) { this.beneficiariesServed = n; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public boolean matches(String query) {
        String q = query.toLowerCase();
        return title.toLowerCase().contains(q)
                || city.toLowerCase().contains(q)
                || type.toLowerCase().contains(q)
                || status.toLowerCase().contains(q)
                || String.valueOf(id).equals(q);
    }

    public String toCsv() {
        return id + "," + esc(title) + "," + esc(date) + "," + esc(city) + "," + esc(type) + ","
                + beneficiariesServed + "," + esc(status);
    }

    public static FoundationEvent fromCsv(String line) {
        String[] p = line.split(",", -1);
        return new FoundationEvent(Integer.parseInt(p[0]), unesc(p[1]), unesc(p[2]), unesc(p[3]),
                unesc(p[4]), Integer.parseInt(p[5]), unesc(p[6]));
    }

    private static String esc(String s) { return s == null ? "" : s.replace(",", ";"); }
    private static String unesc(String s) { return s; }

    @Override
    public String toString() {
        return String.format("#%-4d %-28s %-12s %-12s %-10s Served:%-6d %s",
                id, title, date, city, type, beneficiariesServed, status);
    }
}
