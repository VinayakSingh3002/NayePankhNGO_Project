package com.nayepankh.model;

import java.io.Serializable;

public class Volunteer implements Serializable, Searchable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String role;       // Field Coordinator, Education Lead, Logistics, ...
    private String city;
    private String contact;
    private int hours;
    private String status;     // Active / Inactive
    private String joinedDate;

    public Volunteer(int id, String name, String role, String city, String contact,
                      int hours, String status, String joinedDate) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.city = city;
        this.contact = contact;
        this.hours = hours;
        this.status = status;
        this.joinedDate = joinedDate;
    }

    public int getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public int getHours() { return hours; }
    public void setHours(int hours) { this.hours = hours; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getJoinedDate() { return joinedDate; }
    public void setJoinedDate(String d) { this.joinedDate = d; }

    @Override
    public boolean matches(String query) {
        String q = query.toLowerCase();
        return name.toLowerCase().contains(q)
                || role.toLowerCase().contains(q)
                || city.toLowerCase().contains(q)
                || status.toLowerCase().contains(q)
                || String.valueOf(id).equals(q);
    }

    public String toCsv() {
        return id + "," + esc(name) + "," + esc(role) + "," + esc(city) + "," + esc(contact) + ","
                + hours + "," + esc(status) + "," + esc(joinedDate);
    }

    public static Volunteer fromCsv(String line) {
        String[] p = line.split(",", -1);
        return new Volunteer(Integer.parseInt(p[0]), unesc(p[1]), unesc(p[2]), unesc(p[3]),
                unesc(p[4]), Integer.parseInt(p[5]), unesc(p[6]), unesc(p[7]));
    }

    private static String esc(String s) { return s == null ? "" : s.replace(",", ";"); }
    private static String unesc(String s) { return s; }

    @Override
    public String toString() {
        return String.format("#%-4d %-20s %-22s %-12s %-12s %-5dh %-10s %s",
                id, name, role, city, contact, hours, status, joinedDate);
    }
}
