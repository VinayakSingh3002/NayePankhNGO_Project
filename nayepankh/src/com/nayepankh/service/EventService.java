package com.nayepankh.service;

import com.nayepankh.model.FoundationEvent;
import com.nayepankh.storage.Repository;
import com.nayepankh.util.IdGenerator;

import java.util.*;
import java.util.stream.Collectors;

/** Business logic for managing events: add, edit, delete, search, and aggregate. */
public class EventService {

    private final Repository<FoundationEvent> repo;

    public EventService() {
        repo = new Repository<>(
                "events.csv",
                "id,title,date,city,type,beneficiariesServed,status",
                FoundationEvent::toCsv,
                FoundationEvent::fromCsv
        );
        if (repo.count() == 0) seedDemoData();
    }

    public List<FoundationEvent> findAll() { return repo.findAll(); }

    public FoundationEvent add(String title, String date, String city, String type,
                                int served, String status) {
        int id = IdGenerator.nextId(repo.findAll(), FoundationEvent::getId);
        FoundationEvent e = new FoundationEvent(id, title, date, city, type, served, status);
        repo.add(e);
        return e;
    }

    public boolean update(int id, String title, String date, String city, String type,
                           int served, String status) {
        List<FoundationEvent> all = repo.findAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == id) {
                repo.update(i, new FoundationEvent(id, title, date, city, type, served, status));
                return true;
            }
        }
        return false;
    }

    public boolean delete(int id) {
        List<FoundationEvent> all = repo.findAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == id) return repo.remove(i);
        }
        return false;
    }

    public List<FoundationEvent> search(String query) {
        if (query == null || query.isBlank()) return findAll();
        return repo.findAll().stream().filter(e -> e.matches(query)).collect(Collectors.toList());
    }

    public long countCompleted() {
        return repo.findAll().stream().filter(e -> e.getStatus().equalsIgnoreCase("Completed")).count();
    }

    public int totalBeneficiariesServed() {
        return repo.findAll().stream().mapToInt(FoundationEvent::getBeneficiariesServed).sum();
    }

    private void seedDemoData() {
        add("Food Distribution Drive", "2024-04-20", "Kanpur", "Food", 200, "Completed");
        add("Menstrual Hygiene Awareness", "2024-05-10", "Ghaziabad", "Awareness", 150, "Upcoming");
        add("Clothes Donation Camp", "2024-04-28", "Varanasi", "Clothes", 300, "Completed");
        add("Free Education Workshop", "2024-05-20", "Lucknow", "Education", 80, "Upcoming");
    }
}
