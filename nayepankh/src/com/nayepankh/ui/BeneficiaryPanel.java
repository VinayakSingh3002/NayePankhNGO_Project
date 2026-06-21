package com.nayepankh.ui;

import com.nayepankh.model.Beneficiary;
import com.nayepankh.service.BeneficiaryService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/** Manage beneficiaries: add, edit, delete, search by free text, and filter by category. */
public class BeneficiaryPanel extends JPanel {

    private final BeneficiaryService service;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> categoryFilter = new JComboBox<>(
            new String[]{"All", "Food", "Sanitary Pads", "Clothes", "Education", "General"});

    private static final String[] COLS = {"ID", "Name", "Age", "City", "Category", "Contact", "Status", "Registered"};

    public BeneficiaryPanel(BeneficiaryService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Beneficiary Management");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.BLUE);
        add(title, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setFont(Theme.FONT_BODY);
        table.getTableHeader().setFont(Theme.FONT_BOLD);
        table.getTableHeader().setBackground(Theme.LIGHT_BLUE);
        table.setSelectionBackground(Theme.LIGHT_BLUE);
        table.setSelectionForeground(Theme.TEXT);

        JPanel center = new JPanel(new BorderLayout());
        center.add(buildToolbar(), BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        refreshTable(service.findAll());
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setBackground(Color.WHITE);

        searchField.putClientProperty("JTextField.placeholderText", "Search by name, city, status...");
        JButton searchBtn = Buttons.primary("Search");
        JButton resetBtn = Buttons.outline("Reset");
        JButton addBtn = Buttons.primary("+ Add Beneficiary");
        JButton editBtn = Buttons.outline("Edit Selected");
        JButton delBtn = Buttons.danger("Delete Selected");
        JButton reportBtn = Buttons.outline("Refresh");

        searchBtn.addActionListener(e -> doSearch());
        searchField.addActionListener(e -> doSearch());
        resetBtn.addActionListener(e -> { searchField.setText(""); categoryFilter.setSelectedIndex(0); refreshTable(service.findAll()); });
        categoryFilter.addActionListener(e -> doSearch());
        addBtn.addActionListener(e -> showForm(null));
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { warn("Please select a row to edit."); return; }
            int id = (int) tableModel.getValueAt(row, 0);
            service.findAll().stream().filter(b -> b.getId() == id).findFirst().ifPresent(this::showForm);
        });
        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { warn("Please select a row to delete."); return; }
            int id = (int) tableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this beneficiary record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                service.delete(id);
                refreshTable(service.findAll());
            }
        });
        reportBtn.addActionListener(e -> refreshTable(service.findAll()));

        toolbar.add(new JLabel("Search:"));
        toolbar.add(searchField);
        toolbar.add(searchBtn);
        toolbar.add(new JLabel("Category:"));
        toolbar.add(categoryFilter);
        toolbar.add(resetBtn);
        toolbar.add(Box.createHorizontalStrut(16));
        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(delBtn);
        toolbar.add(reportBtn);
        return toolbar;
    }

    private void doSearch() {
        String q = searchField.getText().trim();
        String cat = (String) categoryFilter.getSelectedItem();
        List<Beneficiary> result = q.isEmpty() ? service.findAll() : service.search(q);
        if (cat != null && !cat.equals("All")) {
            result = result.stream().filter(b -> b.getCategory().equalsIgnoreCase(cat)).toList();
        }
        refreshTable(result);
    }

    private void refreshTable(List<Beneficiary> list) {
        tableModel.setRowCount(0);
        for (Beneficiary b : list) {
            tableModel.addRow(new Object[]{b.getId(), b.getName(), b.getAge(), b.getCity(),
                    b.getCategory(), b.getContact(), b.getStatus(), b.getRegistrationDate()});
        }
    }

    private void showForm(Beneficiary existing) {
        JTextField nameF = new JTextField(existing != null ? existing.getName() : "");
        JTextField ageF = new JTextField(existing != null ? String.valueOf(existing.getAge()) : "");
        JTextField cityF = new JTextField(existing != null ? existing.getCity() : "");
        JComboBox<String> catF = new JComboBox<>(new String[]{"Food", "Sanitary Pads", "Clothes", "Education", "General"});
        if (existing != null) catF.setSelectedItem(existing.getCategory());
        JTextField contactF = new JTextField(existing != null ? existing.getContact() : "");
        JComboBox<String> statusF = new JComboBox<>(new String[]{"Active", "Inactive"});
        if (existing != null) statusF.setSelectedItem(existing.getStatus());
        JTextField dateF = new JTextField(existing != null ? existing.getRegistrationDate() : "");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Full Name:")); form.add(nameF);
        form.add(new JLabel("Age:")); form.add(ageF);
        form.add(new JLabel("City:")); form.add(cityF);
        form.add(new JLabel("Aid Category:")); form.add(catF);
        form.add(new JLabel("Contact Number:")); form.add(contactF);
        form.add(new JLabel("Status:")); form.add(statusF);
        form.add(new JLabel("Registration Date (yyyy-mm-dd):")); form.add(dateF);

        int result = JOptionPane.showConfirmDialog(this, form,
                existing != null ? "Edit Beneficiary" : "Add Beneficiary",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameF.getText().trim();
                int age = Integer.parseInt(ageF.getText().trim());
                String city = cityF.getText().trim();
                String category = (String) catF.getSelectedItem();
                String contact = contactF.getText().trim();
                String status = (String) statusF.getSelectedItem();
                String date = dateF.getText().trim();

                if (name.isEmpty() || city.isEmpty()) { warn("Name and City are required."); return; }

                if (existing != null) {
                    service.update(existing.getId(), name, age, city, category, contact, status, date);
                } else {
                    service.add(name, age, city, category, contact, status, date);
                }
                doSearch();
            } catch (NumberFormatException ex) {
                warn("Age must be a valid number.");
            }
        }
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }
}
