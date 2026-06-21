package com.nayepankh.service;

import com.nayepankh.model.Donor;
import com.nayepankh.storage.Repository;
import com.nayepankh.util.IdGenerator;

import java.util.*;
import java.util.stream.Collectors;

/** Business logic for managing donors: add, edit, delete, search, and aggregate. */
public class DonorService {

    private final Repository<Donor> repo;

    public DonorService() {
        repo = new Repository<>(
                "donors.csv",
                "id,name,amount,type,category,contact,date",
                Donor::toCsv,
                Donor::fromCsv
        );
        if (repo.count() == 0) seedDemoData();
    }

    public List<Donor> findAll() { return repo.findAll(); }

    public Donor add(String name, double amount, String type, String category,
                      String contact, String date) {
        int id = IdGenerator.nextId(repo.findAll(), Donor::getId);
        Donor d = new Donor(id, name, amount, type, category, contact, date);
        repo.add(d);
        return d;
    }

    public boolean update(int id, String name, double amount, String type, String category,
                           String contact, String date) {
        List<Donor> all = repo.findAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == id) {
                repo.update(i, new Donor(id, name, amount, type, category, contact, date));
                return true;
            }
        }
        return false;
    }

    public boolean delete(int id) {
        List<Donor> all = repo.findAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == id) return repo.remove(i);
        }
        return false;
    }

    public List<Donor> search(String query) {
        if (query == null || query.isBlank()) return findAll();
        return repo.findAll().stream().filter(d -> d.matches(query)).collect(Collectors.toList());
    }

    public double totalRaised() {
        return repo.findAll().stream().mapToDouble(Donor::getAmount).sum();
    }

    public Map<String, Long> countByType() {
        return repo.findAll().stream()
                .collect(Collectors.groupingBy(Donor::getType, Collectors.counting()));
    }

    public Map<String, Double> totalByType() {
        return repo.findAll().stream()
                .collect(Collectors.groupingBy(Donor::getType, Collectors.summingDouble(Donor::getAmount)));
    }

    private void seedDemoData() {
        add("Vikram Mehta", 5000, "One-time", "Food Drive", "9871234567", "2024-01-10");
        add("Anjali Gupta", 2000, "Monthly", "Education", "9865001122", "2024-02-14");
        add("TechCorp India", 25000, "Corporate", "General", "0120-4001234", "2024-03-01");
        add("Rohit Verma", 1500, "One-time", "Clothes", "9890001234", "2024-03-20");
        add("Neha Joshi", 3000, "Monthly", "Sanitary Pads", "9801234567", "2024-04-05");
    }
}
