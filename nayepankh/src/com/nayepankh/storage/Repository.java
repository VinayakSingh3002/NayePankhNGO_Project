package com.nayepankh.storage;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;


public class Repository<T> {

    private final Path filePath;
    private final String header;
    private final Function<T, String> toCsv;
    private final Function<String, T> fromCsv;
    private final List<T> records = new ArrayList<>();

    public Repository(String fileName, String header,
                       Function<T, String> toCsv, Function<String, T> fromCsv) {
        this.filePath = Paths.get("data", fileName);
        this.header = header;
        this.toCsv = toCsv;
        this.fromCsv = fromCsv;
        load();
    }

    /** Loads all records from disk into memory. Creates the data file if it doesn't exist yet. */
    private void load() {
        try {
            Files.createDirectories(filePath.getParent());
            if (!Files.exists(filePath)) {
                Files.write(filePath, (header + System.lineSeparator()).getBytes());
                return;
            }
            List<String> lines = Files.readAllLines(filePath);
            for (int i = 1; i < lines.size(); i++) { // skip header
                String line = lines.get(i);
                if (line.isBlank()) continue;
                records.add(fromCsv.apply(line));
            }
        } catch (IOException e) {
            System.err.println("Storage error while loading " + filePath + ": " + e.getMessage());
        }
    }

    /** Persists every in-memory record back to disk, overwriting the file. */
    public void save() {
        try {
            Files.createDirectories(filePath.getParent());
            try (BufferedWriter w = Files.newBufferedWriter(filePath)) {
                w.write(header);
                w.newLine();
                for (T record : records) {
                    w.write(toCsv.apply(record));
                    w.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Storage error while saving " + filePath + ": " + e.getMessage());
        }
    }

    public void add(T record) {
        records.add(record);
        save();
    }

    public boolean remove(int index) {
        if (index < 0 || index >= records.size()) return false;
        records.remove(index);
        save();
        return true;
    }

    public void update(int index, T record) {
        records.set(index, record);
        save();
    }

    public List<T> findAll() {
        return new ArrayList<>(records);
    }

    public int count() {
        return records.size();
    }
}
