package com.nayepankh.ui;

import com.nayepankh.model.Donor;
import com.nayepankh.service.DonorService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Manage donors: add, edit, delete, search, and view contribution totals. */
public class DonorPanel extends JPanel {

    private final DonorService service;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField = new JTextField(18);
    private final JLabel totalLabel = new JLabel();

    private static final String[] COLS = {"ID", "Name", "Amount (Rs.)", "Type", "Category", "Contact", "Date"};

    public DonorPanel(DonorService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Donor Management");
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

        JPanel center = new JPanel(new BorderLayout());
        center.add(buildToolbar(), BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalLabel.setFont(Theme.FONT_HEADING);
        totalLabel.setForeground(Theme.GREEN);
        south.add(totalLabel);
        add(south, BorderLayout.SOUTH);

        refreshTable(service.findAll());
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setBackground(Color.WHITE);

        JButton searchBtn = Buttons.primary("Search");
        JButton resetBtn = Buttons.outline("Reset");
        JButton addBtn = Buttons.primary("+ Add Donor");
        JButton editBtn = Buttons.outline("Edit Selected");
        JButton delBtn = Buttons.danger("Delete Selected");

        searchBtn.addActionListener(e -> refreshTable(service.search(searchField.getText().trim())));
        searchField.addActionListener(e -> refreshTable(service.search(searchField.getText().trim())));
        resetBtn.addActionListener(e -> { searchField.setText(""); refreshTable(service.findAll()); });
        addBtn.addActionListener(e -> showForm(null));
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { warn("Please select a row to edit."); return; }
            int id = (int) tableModel.getValueAt(row, 0);
            service.findAll().stream().filter(d -> d.getId() == id).findFirst().ifPresent(this::showForm);
        });
        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { warn("Please select a row to delete."); return; }
            int id = (int) tableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this donor record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                service.delete(id);
                refreshTable(service.findAll());
            }
        });

        toolbar.add(new JLabel("Search:"));
        toolbar.add(searchField);
        toolbar.add(searchBtn);
        toolbar.add(resetBtn);
        toolbar.add(Box.createHorizontalStrut(16));
        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(delBtn);
        return toolbar;
    }

    private void refreshTable(List<Donor> list) {
        tableModel.setRowCount(0);
        for (Donor d : list) {
            tableModel.addRow(new Object[]{d.getId(), d.getName(), String.format("%.2f", d.getAmount()),
                    d.getType(), d.getCategory(), d.getContact(), d.getDate()});
        }
        totalLabel.setText(String.format("Total Raised (shown rows): Rs. %.2f",
                list.stream().mapToDouble(Donor::getAmount).sum()));
    }

    private void showForm(Donor existing) {
        JTextField nameF = new JTextField(existing != null ? existing.getName() : "");
        JTextField amountF = new JTextField(existing != null ? String.valueOf(existing.getAmount()) : "");
        JComboBox<String> typeF = new JComboBox<>(new String[]{"One-time", "Monthly", "Corporate", "In-Kind"});
        if (existing != null) typeF.setSelectedItem(existing.getType());
        JTextField categoryF = new JTextField(existing != null ? existing.getCategory() : "");
        JTextField contactF = new JTextField(existing != null ? existing.getContact() : "");
        JTextField dateF = new JTextField(existing != null ? existing.getDate() : "");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Donor Name:")); form.add(nameF);
        form.add(new JLabel("Amount (Rs.):")); form.add(amountF);
        form.add(new JLabel("Donation Type:")); form.add(typeF);
        form.add(new JLabel("Category Supported:")); form.add(categoryF);
        form.add(new JLabel("Contact:")); form.add(contactF);
        form.add(new JLabel("Date (yyyy-mm-dd):")); form.add(dateF);

        int result = JOptionPane.showConfirmDialog(this, form,
                existing != null ? "Edit Donor" : "Add Donor",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameF.getText().trim();
                double amount = Double.parseDouble(amountF.getText().trim());
                String type = (String) typeF.getSelectedItem();
                String category = categoryF.getText().trim();
                String contact = contactF.getText().trim();
                String date = dateF.getText().trim();

                if (name.isEmpty()) { warn("Donor name is required."); return; }

                if (existing != null) {
                    service.update(existing.getId(), name, amount, type, category, contact, date);
                } else {
                    service.add(name, amount, type, category, contact, date);
                }
                refreshTable(service.findAll());
            } catch (NumberFormatException ex) {
                warn("Amount must be a valid number.");
            }
        }
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }
}
