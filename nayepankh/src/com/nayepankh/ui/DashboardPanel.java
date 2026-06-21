package com.nayepankh.ui;

import com.nayepankh.service.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.Map;


public class DashboardPanel extends JPanel {

    public DashboardPanel(BeneficiaryService beneficiaryService, DonorService donorService,
                           VolunteerService volunteerService, EventService eventService) {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.GRAY_BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel statGrid = new JPanel(new GridLayout(2, 3, 14, 14));
        statGrid.setBackground(Theme.GRAY_BG);

        statGrid.add(statCard("Total Beneficiaries", String.valueOf(beneficiaryService.findAll().size()), Theme.BLUE, "Total people aided"));
        statGrid.add(statCard("Active Volunteers", String.valueOf(volunteerService.countActive()), Theme.GREEN, "Currently serving"));
        statGrid.add(statCard("Total Donations", String.format("Rs. %.0f", donorService.totalRaised()), Theme.ACCENT, "Funds raised to date"));
        statGrid.add(statCard("Events Completed", String.valueOf(eventService.countCompleted()), new Color(0x6A, 0x1B, 0x9A), "Outreach drives run"));
        statGrid.add(statCard("Total Donors", String.valueOf(donorService.findAll().size()), new Color(0x00, 0x69, 0x5C), "Supporters of our mission"));
        statGrid.add(statCard("Volunteer Hours", String.valueOf(volunteerService.totalHours()), Theme.RED, "Hours contributed"));

        add(statGrid, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 14, 0));
        center.setBackground(Theme.GRAY_BG);
        center.add(categoryBreakdown(beneficiaryService));
        center.add(aboutPanel());
        add(center, BorderLayout.CENTER);
    }

    private JPanel statCard(String label, String value, Color color, String sub) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, color),
                new EmptyBorder(14, 16, 14, 16)));

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("SansSerif", Font.BOLD, 28));
        valueLbl.setForeground(color);

        JLabel nameLbl = new JLabel(label);
        nameLbl.setFont(Theme.FONT_BOLD);
        nameLbl.setForeground(Theme.TEXT);

        JLabel subLbl = new JLabel(sub);
        subLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subLbl.setForeground(Color.GRAY);

        card.add(valueLbl);
        card.add(Box.createVerticalStrut(2));
        card.add(nameLbl);
        card.add(Box.createVerticalStrut(2));
        card.add(subLbl);
        return card;
    }

    private JPanel categoryBreakdown(BeneficiaryService service) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("Aid Category Breakdown");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.BLUE);
        panel.add(title);
        panel.add(Box.createVerticalStrut(12));

        Map<String, Long> counts = service.countByCategory();
        int total = service.findAll().size();
        for (Map.Entry<String, Long> e : counts.entrySet()) {
            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(Color.WHITE);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            row.setBorder(new EmptyBorder(4, 0, 4, 0));

            JLabel lbl = new JLabel(e.getKey() + "  (" + e.getValue() + ")");
            lbl.setFont(Theme.FONT_BODY);

            JProgressBar bar = new JProgressBar(0, total == 0 ? 1 : total);
            bar.setValue(e.getValue().intValue());
            bar.setForeground(Theme.BLUE);
            bar.setBackground(Theme.LIGHT_BLUE);
            bar.setBorderPainted(false);

            row.add(lbl, BorderLayout.NORTH);
            row.add(bar, BorderLayout.SOUTH);
            panel.add(row);
        }
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel aboutPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Theme.DARK_BLUE);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("About NayePankh Foundation");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Color.WHITE);

        JTextArea body = new JTextArea(
                "NayePankh Foundation is a UP Government registered, 80G & 12A certified NGO "
                + "dedicated to uplifting underprivileged communities across India.\n\n"
                + "Founded during the COVID-19 pandemic, the foundation provides food, sanitary "
                + "products, clothing, and education to those in need. As one of India's largest "
                + "student-led NGOs, it has served over 2,00,000 individuals and trained 30,000+ interns."
        );
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setEditable(false);
        body.setOpaque(false);
        body.setForeground(new Color(230, 240, 255));
        body.setFont(Theme.FONT_BODY);

        panel.add(title);
        panel.add(Box.createVerticalStrut(10));
        panel.add(body);
        panel.add(Box.createVerticalGlue());
        return panel;
    }
}
