package com.nayepankh.service;

import com.nayepankh.model.Beneficiary;
import com.nayepankh.storage.Repository;
import com.nayepankh.util.IdGenerator;

import java.util.*;
import java.util.stream.Collectors;


public class BeneficiaryService {

    private final Repository<Beneficiary> repo;

    public BeneficiaryService() {
        repo = new Repository<>(
                "beneficiaries.csv",
                "id,name,age,city,category,contact,status,registrationDate",
                Beneficiary::toCsv,
                Beneficiary::fromCsv
        );
        if (repo.count() == 0) seedDemoData();
    }

    public List<Beneficiary> findAll() { return repo.findAll(); }

    public Beneficiary add(String name, int age, String city, String category,
                            String contact, String status, String date) {
        int id = IdGenerator.nextId(repo.findAll(), Beneficiary::getId);
        Beneficiary b = new Beneficiary(id, name, age, city, category, contact, status, date);
        repo.add(b);
        return b;
    }

    public boolean update(int id, String name, int age, String city, String category,
                           String contact, String status, String date) {
        List<Beneficiary> all = repo.findAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == id) {
                repo.update(i, new Beneficiary(id, name, age, city, category, contact, status, date));
                return true;
            }
        }
        return false;
    }

    public boolean delete(int id) {
        List<Beneficiary> all = repo.findAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == id) return repo.remove(i);
        }
        return false;
    }

    /** Search feature: free-text query across name, city, category, status, or ID. */
    public List<Beneficiary> search(String query) {
        if (query == null || query.isBlank()) return findAll();
        return repo.findAll().stream()
                .filter(b -> b.matches(query))
                .collect(Collectors.toList());
    }

    public List<Beneficiary> filterByCategory(String category) {
        if (category == null || category.equalsIgnoreCase("All")) return findAll();
        return repo.findAll().stream()
                .filter(b -> b.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    /** Report data: count of beneficiaries grouped by aid category. */
    public Map<String, Long> countByCategory() {
        return repo.findAll().stream()
                .collect(Collectors.groupingBy(Beneficiary::getCategory, Collectors.counting()));
    }

    /** Report data: count of beneficiaries grouped by city. */
    public Map<String, Long> countByCity() {
        return repo.findAll().stream()
                .collect(Collectors.groupingBy(Beneficiary::getCity, Collectors.counting()));
    }

    public long countActive() {
        return repo.findAll().stream().filter(b -> b.getStatus().equalsIgnoreCase("Active")).count();
    }

    private void seedDemoData() {
        add("Ramesh Kumar", 34, "Kanpur", "Food", "9876543210", "Active", "2024-01-15");
        add("Sunita Devi", 27, "Ghaziabad", "Sanitary Pads", "9812345678", "Active", "2024-02-10");
        add("Anil Sharma", 45, "Kanpur", "Clothes", "9800112233", "Inactive", "2024-01-20");
        add("Priya Singh", 19, "Lucknow", "Education", "9765432100", "Active", "2024-03-05");
        add("Mohan Das", 60, "Varanasi", "Food", "9988776655", "Active", "2024-03-12");
        add("Kavita Yadav", 32, "Agra", "Education", "9870001234", "Active", "2024-04-01");
    }
}
