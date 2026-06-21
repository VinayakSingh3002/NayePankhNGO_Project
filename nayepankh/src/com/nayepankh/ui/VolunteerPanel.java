package com.nayepankh.ui;

import com.nayepankh.model.Volunteer;
import com.nayepankh.service.VolunteerService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Manage volunteers and interns: add, edit, delete, search, and track service hours. */
public class VolunteerPanel extends JPanel {

    private final VolunteerService service;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField = new JTextField(18);
    private final JLabel hoursLabel = new JLabel();

    private static final String[] COLS = {"ID", "Name", "Role", "City", "Contact", "Hours", "Status", "Joined"};

    public VolunteerPanel(VolunteerService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Volunteer Management");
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
        hoursLabel.setFont(Theme.FONT_HEADING);
        hoursLabel.setForeground(Theme.BLUE);
        south.add(hoursLabel);
        add(south, BorderLayout.SOUTH);

        refreshTable(service.findAll());
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setBackground(Color.WHITE);

        JButton searchBtn = Buttons.primary("Search");
        JButton resetBtn = Buttons.outline("Reset");
        JButton addBtn = Buttons.primary("+ Add Volunteer");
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
            service.findAll().stream().filter(v -> v.getId() == id).findFirst().ifPresent(this::showForm);
        });
        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { warn("Please select a row to delete."); return; }
            int id = (int) tableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this volunteer record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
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

    private void refreshTable(List<Volunteer> list) {
        tableModel.setRowCount(0);
        for (Volunteer v : list) {
            tableModel.addRow(new Object[]{v.getId(), v.getName(), v.getRole(), v.getCity(),
                    v.getContact(), v.getHours(), v.getStatus(), v.getJoinedDate()});
        }
        hoursLabel.setText("Total hours (shown rows): " + list.stream().mapToInt(Volunteer::getHours).sum());
    }

    private void showForm(Volunteer existing) {
        JTextField nameF = new JTextField(existing != null ? existing.getName() : "");
        JComboBox<String> roleF = new JComboBox<>(new String[]{
                "Field Coordinator", "Education Lead", "Logistics", "Awareness Campaigns", "Admin Support", "Medical Aid"});
        if (existing != null) roleF.setSelectedItem(existing.getRole());
        JTextField cityF = new JTextField(existing != null ? existing.getCity() : "");
        JTextField contactF = new JTextField(existing != null ? existing.getContact() : "");
        JTextField hoursF = new JTextField(existing != null ? String.valueOf(existing.getHours()) : "0");
        JComboBox<String> statusF = new JComboBox<>(new String[]{"Active", "Inactive"});
        if (existing != null) statusF.setSelectedItem(existing.getStatus());
        JTextField joinedF = new JTextField(existing != null ? existing.getJoinedDate() : "");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Full Name:")); form.add(nameF);
        form.add(new JLabel("Role:")); form.add(roleF);
        form.add(new JLabel("City:")); form.add(cityF);
        form.add(new JLabel("Contact:")); form.add(contactF);
        form.add(new JLabel("Service Hours:")); form.add(hoursF);
        form.add(new JLabel("Status:")); form.add(statusF);
        form.add(new JLabel("Joined Date (yyyy-mm-dd):")); form.add(joinedF);

        int result = JOptionPane.showConfirmDialog(this, form,
                existing != null ? "Edit Volunteer" : "Add Volunteer",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameF.getText().trim();
                String role = (String) roleF.getSelectedItem();
                String city = cityF.getText().trim();
                String contact = contactF.getText().trim();
                int hours = Integer.parseInt(hoursF.getText().trim());
                String status = (String) statusF.getSelectedItem();
                String joined = joinedF.getText().trim();

                if (name.isEmpty() || city.isEmpty()) { warn("Name and City are required."); return; }

                if (existing != null) {
                    service.update(existing.getId(), name, role, city, contact, hours, status, joined);
                } else {
                    service.add(name, role, city, contact, hours, status, joined);
                }
                refreshTable(service.findAll());
            } catch (NumberFormatException ex) {
                warn("Service hours must be a valid number.");
            }
        }
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }
}
