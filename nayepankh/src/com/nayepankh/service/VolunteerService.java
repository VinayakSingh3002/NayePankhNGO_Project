package com.nayepankh.service;

import com.nayepankh.model.Volunteer;
import com.nayepankh.storage.Repository;
import com.nayepankh.util.IdGenerator;

import java.util.*;
import java.util.stream.Collectors;

/** Business logic for managing volunteers: add, edit, delete, search, and aggregate. */
public class VolunteerService {

    private final Repository<Volunteer> repo;

    public VolunteerService() {
        repo = new Repository<>(
                "volunteers.csv",
                "id,name,role,city,contact,hours,status,joinedDate",
                Volunteer::toCsv,
                Volunteer::fromCsv
        );
        if (repo.count() == 0) seedDemoData();
    }

    public List<Volunteer> findAll() { return repo.findAll(); }

    public Volunteer add(String name, String role, String city, String contact,
                          int hours, String status, String joinedDate) {
        int id = IdGenerator.nextId(repo.findAll(), Volunteer::getId);
        Volunteer v = new Volunteer(id, name, role, city, contact, hours, status, joinedDate);
        repo.add(v);
        return v;
    }

    public boolean update(int id, String name, String role, String city, String contact,
                           int hours, String status, String joinedDate) {
        List<Volunteer> all = repo.findAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == id) {
                repo.update(i, new Volunteer(id, name, role, city, contact, hours, status, joinedDate));
                return true;
            }
        }
        return false;
    }

    public boolean delete(int id) {
        List<Volunteer> all = repo.findAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == id) return repo.remove(i);
        }
        return false;
    }

    public List<Volunteer> search(String query) {
        if (query == null || query.isBlank()) return findAll();
        return repo.findAll().stream().filter(v -> v.matches(query)).collect(Collectors.toList());
    }

    public long countActive() {
        return repo.findAll().stream().filter(v -> v.getStatus().equalsIgnoreCase("Active")).count();
    }

    public int totalHours() {
        return repo.findAll().stream().mapToInt(Volunteer::getHours).sum();
    }

    public Map<String, Long> countByRole() {
        return repo.findAll().stream()
                .collect(Collectors.groupingBy(Volunteer::getRole, Collectors.counting()));
    }

    private void seedDemoData() {
        add("Aryan Kapoor", "Field Coordinator", "Kanpur", "9876001234", 120, "Active", "2023-10-01");
        add("Sneha Rao", "Education Lead", "Ghaziabad", "9812001234", 98, "Active", "2023-11-15");
        add("Karan Tiwari", "Logistics", "Lucknow", "9800001234", 45, "Inactive", "2024-01-01");
        add("Ritu Singh", "Awareness Campaigns", "Kanpur", "9765001234", 75, "Active", "2024-02-10");
    }
}
