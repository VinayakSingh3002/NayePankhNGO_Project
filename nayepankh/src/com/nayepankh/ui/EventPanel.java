package com.nayepankh.ui;

import com.nayepankh.model.FoundationEvent;
import com.nayepankh.service.EventService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Manage outreach events: food drives, awareness camps, education workshops, etc. */
public class EventPanel extends JPanel {

    private final EventService service;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField = new JTextField(18);
    private final JLabel servedLabel = new JLabel();

    private static final String[] COLS = {"ID", "Title", "Date", "City", "Type", "Beneficiaries Served", "Status"};

    public EventPanel(EventService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Event Management");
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
        servedLabel.setFont(Theme.FONT_HEADING);
        servedLabel.setForeground(Theme.BLUE);
        south.add(servedLabel);
        add(south, BorderLayout.SOUTH);

        refreshTable(service.findAll());
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setBackground(Color.WHITE);

        JButton searchBtn = Buttons.primary("Search");
        JButton resetBtn = Buttons.outline("Reset");
        JButton addBtn = Buttons.primary("+ Add Event");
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
            service.findAll().stream().filter(ev -> ev.getId() == id).findFirst().ifPresent(this::showForm);
        });
        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { warn("Please select a row to delete."); return; }
            int id = (int) tableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this event record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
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

    private void refreshTable(List<FoundationEvent> list) {
        tableModel.setRowCount(0);
        for (FoundationEvent ev : list) {
            tableModel.addRow(new Object[]{ev.getId(), ev.getTitle(), ev.getDate(), ev.getCity(),
                    ev.getType(), ev.getBeneficiariesServed(), ev.getStatus()});
        }
        servedLabel.setText("Total beneficiaries served (shown rows): "
                + list.stream().mapToInt(FoundationEvent::getBeneficiariesServed).sum());
    }

    private void showForm(FoundationEvent existing) {
        JTextField titleF = new JTextField(existing != null ? existing.getTitle() : "");
        JTextField dateF = new JTextField(existing != null ? existing.getDate() : "");
        JTextField cityF = new JTextField(existing != null ? existing.getCity() : "");
        JComboBox<String> typeF = new JComboBox<>(new String[]{"Food", "Clothes", "Education", "Awareness", "Medical", "General"});
        if (existing != null) typeF.setSelectedItem(existing.getType());
        JTextField servedF = new JTextField(existing != null ? String.valueOf(existing.getBeneficiariesServed()) : "0");
        JComboBox<String> statusF = new JComboBox<>(new String[]{"Upcoming", "Ongoing", "Completed"});
        if (existing != null) statusF.setSelectedItem(existing.getStatus());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Event Title:")); form.add(titleF);
        form.add(new JLabel("Date (yyyy-mm-dd):")); form.add(dateF);
        form.add(new JLabel("City:")); form.add(cityF);
        form.add(new JLabel("Type:")); form.add(typeF);
        form.add(new JLabel("Beneficiaries Served:")); form.add(servedF);
        form.add(new JLabel("Status:")); form.add(statusF);

        int result = JOptionPane.showConfirmDialog(this, form,
                existing != null ? "Edit Event" : "Add Event",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String t = titleF.getText().trim();
                String date = dateF.getText().trim();
                String city = cityF.getText().trim();
                String type = (String) typeF.getSelectedItem();
                int served = Integer.parseInt(servedF.getText().trim());
                String status = (String) statusF.getSelectedItem();

                if (t.isEmpty() || city.isEmpty()) { warn("Title and City are required."); return; }

                if (existing != null) {
                    service.update(existing.getId(), t, date, city, type, served, status);
                } else {
                    service.add(t, date, city, type, served, status);
                }
                refreshTable(service.findAll());
            } catch (NumberFormatException ex) {
                warn("Beneficiaries served must be a valid number.");
            }
        }
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }
}
